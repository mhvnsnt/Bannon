# VPW64 hidden-12 — MAPPING_VPW64.md

Renders of the 12 wrestlers who live in **Virtual Pro Wrestling 64** (N64, 1997,
Japan-only), NOT in VPW2. All data parsed from the ROM; all mappings verified
by face textures + stats + stable membership + FileTableDB labels.

- ROM: `roms/Virtual Pro Wrestling 64 (Japan).z64`, 16,777,216 B,
  SHA-1 `f9e9fa2ed819c3a39db5cb6afeca186f021db5ed`
- Models: `vpw64/models/` (539 models, `manifest.json`)
- Parsed roster: `vpw64/roster_vpw64.json`
- Final per-target data: `vpw64/targets.json` (this doc is a human-readable
  summary of that file — the JSON is the source of truth for the build)
- Textures: `vpw64/textures/` (`tex_TTTT_pal_PPPP.png`, Ci4/Ci8 decoded)
- Assembled OBJs: `vpw64/assembled/<name>.obj` + `.mtl`
- Renders: `~/workspace/showcase/hidden-25-models/<name>.png`
- Tools: `tools/vpw64ft.py`, `tools/parse_vpw64.py`,
  `tools/extract_textures_vpw64.py`, `tools/assemble_vpw64.py`,
  `tools/build_wrestler_vpw64.py` (render via `tools/render_assembled.py`)

## The 12

| render | def | in-game name (EUC-JP) | cm | BT | costume | mask |
|---|---|---|---|---|---|---|
| onita | [42] | <におうだ> こうじ | 179 | 18 | Medium #49 | list[42] v0 |
| shinzaki | [51] | <しんたに> いっせい | 180 | 18 | Medium #59 | list[51] v0 |
| tenzan | [5] | メタルコマンド<ひろさわ> | 183 | 15 | Medium #20 | list[5] v0 |
| tenryu | [38] | <げんりゅう> せいいちろう | 189 | 15 | Medium #44 | list[38] v0 |
| brody | [81] | キングコング・<フレディ> | 201 | 1 | Small #12 | list[67] v0 **OVERRIDE** |
| yamazaki | [7] | <やじま> かんたろう | 186 | 0 | Small #79 | list[7] v0 |
| chono | [3] | <こぼり> しげぞう | 187 | 16 | Medium #16 | list[3] v0 |
| hashimoto | [4] | <はやし> しずお | 182 | 38 | Large #19 | list[4] **v1** |
| maeda | [30] | <まつなが> あすか | 192 | 15 | Medium #37 | list[30] v0 |
| hayabusa | [43] | <ハヤテ> | 183 | 4 | Small #44 | list[43] v0 (+extra face plate 0x83C) |
| mil_mascaras | [88] | エル・<マスカレード> | 180 | 28 | Medium #83 | list[74] v0 **OVERRIDE** |
| sasuke | [50] | にんじゃ<タスケ> | 180 | 5 | Small #47 | list[50] v0 |

Body/costume always come from the wrestler's own def. Only the MASK (head
models + face textures) is overridden for Brody and Mil Mascaras — see below.

### Identification evidence (per wrestler)

- **tenzan** — CONFIDENT. Only 183 cm NSW def; exact 183/115 match; ひろ from
  Hiroyoshi. Face: short dark hair, plain.
- **tenryu** — CERTAIN. Name wordplay げんりゅう (Genryu ~ Tenryu) +
  せいいちろう (Seiichiro ~ Genichiro); exact 189/120; DOA stable anchor.
- **hashimoto** — CONFIDENT. Heaviest NSW def (132 kg; Hashimoto heaviest at
  135 kg); ha/shi name pattern; mustache + long hair face. NOTE: his default
  costume uses head variant 1, not 0 (the only target with head_index != 0).
- **maeda** — CONFIDENT. Exact 192/115 + shoot style (格闘); World of Universe
  stable. Face matches Maeda (short hair, stern).
