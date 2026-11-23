# CreationSuite 2K26 wiring notes (apply on landing)

Exact edits to wire the 2K26 CAW data (`src/data/caw2k26.ts` +
`src/data/caw2k26-parts.ts`, generated) into the Creation Suite. Written
against `src/pages/CreationSuite.tsx` as read 2026-11-20 (branch
`wwe2k-wireup`, commit `13350fe`); verify line context before applying —
the file moves fast.

## 0. Precondition

`caw2k26-parts.ts` must exist (decoder run, approved). Until then the
panels below keep their hardcoded lists and `caw2k26PartsForCategory`
returns `[]` — the UI must show "2K26 parts: decode pending" in that case,
never an empty grid with no explanation.

## 1. CreationSuite.tsx — replace the hardcoded lists

Import at the top:

```ts
import {
    caw2k26PartsForCategory,
    caw2k26CategoryReady,
} from '../data/caw2k26';
import { CAW2K26_PARTS } from '../data/caw2k26-parts';
```

(`CAW2K26_PARTS` is imported for its side effect of registering the
generated parts; `caw2k26PartsForCategory` reads the module-level list.
If the generated module instead exports its own list, re-point the helper
— see the decoder README.)

### 1.1 Face → Hair & Facial Hair (`renderFacePanel`, panelId `'hair'`)

- Hair Style: replace
  `['hair_short', 'hair_long', 'hair_dreadlocks', 'hair_mohawk']`
  with `caw2k26PartsForCategory('HAIR')`. Button label = `part.name`,
  onClick sets `hair.style` to `makeItem(part.itemId)`. Keep the same
  selected-state check (`profile.hair.style.ItemID === part.itemId`).
- Facial Hair: replace `['none', 'beard_full', 'beard_goatee',
  'beard_stubble']` with `[{ itemId: 'none', name: 'None' },
  ...caw2k26PartsForCategory('GOATEE'),
  ...caw2k26PartsForCategory('MUSTACHE'),
  ...caw2k26PartsForCategory('SIDEBURNS')]`. Same onClick (sets
  `hair.facialHair`).
- NEW row under Facial Hair: Shave Designs from
  `caw2k26PartsForCategory('HAIR_SHAVE_DESIGNS')`, stored at
  `profile.caw2k26.hairExtras.shaveDesign` (see §3).
- NEW row: Two-Tone Hair — two colour inputs + blend-position and
  sharpness sliders, stored at `profile.caw2k26.hairExtras.twoTone`.

### 1.2 Face → Head & Face (`renderFacePanel`, panelId `'face'`)

- Head shapes: replace `['head_default', 'head_oval', 'head_square',
  'head_round', 'head_sharp']` with
  `caw2k26PartsForCategory('HEAD_TYPE')`. These buttons currently have NO
  onClick — add one storing `profile.caw2k26.faceExtras.headShape`.
- Teeth: replace `['teeth_normal', 'teeth_missing', 'teeth_gold']` with
  `caw2k26PartsForCategory('TEETH')`. Also no onClick today — add one
  storing `profile.face.teeth` (new field on the face type, §3).
- NEW rows (same button-grid pattern): Eyes (`EYE`), Eyebrows
  (`EYEBROW`), Eyelashes (`EYELASHE`), Lips (`LIP`) → store in
  `profile.caw2k26.faceExtras`. Eye colour input stays as-is.
- Face morph sliders (Jaw_Width etc.) have no onChange today — out of
  scope for this wiring; 2K26's face morphing lives in
  `CASFaceStructure.jsfb` / `CASFacialParts.jsfb`, decoded later.

### 1.3 Face → Face Details (`renderFacePanel`, panelId `'face_details'`)

- Facial Scars: replace the 8 hardcoded `scar_*` ids with
  `[...caw2k26PartsForCategory('SCARS'),
  ...caw2k26PartsForCategory('MARKS_SCARS')]`. Buttons have NO onClick
  today — add toggle behaviour writing `profile.face.scars`
  (FEquippedItem list, `makeItem(part.itemId)`). The "0/3 Layers" label
  becomes `{profile.face.scars.length}/3 Layers`.
- Blemishes: replace the 5 hardcoded `blemish_*` ids with
  `[...caw2k26PartsForCategory('HEAD_BLEMISHES'),
  ...caw2k26PartsForCategory('HEADWRINKLE')]`, same toggle pattern into
  `profile.face.blemishes`.

### 1.4 Face → Makeup (`renderFacePanel`, panelId `'makeup'`)

- Face Paint: replace `['paint_none', 'paint_warrior', 'paint_skull',
  'paint_clown']` with `[{ itemId: 'paint_none', name: 'None' },
  ...caw2k26PartsForCategory('FACE_PAINT')]` — keep the existing onClick
  (it already writes `face.paintLayers`).
- NEW block under Face Paint: Makeup from
  `caw2k26PartsForCategory('MAKE_UP')`, writing `face.makeupLayers`
  (same single-select pattern).

### 1.5 Weight Class → Base Body Template (`renderWeightClass`)

- Replace `['lightweight_A', 'heavyweight_A', 'cruiserweight_A',
  'giant_A']` with `caw2k26PartsForCategory('BODY_TYPE')` (40+ templates
  in 2K26). Same onClick (sets `profile.bodyTemplate` to the item id).
  The `weightClass` derivation (`profile.bodyTemplate.split('_')[0]`)
  must handle 2K26 ids (`body_2k26_*` → split gives `body`) — use the
  part name for display instead of the id prefix.

