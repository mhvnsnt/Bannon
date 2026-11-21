# WWE 2K26 Create-A-Superstar in Bannon

**Status 2026-11-20:** system inventoried + wired at the category level.
The 54 part categories, 12 body-morph regions, limits, and profile
extensions are in `src/data/caw2k26.ts`; the full file inventory is in
`assets/creation/wwe2k26-caw-catalog.json`. **Part names per category are
NOT decoded yet** — the decoder (`tools/caw2k26/decode_jtables.py`) is
written and waiting on approval to run against the pulled `.jsfb` files
(see §6). Nothing in this doc is guessed: part counts are null until the
decode lands.

## 1. What 2K26's creation system is

2K26's Create-A-Superstar (CAS) data lives in the `.cak` archives as
`.jsfb` files — Google FlatBuffers buffers (the moveset lane proved the
format on the moveset tables; the CAS tables are the same layer).

| Piece | Count | Where |
|---|---|---|
| Part tables ("jtables") | **54 categories** | `bakedfile02/CAS/jtables/` (50) + `bakedfile01/CAS/jtables/` (4) |
| Jtable bytes (expanded) | 12,978,652 | catalog totals |
| CAS system files | 41 `.jsfb` | `bakedfile01/CAS/` + `bakedfile02/CAS/` |
| Body-morph regions | 12 (×2 target files) | `bakedfile01/CAS/Body_Morph/` |
| Default archetypes / personas / appearances | 8 files (M+F) | `bakedfile01/CAS/Defaults/` |
| Face-deformation tables | 9 (8 named CAWs + 1 test) | `bakedfile01/CAS/FaceDeformationDataTables/` |
| Shared body/face textures | 61 `.dds` | `bakedfile01/CAS/_Global/Textures/` (not pulled — textures, not data) |
| CAS screen definitions | 1 file, 159,872 B | `bakedfile02/UI/Screens/CAS/CAS_Screens.jsfb` (NOT in the subsets) |

The 54 categories split across Bannon's Creation Suite sections as
**Face 18 / Body 12 / Attire 24**. Every category is mapped to a Bannon
screen, view, profile field, and item-id prefix in `caw2k26.ts`.

### 1.1 The 54 categories

**Face — Head & Face:** HEAD_TYPE, HEAD_OTHER, EYE, EYEBROW, EYELASHE, LIP, TEETH.
**Face — Details:** HEAD_BLEMISHES, HEADWRINKLE, MARKS_SCARS, SCARS.
**Face — Makeup:** FACE_PAINT, MAKE_UP.
**Face — Hair:** HAIR, HAIR_SHAVE_DESIGNS, GOATEE, MUSTACHE, SIDEBURNS.
**Body:** BODY_TYPE, SkinColors, CASTextures, BODY_HAIR_ARM/BACK/FRONT/LEG,
BODY_PAINT_ARM/BACK/FRONT/LEG, BODY_VEIN.
**Attire — Upper:** TOPS, JACKETS, OUTFITS, COMBINATION, BRASSIERE,
ELBOW_PADS, WRIST, ARM_ACCESSORY, UPPER_ACCESSORY.
**Attire — Lower:** BOTTOMS, TIGHTS, UNDERWEAR, UNDERWEAR_DESIGN,
KNEE_PADS, KICKPADS, SOCKS, SHOES.
**Attire — Headwear:** CAP_HATS, HORN. **Masks:** MASK, MASK_DESIGN.
**Attire — Accessories:** GLASSES, PIERCE, BELT.

Biggest tables by bytes: SHOES (1,444,104), JACKETS (1,134,776), TOPS
(915,008), BOTTOMS (816,624), WRIST (762,648), ARM_ACCESSORY (766,688),
KNEE_PADS (720,800), HAIR (646,128). Byte size is NOT a part count — a
table can be big because its records are wide.

### 1.2 Body morphing (2K26's headline CAS feature)

2K26 added per-region body morphing: Neck, Shoulders, Chest, Stomach,
Back, Buttocks, Arms, Arms_Upper, Arms_Lower, Legs, Legs_Upper, Legs_Lower.
Each region ships a `_00000` (min) and `_10000` (max) target file.
Bannon's `bodySliders` already has neck/arms/armLength/chest/waist/
shoulders/hips/legs/legLength/headSize — the 2K26 system adds **6 new
sliders**: back, buttocks, armsUpper, armsLower, legsUpper, legsLower
(2K26 splits upper/lower arms and legs; Bannon has one slider each plus
lengths). `CAW2K26_MORPH_REGIONS` in `caw2k26.ts` carries the mapping.

### 1.3 2K26 limits (official, 2K Ringside Report)