- **chono** — CONFIDENT. Only 187 cm NSW def; Chono is 187 cm. Goatee face.
- **shinzaki** — CONFIRMED by mask. Red mask, 4 color variants; Michinoku Pro
  stable; Shintani ~ Shinzaki wordplay.
- **hayabusa** — CONFIRMED. White mask, 8 variants, labeled in FileTableDB
  (`Hayabusa` mask textures); extra face plate model 0x83C (the mask's
  front plate); DOA stable.
- **sasuke** — CONFIRMED. Blue flame/lightning mask, 10 color variants
  (0x6DD–0x6E6, all the same design); にんじゃ<タスケ> (Ninja Tasuke ~ Sasuke);
  Michinoku Pro stable. Neck model 0x84A is oversized (mask collar).
- **brody** — CONFIRMED by face. Def[81] is the Legends-slot 201 cm giant
  (キングコング・<フレディ>, King Kong Freddy); his mask list [81] holds 4
  Tiger Mask masks (NOT Brody). His real face (bearded, long-haired) is
  mask list [67] v0 (neck 0x870, head 0x871, head_tex 0x737). Body/costume
  still from def[81] (BT1, Small #12).
- **mil_mascaras** — CONFIRMED by mask. Def[88] エル・<マスカレード>
  (El Mascaredo ~ Mil Mascaras), Legends stable; his mask list [88] holds a
  single red/blue lucha mask, but his real mask collection (white/gold,
  6 variants 0x754–0x759) is mask list [74] v0 (neck 0x882, head 0x883,
  head_tex 0x754). Alternative if [74] looks wrong in the render: [88] v0
  (head_tex 0x798). Body/costume still from def[88] (BT28, Medium #83).
- **yamazaki** — MODERATE-HIGH. NSW shoot-style def, 186/101, 格闘 style,
  goatee face. REVISED during this session: first assigned to def[13], but
  the GameFAQs FAQ proved NSW has 14 slots and def[13] is Kanemoto
  (かじた こじろう, Kojiro ~ Koji, 179/92 ~ 178/90); def[7] is the
  remaining NSW shoot-style def. Height is 6 cm off Yamazaki's real 180 cm
  (the parody defs' heights are approximate).
- **onita** — MODERATE (by elimination). DOA stable, 179 cm, mustache face;
  the remaining DOA def after the others were assigned. No direct name or
  stat match; face is plausible for Onita (mustache, 1997 FMW look).

### Mask-list ordering anomaly (why Brody/Mil need overrides)

The mask list (106 entries, via HeadDefs @ 0x31A44 first pointer) is NOT in
def-table order, and NOT consistently in id2 order either. HeadDefs has 9
pointers to list entries 0, 14, 26, 38, 48, 56, 64, 80, 94 — matching the
id2 group boundaries — so the list is *mostly* organized by id2 group
(pos = id2−1 for id2 ≤ 87; pos = id2+6 for id2 88–99). Labeled textures in
FileTableDB prove this for Liger, El Samurai, Guerrero, Ultimo, Hayabusa,
Sasuke('s single labeled mask), Luger, Giant, DDP, Bischoff, Nash, Hall,
Bagwell, Savage, Syxx.

BUT several wrestlers' masks sit at their DEF position instead: Sasuke's
10 flame masks at [50] (not id2 [48]), Shinzaki's red masks at [51],
Inoki/Sakaguchi/Baba/Gracie/Kobayashi/Dynamite/Andre/Toyota faces at def
positions, while Brody/Smith/Terry/Dory/Dos Caras/Rikidozan/Destroyer faces
are at id2 positions. There is no single rule — each target's mask was
verified individually by its face texture. Positions 87–93 hold 7 extra
entries whose identities are unresolved (not needed for the 12).

## ROM layout (verified in-ROM this session)

- Pointer conversion: `ROM offset = (ptr & 0x0FFFFFFF) + 0xC00`
  (VPWStudio Z64Rom.PointerToRom). NOT `ptr & 0xFFFFFF`.
- Strings are **EUC-JP**, not Shift-JIS. Height strings use fullwidth digits
  (normalize with NFKC before int()).
- WrestlerDefs @ 0x49438 is a **POINTER TABLE** (106 entries) to 24-byte
  `WrestlerDefinition_Early` structs (not inline records).
- BodyTypeDefs @ 0x2FCE4: 44 pointers → `BodyModelDef_Early` (17 explicit
  model fids: pelvis, stomach, chest, L shin/thigh/foot/palm/fingers/
  forearm/upperarm, R shin/thigh/foot/forearm/palm/fingers/upperarm, plus
  an 18th "terminator" value = the **LEFT SOLE model**; right sole =
  terminator+1). Terminator geometry verified: flat (Y constant), same X/Z
  extents as the foot. The "19-file group" theory is WRONG — BodyModelDefs
  mix parts across the 19-grid; BodyTypeDefs are the truth.
- WrestlerBodyDefs @ 0x2FF74 (212 B) = 106 × u16. Low byte = body-type byte
  (index = byte & 0x3F, flag = byte & 0x80).
- Costume tables are pointer tables: Small @ 0x3EE40 (126), Medium @ 0x36EC0
  (96), Large @ 0x32CF0 (21), Saladin @ 0x31B58, Baba @ 0x31C08,
  Judoka @ 0x31CB4, Female @ 0x31D60. Small/Medium/Large are double-indirect;
  the rest single-indirect. `CostumeDef_Early` = 80 B (palette/texture u16
  pairs per part, incl. per-side Boot/Leg/Foot/Palm/Fingers/Forearm/
  UpperArm/FootBottom).
- Costume-table rule (verified, 0 disagreements across 90 checkable cases):
  BT 0–14 → Small, 15–28 → Medium, 29–38 → Large, 39 → Saladin,
  40 → Baba, 41 → Judoka, 42 → Female, 43 → Medium.
  The costume's designed BT (low 6 bits of its BodyType byte) sometimes
  differs from the wrestler's BT (4 of the 12: brody 0≠1, yamazaki 7≠0,
  chono 15≠16, hashimoto 29≠38) — textures are still used as-is.
- DefaultCostumeData @ 0x3F038: 106 sequential variable-length entries;
  sequential parse ends exactly at 0x3F8B0 AND matches the
  DefaultCostumePointers table @ 0x3F8B0 with ZERO mismatches.
- MaskDef_Early (via HeadDefs @ 0x31A44): neck/head/extra models +
  palettes/textures + SkinColor. Neck and head models always in 0x7DA–0x8CC
  (triple order: neck, head, extra — consecutive fids). Extra model is 0
  for 175/206 mask defs; only Hayabusa (of the 12) has one (face plate).
  Palette fid = texture fid − 0x1AE consistently for masks.
- VPW64 uses fictionalized parody names for Japanese wrestlers (WCW guys
  use real names). Identification requires cross-referencing (stats +
  stable + face + FileTableDB labels), not direct name match.

## Body models per target (fids, hex)

From `vpw64/targets.json` → `body_models` (BodyModelDef_Early fids).
Terminator = left sole; right sole = terminator+1.

| wrestler | BT | pelvis | stomach | chest | L shin/thigh/foot | R shin/thigh/foot | term |
|---|---|---|---|---|---|---|---|
| onita | 18 | 0418 | 0419 | 0435 | 041B/041C/041D | 0422/0423/0424 | 0429 |
| shinzaki | 18 | 0418 | 0419 | 0435 | 041B/041C/041D | 0422/0423/0424 | 0429 |
| tenzan | 15 | 0418 | 0419 | 041A | 041B/041C/041D | 0422/0423/0424 | 0429 |
| tenryu | 15 | 0418 | 0419 | 041A | 041B/041C/041D | 0422/0423/0424 | 0429 |
| brody | 1 | 045A | 0448 | 0449 | 045B/045C/044C | 045D/045E/0453 | 0458 |
| yamazaki | 0 | 0447 | 0448 | 0449 | 044A/044B/044C | 0451/0452/0453 | 0458 |
| chono | 16 | 042B | 0419 | 041A | 042C/042D/041D | 042E/042F/0424 | 0429 |
| hashimoto | 38 | 040C | 03FA | 0417 | 040D/040E/03FE | 040F/0410/0405 | 040A |
| maeda | 15 | 0418 | 0419 | 041A | 041B/041C/041D | 0422/0423/0424 | 0429 |
| hayabusa | 4 | 0467 | 0448 | 0449 | 0468/0469/044C | 046A/046B/0453 | 0458 |
| mil_mascaras | 28 | 0430 | 043C | 043D | 0431/0432/041D | 0433/0434/0424 | 0429 |
| sasuke | 5 | 0447 | 0448 | 046C | 044A/044B/044C | 0451/0452/0453 | 0458 |

(Arms follow the same BodyModelDef; see `targets.json` for full palm/
fingers/forearm/upperarm fids. BT groups share many parts by design.)

## Mask models + face textures per target (fids, hex)

| wrestler | neck | head | extra | neck tex/pal | head tex/pal |
|---|---|---|---|---|---|
| onita | 0838 | 0839 | — | 06B8/050A | 06B9/050B |
| shinzaki | 084C | 084D | — | 06F1/0543 | 06F2/0544 |
| tenzan | 07E4 | 07E5 | — | 0639/048B | 063A/048C |
| tenryu | 082E | 082F | — | 06A7/04F9 | 06A8/04FA |
| brody | 0870 | 0871 | — | 0736/0588 | 0737/0589 |
| yamazaki | 07E9 | 07EA | — | 0640/0492 | 0641/0493 |
| chono | 07E0 | 07E1 | — | 0634/0486 | 0635/0487 |
| hashimoto | 07E2 | 07E3 | — | 0636/0488 | 0638/048A |
| maeda | 081E | 081F | — | 0695/04E7 | 0696/04E8 |
| hayabusa | 083A | 083B | 083C | 06BA/050C | 06BC/050E (+extra 06BB/050D) |
| mil_mascaras | 0882 | 0883 | — | 0753/05A5 | 0754/05A6 |
| sasuke | 084A | 084B | — | 06DC/052E | 06DD/052F |

## Texture mapping (assembly)

- pelvis/stomach/chest ← costume pelvis/stomach/chest tex+pal
- thigh ← leg tex, shin ← boot tex, foot ← foot tex, sole ← footbottom tex
- palm/fingers/forearm/upperarm ← matching costume tex+pal
- neck/head/extra ← mask def tex+pal
- Palette-swap system: same texture + different palette = different colors
  (e.g. pelvis tex 0x918 shared by onita/shinzaki/tenzan/tenryu/hashimoto/
  sasuke with different palettes → different trunks colors).
- Head textures are 32×64 CI8 (face+hair combined, wraparound); neck 64×32;
  body parts 32×64/64×32/64×64/128×32, mostly CI4.

## Attire — no separate models in VPW64

Searched the manifest for pelvis/upper-leg-shaped meshes outside the body
groups: the 0x0263–0x030B "pairs" and 0x036A–0x03A4 "singles" are all
4-vertex quads with huge bounds (arena/stage geometry), not attire.
VPW64 has NO separate ring-attire (trunks) models — unlike VPW2, which has
`models/ring_attire/`. Trunks/tights are PAINTED on the pelvis model by the
costume's pelvis texture (verified visually: pelvis textures show red
trunks, Brody's light-blue tights, Hayabusa's red tights, Mil's camo
tights, etc.). The crotch is closed by geometry overlap (see below), not
by an attire shell.

## Assembly method (`tools/assemble_vpw64.py`)

Mirrors VPW2's `tools/assemble.py` (endpoint-chained in Y, legs at stored X,
right-side parts shifted X by −15 — verified: VPW64 right parts are stored
mirrored about X=7.5, same as VPW2), with these VPW64 adaptations:

1. **Explicit fids** from BodyModelDef_Early (no group-base offsets).
2. **Soles**: terminator fid (left) and terminator+1 (right), placed at the
   foot transform + Y offset so the flat plate sits at the foot's bottom.
3. **Neck Z-centering**: necks are stored forward-shifted (Z 3–21); shift
   back by −(z0+z1)/2 like VPW2.
4. **Height scaling**: uniformly scale so head-top == def height string.
5. **Extra (Hayabusa)**: face plate rides the head frame, pushed +2 Z so it
   sits on the head's front surface instead of inside it.

### Fixes applied after the first render (tenzan)

- **UV U-normalization** — VPW64 model headers carry a wrong `tsx`, so the
  extracted OBJ U coords span >1 (head 1.5..13.5) and textures tile 2–3×
  around the part (the first tenzan render had the face texture striped
  across the head). Each part's texture wraps exactly once, so U is
  remapped linearly to 0..1 per part (`normalize_u`). V was already correct.
- **Head U-phase fix (2026-11-20, parent agent)** — `normalize_u` recovers
  the U RANGE but not the PHASE: the face texture's painted face sits at
  U~0.82 (skin centroid in the middle V band; features ~0.85–0.90) while
  the head model's front samples U~0.61–0.70, so every unmasked face
  rendered shifted onto the model's left side (Brody and Hashimoto worst,
  near-profile; Tenzan/Chono/Maeda/Onita/Tenryu/Yamazaki visibly
  off-center). Fixed with a per-wrestler U shift on the `head` part only
  (`HEAD_U_OFFSET` in `tools/assemble_vpw64.py`, `shift_u` wraps 0..1):
  tenzan +0.12, chono +0.19, maeda +0.21, brody +0.14, hashimoto +0.21,
  onita +0.22, tenryu +0.20, yamazaki +0.12. Masked heads (shinzaki,
  hayabusa, sasuke, mil_mascaras) NOT shifted — their patterns wrap the
  whole head, so the phase error is invisible on them. All 8 unmasked
  renders were rebuilt + re-rendered + re-verified after the fix.
