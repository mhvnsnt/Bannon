# PS-8 — Design (locked 2026-11-23)

54-category browser + parts_placement offsets + 60/40 layer-stack UI.
Builds on: the 14,440-part catalog, the 54-category mapping, the wiring doc,
WH's spec (per-item ops + MANIFEST offsets), layers.ts, PS-2/PS-3/PS-6 bricks.

## Sources verified (all read, main @ f32d408d unless noted)

- `src/data/caw2k26.ts` (313 lines): 54 categories, bannonTarget + idPrefix
  per category, Caw2k26ProfileBlock (bodyDetail/bodyArt/faceExtras/
  hairExtras). `CAW2K26_PARTS` here is EMPTY by design; `partCount` null.
- `src/data/caw2k26-parts.ts` (1.28 MB, 14,500 lines): the REAL list —
  exports its own `CAW2K26_PARTS` (14,440). ID-only names ("<Label> #id")
  except 16 CASTextures slot names. itemId =
  `<idPrefix><category_lower>_<partId|h<hash12>>`.
- `src/data/caw2k26-parts-wiring.ts` (5,168 B): the lookup module —
  `caw2k26PartByItemId`, `caw2k26PartsByCategory`, `caw2k26CategoryCounts`,
  `caw2k26DisplayName` (SDB name-map aware). THE import for the UI.
- `src/data/caw2k26-parts.ts.counts.json`: per-category counts (54, 14,440).
- `assets/creation/wwe2k26-customize-slots.json` (PS-2 merged): 54 slots —
  25 proven (mesh), 23 mechanism (texture), 6 unmapped (BODY_TYPE,
  HEAD_TYPE, CASTextures, SkinColors, HORN, KICKPADS). Fit: head/body/limb.
- `assets/creation/western-heart/PARTS-CLOTHING-SYSTEM-SPEC.md`: per-item
  ops = Delete/Hide/Show/Swap/Recolor/Material/Reposition/Layer up-down.
  MANIFEST offsets = `{position:[x,y,z], rotation:[x,y,z], scale:[x,y,z]}`
  + `default_socket`. Layer system = WWE-style stacking, back-to-front.
- `assets/creation/wwe2k26-cas-screens.json`: `parts_placement` ×4,
  `create_block_body_{head,torso,appendage}`.