### 1.6 Attire → Headwear / Masks / Accessories

- Headwear (`renderHeadwearPanel`): extend the 3 options with
  `caw2k26PartsForCategory('CAP_HATS')` +
  `caw2k26PartsForCategory('HORN')`. Same `setSlotItem` call — the
  `headwear_2k26_` prefix is already covered by the `['headwear_', 'hat_',
  'head_']` match list.
- Masks (`renderMasksPanel`): extend the 3 options with
  `caw2k26PartsForCategory('MASK')` +
  `caw2k26PartsForCategory('MASK_DESIGN')`. Same single-select pattern.
  Remove the "Mask styles need checking" note once the real list lands.
- Accessories (`renderAccessoriesPanel`): extend the 5 options with
  `caw2k26PartsForCategory('GLASSES')` +
  `caw2k26PartsForCategory('PIERCE')` +
  `caw2k26PartsForCategory('BELT')` +
  `caw2k26PartsForCategory('WRIST')` +
  `caw2k26PartsForCategory('ARM_ACCESSORY')` +
  `caw2k26PartsForCategory('UPPER_ACCESSORY')` +
  `caw2k26PartsForCategory('ELBOW_PADS')` +
  `caw2k26PartsForCategory('KNEE_PADS')`. Same `toggleAccessory` pattern
  (all use the `acc_` prefix, so they round-trip).

### 1.7 Body / Upper Body / Lower Body screens

`BodyPartsScreen`, `UpperBodyScreen`, `LowerBodyScreen` (in
`src/components/wwe2k/`) were NOT read by this lane — the exact edits
need a read of those files first. The design:

- **BodyPartsScreen**: add the 2K26 body categories — Skin Colour
  (`SkinColors`), Skin Texture (`CASTextures`), Body Hair
  (`BODY_HAIR_ARM/BACK/FRONT/LEG` → `profile.caw2k26.bodyDetail`),
  Body Paint (`BODY_PAINT_ARM/BACK/FRONT/LEG` →
  `profile.caw2k26.bodyArt`), Veins (`BODY_VEIN`). Add the 6 new morph
  sliders (back, buttocks, armsUpper, armsLower, legsUpper, legsLower)
  alongside the existing body sliders. Body-paint items count as BODY
  layers (out of 40) — extend `bodyLayersUsed` in `layers.ts` to count
  `caw2k26.bodyArt` entries.
- **UpperBodyScreen**: Tops (`TOPS` → `shirt_2k26_*`), Jackets
  (`JACKETS` → `jacket_2k26_*`), Outfits (`OUTFITS` + `COMBINATION` →
  `outfit_2k26_*`), Brassiere (`BRASSIERE`). Elbow pads already have a
  row — feed it the `ELBOW_PADS` parts.
- **LowerBodyScreen**: Bottoms (`BOTTOMS` → pants row via `lower_2k26_*`
  prefix; split by sub-type after decode IF the records carry tags —
  do not guess sub-types), Tights (`TIGHTS`), Underwear (`UNDERWEAR` +
  `UNDERWEAR_DESIGN`), Knee pads (`KNEE_PADS`), Kickpads (`KICKPADS`),
  Socks (`SOCKS`), Shoes (`SHOES`).

## 2. layers.ts — counter changes (exact-match → prefix-match)

`upperBodyRowCount` / `lowerBodyRowCount` check several ids with `===`,
so 2K26 variant ids won't light up the rows:

- `i.ItemID === 'acc_elbowpads'` → `i.ItemID.startsWith('acc_elbowpads')`
  (elbowLeft / elbowRight rows).
- `i.ItemID === 'acc_kneepads'` → `i.ItemID.startsWith('acc_kneepads')`
  (kneeLeft / kneeRight rows).
- `i.ItemID === 'lower_tights'` → `i.ItemID.startsWith('lower_tights')`
  (tights row). Same for `lower_pants` / `lower_shorts` if those rows
  gain 2K26 parts.
- `i.ItemID === 'footwear_kickpads'` → `i.ItemID.startsWith('footwear_kickpads')`
  (kickpads row); the boots row already excludes kickpads by exact id —
  change that exclusion to `startsWith('footwear_kickpads')` too, and
  keep excluding `socks_*`.
- `bodyLayersUsed`: add `caw2k26.bodyArt` entries to the body-layer
  count (paint on the body is a body layer in 2K26's 40-layer budget).

## 3. types/character.ts — profile additions

(NOT read by this lane — verify field names against the file first.)

- Add `caw2k26?: Caw2k26ProfileBlock` to `SuperstarProfile`
  (type imported from `../data/caw2k26`).
- Add body sliders: `back`, `buttocks`, `armsUpper`, `armsLower`,
  `legsUpper`, `legsLower` (all 0–100, default 50) to `bodySliders`.
- Add `teeth?: FEquippedItem` to the face type (TEETH parts).
- Serializer: round-trip `caw2k26` + the new sliders + `face.teeth`
  (follow the existing `createDefaultProfile` / `SuperstarSerializer`
  pattern; old saves without these fields must keep loading — everything
  new is optional with defaults).