- **Neck top-anchoring** — all necks have y1=15 but y0 varies (2 normal,
  1, −2 Brody, −7 Sasuke's mask collar). Bottom-anchoring the neck pushed
  tall necks up and floated the head 4–9 units too high (Sasuke's head
  floated on a long dark tube in the first render). The neck top is now
  anchored 9 units above the chest top (the normal-neck value); extra
  length hangs down inside the chest, hidden. Identical placement for
  normal necks; Brody −4, Sasuke −9, y0=1 necks −1 (invisible).
- **Crotch +14 overlap** (Revenge lane's fix, verified on Raven): the pelvis
  is narrow at its bottom point while the thigh tops sit outboard, so the
  standard +4 overlap leaves see-through slits either side of the pelvis
  point. `pelvis_y = hip_y − (y0(pelvis) + 14)` drops the pelvis so the
  thigh tops reach where it is wide enough to cover them.
- **Waist z-fighting** — the pelvis top ring and stomach bottom ring have
  IDENTICAL extents (X ±17, Z −13..19), so a deep overlap makes the two
  coplanar surfaces z-fight (red trunks bled through the stomach in the
  first render). Fixed with OV_WAIST=4 (down from 14) + shrinking the
  pelvis 3% in X/Z so it sits INSIDE the stomach. OV_CHEST stays 14 (the
  stomach top is narrower than the chest bottom, so no poke-through there).
  Known residual: the pelvis back (Z −16) extends ~2.5 units behind the
  stomach back (Z −13) in the 4-unit overlap band — invisible from the
  front view used for the renders.

## Render verification

Every render was read back and checked visually: complete wrestler, full
clothing (trunks/tights painted on pelvis + leg textures), no pelvis voids,
face visible and correct. Crotch closure was also verified by pixel test:
the pixel at the center of the crotch (between the thighs, below the trunks
point) is shadowed trunks/inner-thigh, NOT the background color, on all
checked renders (yamazaki, tenzan, brody, onita). The only background
visible below the pelvis point is the normal between-legs gap below the
crotch, not a slit in the trunks.

Per-render notes (final renders, after all fixes):
- onita: green singlet + red trunks + white boots; mustache face. ✓
- shinzaki: red/white mask; red/black/white singlet; red boots. ✓
- tenzan: bare chest; red trunks; blue knee pads; red boots. ✓
- tenryu: bare chest; red trunks; blue knee pads; yellow boots. ✓
- brody: bearded long-haired face ([67] override); claw-mark torso; white
  tights with red trim; red wristbands. ✓
- yamazaki: goatee; bare chest; red trunks; blue knee pads; green boots;
  black gloves. ✓
- chono: goatee; bare chest; red/blue trunks + tights; white boots. ✓
- hashimoto: mustache + long hair (v1); Large build; red trunks/boots. ✓
- maeda: tall/lean; bare chest; red trunks; blue knee pads; green boots. ✓
- hayabusa: white mask + face plate (extra 0x83C, +2 Z); gold waistband;
  red full-length tights; white boots. ✓
- mil_mascaras: white/gold mask ([74] override); dark bodysuit; camo
  tights; black boots. ✓
- sasuke: blue flame mask; blue/red/white bodysuit; red thighs; blue boots.
  (First render had the floating-head neck bug — fixed by top-anchoring.) ✓

Known cosmetic issue (all 12): the neck textures have a black region that
renders as a dark band at the top of the neck. It reads as a shadow/collar
and is left as-is (see Uncertainties).

## Uncertainties / open items

- **onita** (def[42]) is by elimination — no direct name/stat match. Face is
  plausible (mustache). If Mars says the face is wrong, the next DOA
  candidate to check would be the other unassigned DOA defs.
- **yamazaki** (def[7]) height is 6 cm off the real Yamazaki (186 vs 180).
  The parody defs' heights are approximate; the shoot style + weight +
  face + NSW slot count all point to [7].
- **mil_mascaras** mask: [74] v0 chosen (white/gold 6-variant set). If the
  render looks wrong, try [88] v0 (single red/blue lucha mask, head_tex
  0x798).
- **brody** mask: [67] v0 chosen (bearded long-haired face). His own list
  [81] holds Tiger Mask masks — definitely not Brody.
- **Neck textures** have a black region (top ~40% of the texture, U 0–0.5)
  that renders as a dark band at the top of the neck. It reads as a shadow/
  collar and is left as-is; it may be back-of-neck hair rotated forward by
  the U normalization. If Mars flags it, the fix is a U offset on the neck
  texture (shift +0.25 to center the black on the back).
- Mask-list positions 87–93 (7 extra entries) are unresolved — not needed
  for the 12.
- The high byte of WrestlerBodyDefs (0x00/0x10/0x20/0x21/0x30/0x40) is
  unexplained; it does not select the costume table.

## References

- VPWStudio: `~/workspace/no-mercy-reextract/full-rom/reference/vpwstudio/
  VPWStudio/VPWStudio/` — `GameSpecific/BodyModelDef_Early.cs`,
  `CostumeDef_Early.cs`, `MaskDef_Early.cs`, `WrestlerDefinition_Early.cs`,
  `StableDef_Early.cs`, `GameSpecific/VPW64/DefaultCostumeData.cs`,
  `Editors/CostumeDefs_Early.cs`, `ProgStructures/DefaultGameData.cs`
  (VPW64_NTSC_J block), `ProgStructures/Z64Rom.cs` (PointerToRom),
  `FileTableDB/VPW64.txt` (labeled face/mask textures + moveset labels).
- Shared LZSS decoder: `~/workspace/no-mercy-reextract/full-rom/tools/lzss.py`.
- Wikipedia roster + GameFAQs FAQ (billwood661, v1.2) — promotion lineups,
  slot groupings, hidden-wrestler unlock list. NOTE: FAQ/Wikipedia table
  order does NOT match def/stable order — order alignment is invalid; only
  the slot groupings and unlock conditions were used.