- `src/data/layers.ts` (424 lines): NO CAPS (LAYER_MAX_* = Infinity, Mars
  2026-11-21); LayerStack model (decoupled, gap doc's plan); counters;
  row counters (exact-match — wiring doc §2 fixes); setSlotItem /
  toggleAccessory / makeItem; prettyItemName; formatCount.
- `src/types/character.ts`: SuperstarProfile + serializer. Field names are
  ProfileID/SuperstarName/BodyTemplate/SliderValues/EquippedItems/
  MovesetSlots/PoseID/SubTraits/Injuries/Moveset/ExtraAttires/Bio/
  Personas/AttireModels/MixedParts. fromSaveProfile DROPS teeth
  ('clean'), eyelashes ('standard'), scars ([]), blemishes ([]),
  eyes.color ('#ff0000' hardcoded — live bug). Recovery filters lack
  'outfit_' (upperBody) and 'socks_' (footwear).
- `src/data/schemas.ts` (6,597 B): EXISTS (FCreationSaveProfile,
  FEquippedItem, InjuryPersistence). Both importers point here.
- `src/pages/CreationSuite.tsx` (2,016 lines): face panels (dead buttons:
  head shapes, teeth, scars, blemishes), makeup (4), hair (4+4), weight
  class (4 templates), headwear (4), masks (4), accessories (5),
  model/mixparts panels (frontend lane — LEAVE ALONE), attire slot
  routing (viewProfile + handleAttireChange), K2Shell + counters.
- `src/components/wwe2k/`: BodyPartsScreen (11 slider rows + pose),
  UpperBodyScreen (6 rows, 2-option pickers), LowerBodyScreen (9 rows,
  row-click-wears), AttireScreen (4 slot cards), K2CategoryList,
  K2SearchSort, k2Theme (K2_COLORS, K2_RED — use, don't invent).
- `src/data/customize-wiring.ts`: React→brick bridge. `setPart(f, cat,
  donorGlb, meshName)` — NO offsets param. CUSTOMIZE v1.4.0 has NO
  placement-offset API (verified: 'offset' hits are pagination/fit).
- tsconfig `include: ["*.ts"]` — the React tree is NOT type-checked by
  `npm run build`. package.json is the daemon package.

## Decisions (deviations from the wiring doc / brief, all recorded)

1. NO CAPS overrides "layer stack enforces 60/40" (brief + PLAN). The UI
   shows the 2K numbers (40 body / 60 attire) as REFERENCE ONLY and never
   blocks. `LAYER_MAX_*` stay Infinity. Same for the scars "0/3" label —
   live count, no cap.
2. Teeth: keep `face.teeth: string` (the wiring doc's "add teeth?:
   FEquippedItem" was written blind — the field exists as a string).
   Store the TEETH part itemId; round-trip via EquippedItems ('teeth_').
3. Scars/blemishes: keep `string[]` (store part itemIds), round-trip via
   EquippedItems ('scar_'/'blemish_'). NOT FEquippedItem[] (type churn).
4. `caw2k26PartsForCategory` (caw2k26.ts) reads the EMPTY placeholder list
   — the UI uses `caw2k26PartsByCategory` from caw2k26-parts-wiring.ts.
   Fix the docstring, don't re-point (would cycle: wiring imports caw2k26).
5. Slot statuses: static table in caw2k26.ts copied from the merged
   slots JSON (25/23/6), cited to source + PS-2 #483. The React app can't
   read the brick's runtime JSON at compile time. PS-9 keeps them in sync.
6. Row matching uses the FULL category prefix
   (`<idPrefix><category_lower>_`), not the bare idPrefix — 13 prefixes
   are shared across categories. Two true collisions need exclusion:
   UNDERWEAR vs UNDERWEAR_DESIGN, MASK vs MASK_DESIGN
   (`itemMatchesCategory` excludes longer shadowing prefixes).
7. LowerBodyRow redesign: trunks/pants/shorts ids go away; rows become
   bottoms/tights/underwear (+knee/socks/kickpads/boots). No sub-type
   split (records carry no tags — wiring doc forbids guessing).
8. Accessories: replace-per-category (setCategoryItem), NOT toggleAccessory
   per part — toggling 325 elbow-pad variants on at once is wrong. 2K is
   one item per slot. Legacy singletons keep toggle.
9. Layer-stack UI operates on the profile's equipped items directly
   (LayerOrder = stack order, Opacity = hide, ColorOverride = recolor),
   NOT via the LayerStack model (lossy bridge, no numeric placement).
   LayerStack stays for future decal work.
10. Body stack string layers (scars/blemishes/bodyArt) support
    delete + reorder-within-kind only (different stores, no LayerOrder).
    The attire stack (all items) gets full ops.
11. Placement offsets live in `caw2k26.placement` keyed by itemId, WH
    offsets shape. Persist + re-apply = save-profile round-trip. ENGINE
    application (moving the 3D part) is NOT in CUSTOMIZE v1.4.0 — a
    documented follow-up; the UI says so honestly.
12. SkinColors → torso.base; CASTextures → NEW `bodyDetail.skinTexture`
    (the caw2k26 table lists both as torso.base — they'd fight over one
    slot).
13. EYELASHE → face.eyelashes (native string field, now round-tripped);
    EYE → NEW `faceExtras.eyes` (face.eyes is morph numbers, no part
    slot). `faceExtras.eyelashes` removed (superseded).
14. Two-Tone Hair included (wiring doc §1.1 NEW row; PLAN §7 Q5 left it
    to the coordinator — the type already exists, the UI is small).
    Plus a primary Hair Colour picker (needed for Big Cash's gray).
15. Eye color persistence fixed as a drive-by (EyeColor save field) —
    the picker exists but the serializer dropped the color (reset to red
    on every load). 3 lines, in the serializer I'm already editing.
16. Legacy options KEPT alongside catalog pickers (wiring doc §1.6
    "extend"; same for upper/lower legacy ids as compact Legacy groups).
    Legacy profiles keep working; picking a catalog part replaces the
    legacy item in that slot (prefixes kept in match lists).
17. Face morph sliders: OUT of scope (wiring doc §1.2 — no onChange today,
    2K26 face morphs decode later). Model/MixParts panels: OUT of scope
    (frontend lane). ThreePreview: OUT of scope (doesn't read profile
    parts — the browser is profile-level; engine application is the
    loader/brick's job).

## Files

### Edit
- `src/data/caw2k26.ts` — partCount ×54; slot-status table + helper;
  faceExtras (drop eyelashes, add eyes); bodyDetail.skinTexture;
  PartPlacement + placement on the block; docstring fixes.
- `src/data/schemas.ts` — Caw2k26? + EyeColor? on FCreationSaveProfile.
- `src/types/character.ts` — caw2k26? on profile; 6 optional sliders;
  serializer round-trips (sliders, teeth/lash/scars/blemishes,
  outfit_/socks_ filters, EyeColor, Caw2k26).
- `src/data/layers.ts` — category-prefix helpers (categoryFullPrefix,
  itemMatchesCategory, setCategoryItem, categoryItem); bodyLayersUsed +
  bodyArt; BodyZone +5 (back/buttocks/arms/upperLegs/lowerLegs);
  upper/lower row counters (prefix/category matching); LowerBodyRow
  redesign; stack-item ops (reorder/remove/opacity/color);
  LAYER_2K_BODY/ATTIRE reference constants (display only).
- `src/pages/CreationSuite.tsx` — all face panels, weight class,
  headwear/masks/accessories, 'layers' attire view, weightClass fix.
- `src/components/wwe2k/BodyPartsScreen.tsx` — 5 new slider rows, skin/
  hair/paint/veins pickers, layer-stack row, Arms 2nd slider.
- `src/components/wwe2k/UpperBodyScreen.tsx` — catalog pickers per row.
- `src/components/wwe2k/LowerBodyScreen.tsx` — row redesign + pickers.

### New
- `src/components/wwe2k/PartBrowser.tsx` — category tabs + counts +
  status badges, K2SearchSort, paged grid (50), single/toggle modes,
  None row, "decode pending" empty state. Exports SlotStatusBadge +
  partNameForItemId.
- `src/components/wwe2k/PlacementPanel.tsx` — 9 sliders (pos/rot/scale)
  + reset + honest engine note.
- `src/components/wwe2k/LayerStackPanel.tsx` — body/attire stacks,
  WH ops (delete/hide/swap-via-browser/recolor/reposition/layer
  up-down), 2K reference header, embedded PlacementPanel.

## Big Cash acceptance (§5)
Pants/singlet (BOTTOMS + TOPS/OUTFITS) + leather vest as a SEPARATE
entrance piece (JACKETS on entrance1) + gray long loose hair (HAIR +
gray color). Gray beard is PS-7, NOT PS-8. Proof: scripted UI build +
screenshots + saved-profile JSON.

## Verification
- Node harness (tsx): serializer round-trip (old save + new save),
  counters, category matching (incl. the 2 collisions), slot table
  (25/23/6), partCount totals (14,440).
- tsc --noEmit on the pure-TS modules (scratch tsconfig) +
  transpile-check the TSX.
- Playwright screenshots: PartBrowser (category tabs + search + paging),
  layer stack (attire + body), placement panel, Big Cash build.
  Real-app render if the sparse clone + Vite build works; otherwise a
  minimal harness rendering the screens directly.