200 CAW save slots (doubled from 100), 40+ body templates, 60 attire
layers + 40 head/body layers per wrestler (already in `layers.ts`), 2,000
Create-An-Image slots, two-tone hair colour blending (two colours + blend
position + sharpness — Bannon's hair colour is a single colour today).

### 1.4 Defaults: archetypes, personas, appearances

`CAS/Defaults/` holds Male/FemaleSuperstarArchetypes, Male/FemaleSuperstarPersonas,
and Male/FemaleCharacterAppearances + ColorDefaults + CreateCharAnimData.
These are 2K26's starting templates — the "pick a style, then customize"
flow. Bannon's `PersonasScreen` already has a personas list; the 2K26
persona templates land there after decode (the persona *names* are inside
the `.jsfb` files, not the catalogs).

## 2. How it maps onto Bannon's Creation Suite

Bannon's suite is already built to look like 2K (`src/pages/CreationSuite.tsx`):
FACE / BODY / ATTIRE / PERSONAL INFORMATION / WEIGHT CLASS / FIGHTING STYLE /
STATISTICS. The 2K26 categories drop into the existing screens:

| 2K26 category group | Bannon screen | Bannon profile field |
|---|---|---|
| HAIR / GOATEE / MUSTACHE / SIDEBURNS / HAIR_SHAVE_DESIGNS | Face → Hair & Facial Hair | `hair.style`, `hair.facialHair`, `caw2k26.hairExtras` |
| EYE / EYEBROW / EYELASHE / LIP / TEETH / HEAD_* | Face → Head & Face | `face.*`, `caw2k26.faceExtras` |
| SCARS / MARKS_SCARS / HEAD_BLEMISHES / HEADWRINKLE | Face → Face Details | `face.scars`, `face.blemishes` |
| FACE_PAINT / MAKE_UP | Face → Makeup & Facepaint | `face.paintLayers`, `face.makeupLayers` |
| BODY_TYPE / SkinColors / BODY_HAIR_* / BODY_PAINT_* / BODY_VEIN | Body → Body Parts | `bodyTemplate`, `torso.base`, `caw2k26.bodyDetail`, `caw2k26.bodyArt` |
| TOPS / JACKETS / OUTFITS / COMBINATION / BRASSIERE | Attire → Upper Body | `clothing.upperBody` |
| ELBOW_PADS / WRIST / ARM_ACCESSORY / UPPER_ACCESSORY | Attire → Upper Body / Accessories | `accessories` |
| BOTTOMS / TIGHTS / UNDERWEAR | Attire → Lower Body | `clothing.lowerBody` |
| SHOES / SOCKS / KICKPADS | Attire → Lower Body | `clothing.footwear` |
| KNEE_PADS | Attire → Lower Body / Accessories | `accessories` |
| CAP_HATS / HORN | Attire → Headwear | `clothing.headwear` |
| MASK / MASK_DESIGN | Attire → Masks | `masks` |
| GLASSES / PIERCE / BELT | Attire → Accessories | `accessories` |

**Item-id prefixes are load-bearing.** The save profile's loader only
picks list-slot items back up when the id starts with the right prefix
(`layers.ts` note): footwear `footwear_`/`boots_`/`shoes_`, headwear
`headwear_`/`hat_`, masks `mask_`, accessories `acc_`. Every 2K26 id
prefix in `caw2k26.ts` follows this rule.

**Two counter changes needed in `layers.ts`** (exact-match → prefix-match),
because 2K26 parts carry variant ids:
- `upperBodyRowCount` / `lowerBodyRowCount` check `acc_elbowpads`,
  `acc_kneepads`, `lower_tights`, `lower_pants`, `lower_shorts`,
  `trunks_default`, `footwear_kickpads` by exact id. 2K26 variants
  (`acc_elbowpads_2k26_*`, …) won't light up the rows until those checks
  use `startsWith`. See `CreationSuite-2K26-WIRING.md`.

**New optional profile fields** (all under one `caw2k26?` block, so old
saves keep loading): bodyDetail (hair/veins), bodyArt (body paint),
faceExtras (brows/lashes/lips/head shape), hairExtras (shave design +
two-tone), archetype, personaTemplate, morphs (per-region 0–100). Types
in `caw2k26.ts` (`Caw2k26ProfileBlock`).

## 3. What the suite replaces

Today the Face/Attire panels use hardcoded placeholder lists:

| Panel | Today (hardcoded) | After decode |
|---|---|---|
| Hair Style | 4 (`hair_short/long/dreadlocks/mohawk`) | full HAIR table |
| Facial Hair | 4 (`none/beard_full/goatee/stubble`) | GOATEE + MUSTACHE + SIDEBURNS tables |
| Facial Scars | 8 hardcoded | SCARS + MARKS_SCARS tables |
| Blemishes | 5 hardcoded | HEAD_BLEMISHES + HEADWRINKLE tables |
| Face Paint | 4 (`none/warrior/skull/clown`) | FACE_PAINT table |
| Teeth | 3 (`normal/missing/gold`) | TEETH table |
| Head shapes | 5 (`default/oval/square/round/sharp`) | HEAD_TYPE table |
| Headwear | 3 (cap/bandana/beanie) | CAP_HATS + HORN tables |
| Masks | 3 (luchador/skull/hood) | MASK + MASK_DESIGN tables |
| Accessories | 5 (glasses/necklace/wristbands/elbow/knee) | GLASSES + PIERCE + BELT + WRIST + ARM/UPPER_ACCESSORY + pads tables |
| Body templates | 4 (`lightweight/heavyweight/cruiserweight/giant _A`) | BODY_TYPE table (40+ in 2K26) |

The wiring notes (`src/pages/CreationSuite-2K26-WIRING.md`) give the exact
edits per panel: replace the hardcoded array with
`caw2k26PartsForCategory('HAIR')` etc., keeping the same button/selection
code.

## 4. Companion catalogs (don't redo)

- **XIX** (`assets/creation/wmxix-caw-catalog.tsv`, 2,690 rows): same zone
  vocabulary (Hair/Shoes/Wrist/Knee/Elbow/Face/Upper_Body/Lower_Body).
  Meshes still on the ISO.
- **No Mercy** (`assets/creation/nomercy-mesh-pool-index.json`, 3,570
  entries): meshes in `mhvnsnt/wwe-wrestler-models`, mostly unlabeled —
  part identification is open work, do not guess an identity from a file id.
- **2K19 (Genesis guide):** POFO body model (height 2-byte code, weight,
  gender) + 10-attire slot model. 2K26's CharProfileTable is the POFO
  replacement (922 profiles) — the moveset lane has it; body fields join
  here when decoded.

## 5. What is NOT in this lane

- **Part meshes / textures.** The jtables are the part *lists*; the 3D
  geometry lives in the character `.mcd` files (models lane) and the CAS
  `_Global` textures were deliberately not pulled. A part with no mesh
  shows in the browser but can't render on the body yet — the browser
  must show "mesh pending" state, never a fake preview.
- **Arenas, UI/HUD, movesets, move→clip linkage** — separate lanes.
- **CAS_Screens.jsfb** (the official menu layout) — not in the extracted
  subsets; needs a re-pull (disk-blocked, §6).
- **The other 8 CAKs** — unextracted; any CAS content in them is unknown.

## 6. Gaps + what unblocks them

| Gap | Blocker | Unblock |
|---|---|---|
| Part names/counts per category | Decoder not run — pulled `.jsfb` files flagged by an execution-risk check 2026-11-20 | Mars/parent approves processing the pulled files → run `tools/caw2k26/decode_jtables.py` survey → dump → emit-ts |
| CAS_Screens.jsfb (official menu layout) | Not in the extracted subsets | Re-extract from bakedfile02 (needs VM disk relief: 2.2 GB free 2026-11-20 ~10:17) |
| Part meshes | Geometry is in `.mcd` files (models lane) + CAS textures not pulled | Models lane's `.mcd`→GLB work; CAS texture pull after disk relief |
| bakedfile03 jtable copies (BODY_TYPE, HEAD_TYPE) | Newer versions exist in bakedfile03 | Diff against bakedfile01 after decode |
| 8 unextracted CAKs | VM disk (2.2 GB free) | Volume expansion or TeraBox move (needs Mars's Oracle sign-in + code) |

## 7. Sources

- CAK catalogs: `bannon-verify-and-complete/lanes/sourcing-2k25-2k26/bakedfileXX-catalog.json.gz`
  (Aurora CAK Foundry headless list; GPL-3.0 tool, source on the VM).
- Extracted subsets: Oracle VM `/data/2k/extracted/2k26-subsets/` (6 of 14 CAKs).
- `.jsfb` = FlatBuffers: moveset-library-2k SPEC §1.2 + `work/jsfb_walk.py`,
  `work/jsfb_stage2.py` (the decoder here follows the same approach).
- 2K26 CAS features/limits: 2K Ringside Report — Universe and Creations
  (2k.com); Operation Sports 2K26 Creation Suite report.
- 2K19 reference: Genesis User Guide v1.05 (2KLive/Genesis).
- Pre-made parts hunt (2026-11-20): CakeView is PWM Mods' closed,
  Patreon-gated CAK baker (no source, no jtable decode); Gorilla Model
  Formatter converts 2K25 models → 2K26 (Patreon binary, needs CakeView);
  Aurora Forge is a workflow/planning companion, not a decoder; Smacktalks
  CAW work is CheatEngine memory edits, no jtable decode. **No public
  jtable decoder exists** — the decode in `tools/caw2k26/` is the new work.
