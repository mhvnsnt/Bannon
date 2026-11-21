# VPW2 hidden-25: model assembly mapping (2026-11-19)

How the 7 VPW2 wrestlers were identified, assembled, and rendered — and why
the other 18 are NOT in VPW2. All file IDs are 1-based VPW2 file-table IDs.

## The headline finding

**Only 7 of the 25 No Mercy hidden wrestlers are in VPW2.** VPW2's roster
(file 0x006C, 98 default wrestlers + 16 edit slots) contains: Misawa, Kawada,
Taue, Kobashi, Akiyama, Vader, Izumida. The other 18 names appear NOWHERE in
VPW2's names, defs, or movesets. The No Mercy hidden movesets are leftovers
from the AKI lineage generally, NOT specifically VPW2:

| Wrestler | In VPW2? | Where the model actually lives |
|---|---|---|
| Jun Izumida | YES (def 18) | VPW2 |
| Raven | NO | WCW/nWo Revenge (`[Moveset] Raven`) |
| Atsushi Onita | NO | Virtual Pro Wrestling 64 |
| Jinsei Shinzaki | NO | Virtual Pro Wrestling 64 |
| Hiroyoshi Tenzan | NO | Virtual Pro Wrestling 64 |
| Genichiro Tenryu | NO | Virtual Pro Wrestling 64 |
| Big Show | NO | Revenge (`[Moveset] Giant`) / WrestleMania 2000 (Big Show) |
| Jun Akiyama | YES (def 5) | VPW2 |
| Akira Taue | YES (def 3) | VPW2 |
| Bruiser Brody | NO | Virtual Pro Wrestling 64 |
| Vader | YES (def 14) | VPW2 |
| Kenta Kobashi | YES (def 4) | VPW2 |
| Mitsuharu Misawa | YES (def 0) | VPW2 |
| Satoshi Kojima | NO | NO AKI game found (VPW2/VPW64/Revenge/WorldTour/WM2K checked) |
| Kendo Ka Shin | NO | NO AKI game found |
| Kazuo Yamazaki | NO | Virtual Pro Wrestling 64 |
| Masahiro Chono | NO | Virtual Pro Wrestling 64 |
| Shinya Hashimoto | NO | Virtual Pro Wrestling 64 |
| Akira Maeda | NO | Virtual Pro Wrestling 64 |
| Toshiaki Kawada | YES (def 2) | VPW2 |
| Hayabusa | NO | Virtual Pro Wrestling 64 |
| Mil Mascaras | NO | Virtual Pro Wrestling 64 |
| Great Sasuke | NO | Virtual Pro Wrestling 64 |
| Shinjiro Ohtani | NO | NO AKI game found |
| CIMA | NO | NO AKI game found |

VPW64 has 18 of the 25 (all except Izumida, Raven, Big Show, Kojima, Ka Shin,
Ohtani, CIMA). Revenge has Raven + Giant. Kojima / Ka Shin / Ohtani / CIMA have
no corroborated AKI home — the community's "?" labels for those four movesets
may be misidentifications (they rose after VPW64; no AKI NJPW game followed it).
Moveset-content matching across games is impossible: VPW2 movesets are
125/126/176/180 bytes, No Mercy's are all 184 (different bit-packing tables).

## ROM / file table

- ROM: `Virtual Pro Wrestling 2 - Oudou Keishou (Japan).z64`, 33,554,432 B,
  SHA-1 `82dd25a044689eab57ab362fe10c0da6388c217a` (local copy at
  `~/workspace/grok-declined-items/lane-jp-sourcing/vpw2-rom/`, verified
  identical to the arcade lane's copy).
- FileTable @ 0x1310F40 (13,091 u32be, 1-based IDs, low bit = LZSS flag),
  FirstFile @ 0x152DF0, 13,090 files. Same shape as No Mercy, different
  addresses. Code: `tools/vpw2ft.py`.

## Roster

- Wrestler defs @ ROM 0x3FBE4, 20 B records, 98 valid (index 0-97).
  `tools/parse_roster.py` -> `roster.json` (defs, 396 costumes, 290 names).
- Default costumes: file 0x006B, 49 B records; appearance = def_index * 4
  (attire 1). Costume fields used: BodyType, SkinColor, RingAttire,
  UpperAttire, Boots, Gloves, HeadShape, FaceNumber, HairType, HairColor,
  FrontHair, FacialHair, Facepaint, Mask.
- Names: file 0x006C AkiText, Shift-JIS; profile index -> full name.
  Identification was by Japanese name match (see table above).

## Body types (CostumeDefs_VPW2.Designer.cs dropdown, 0-based)

0 Skinny 1, 1 Skinny 2, 2 Medium 1, 3 Medium 2, 4 Thick 1, 5 Thick 2,
6 Fat 1, 7 Fat 2, 8 Giant Baba. Roster distribution: BT3 = 52/98 (default),
BT5 = 17, BT2 = 9, BT6 = 7, BT1 = 6, BT0 = 3, BT7 = 3, BT8 = 1 (Baba).
BT4 appears on NO default wrestler.

## Base-body model groups (19 files each, 0x092C-0x099D)

Slot order per group (center 5 + left 7 + right 7):
- center: chest+0, stomach+1, pelvis+2, stomach-variant+3, chest-variant+4
- left: shin+5, thigh+6, foot+7, hand+8, fingers+9, forearm+10, upperarm+11
- right: shin+12, thigh+13, foot+14, forearm+15, hand+16, fingers+17, upperarm+18
  (NOTE: right side swaps forearm vs hand/fingers order vs left — confirmed
  visually and by the vinf 0x77 forearm marker moving slots.)

Group -> BodyType mapping (by bulk ranking; the game's own table was not
recovered — see caveats):
- G1 0x092C (chest 42, thigh 17 — slimmest) = BT 0,2 (Skinny 1, Medium 1)
- G4 0x0965 (chest 46x26, pelvis 40) = BT 4,5 (Thick 1, Thick 2)
- G5 0x0978 (chest 46x25, pelvis 38) = BT 1,3 (Skinny 2, Medium 2)
- G2 0x093F (chest 48, thigh 23) = BT 6 (Fat 1)
- G3 0x0952 (pelvis 48, thigh 25 — fattest) = BT 7 (Fat 2)
- G6 0x098B (thigh 55 — longest legs, pelvis 34) = BT 8 (Giant Baba)
G4/G5 differ by only 2 units (pelvis 40 vs 38) — the assignment between
Thick and Medium 2 is a best guess; visually near-identical.

## Head / face / neck triples (0x15D5-0x173C, 120 triples)

Index = group_base + HeadShape*12 + hair_slot, triple base fid =
0x15D5 + index*3; file order within triple: Face, Neck, Head.
- group_base = 0 if BodyType in (7,8), else 60 ("Body Types 7,8" vs "most").
- HeadShape: 0 Tall, 1 Round, 2 Standard, 3 Triangular, 4 Slender (file order).
- hair_slot: 0 = "most Hair Types" (Hair 0,2,3,8,10,11...), 1 = Hair 1,
  2 = Hair 4, 3 = Hair 5/6/14, 4 = Hair 7, 5 = Hair 9, 6 = Hair 12,
  10 = Hair 13, 11 = Hair 15. All 7 wrestlers use slot 0.

## Assembly (tools/assemble.py)

Parts are joint-local; the rest-pose skeleton was NOT recovered from the ROM
(the AKI pivot/Movement semantics are still unknown per AKI-BAKE-ROCK —
do not guess). Assembly is endpoint-chained from part bounds with tuned
overlaps (ankle 4, knee 6, hip 12, waist 10, chest 10, neck/head 4), then
uniformly scaled to the def height in cm. Right-side parts are stored
mirrored about X=7.5 — shift X by -15 to land on the mirror of the left
side about X=0 (verified on all 7 part types). Arms hang from the shoulders
(elbow X = chest half-width - 7 so the upper-arm mesh overlaps the torso).
Neck mesh is shifted back in Z to center it (stored Z 5..23).

## Textures

- AkiModel "RGB" bytes are NORMALS (magnitude ~127), not vertex colors.
  All color comes from textures.
- Face texture = 0x17F0 + FaceNumber (Ci8, 32x64), palette 0x1745 + SkinColor.
  CONFIRMED: Misawa Face 1 -> 0x17F1 "[Face Texture] 002 (Mitsuharu Misawa)".
- Front hair = 0x185E + (FrontHair - 1) (Ci4, 32x64), palette by skin+haircolor
  (Skin 0: 0x17E5+HairColor; Skin 1: 0x17DD+HairColor). Composited over the face.
- Facial hair = 0x18CC + (FacialHair - 1) (Ci8, 32x32), palette 0x17EE
  (Skin 0/1). Composited onto the LOWER half of the face. (0 = none.)
- Head (hair shell) = side-hair texture 0x176A + HairType (Ci4, 64x32),
  palette by skin+haircolor (Skin 0: 0x17AB+HairColor; Skin 1: 0x17A3+HairColor).
- Neck = 0x1769 (Ci8, 64x32), palette 0x1741 + SkinColor.
- Body textures per BodyType (DB labels are 1-based!):
  BT5 chest "Chest 2" 0x0E88, stomach 0x0E86 (BT 1,3,5), uarm/farm/uleg
  0x0E8E/0x0E90/0x0E96 (BT 0-5); BT3 chest 0x0E84, stomach 0x0E86, same limbs;
  BT7 chest 0x0E70, stomach 0x0E72, uarm 0x0E74, farm 0x0E76, uleg 0x0E7C;
  BT6 chest 0x0E62, stomach 0x0E64, uarm 0x0E66, farm 0x0E68, uleg 0x0E6E;
  lower leg 0x0E98 (BT 0-7, bare-foot only); hand/fingers 0x0E92/0x0E94
  (BT 0-5), 0x0E6A/0x0E6C (BT 6), 0x0E78/0x0E7A (BT 7).
- Boots: Boots value = index into the boot list (D1 None = 0, A1 = 1, ...).
  Shin uses the boot Lower Leg texture, foot uses the boot Foot texture.
  Palette = texture fid - 1. (Off-by-one NOT fully ruled out; D1=0 assumed.)
- Pelvis (trunks): RingAttire TRUNKS ARE SEPARATE MODELS (e.g. "[Ring Attire]
  Trunks F1/F2 Pelvis (Body Type 9)"). FIXED 2026-11-19: only 12 exist, all
  "Trunks F1/F2" style, in 4 body-type groups of 3 (pelvis + L/R upper leg):
  0xC4E-0xC50 (DB BT9), 0xC88-0xC8A (DB BT7), 0xCB6-0xCB8 (DB BT8),
  0xCE3-0xCE5 (DB BT5/6). DB labels are 1-based (DB BT5/6 = 0-based BT4/5).
  No tights models, no other styles. `assemble()` now adds att_pelvis +
  att_l/r_thigh (see ATTIRE map in build_wrestler.py; BT3 uses the BT5/6
  group as the closest available). Placement (verified by render): the
  attire pelvis shares the pelvis transform; each attire upper-leg piece is
  a tube + upper flap whose full-width band top is aligned to the pelvis
  bottom (+2 overlap) so it closes the crotch — a raw thigh-frame placement
  leaves the tops 11 short of the hip and the crotch gap open. Attire parts
  use the flat trunks material (black; Kobashi orange). The pelvis-frame
  option (VPW2_ATTIRE_FRAME=pelvis) is geometrically wrong (tops poke 29
  above the hip) — do not use.
- Gloves (Vader Gloves=4) NOT mapped — hands rendered bare.

## The 7 (costume summary)

| Wrestler | def | BT | Skin | Face | Hair | HairC | FH | Fhair | HS | RingAtt | Boots | H | Group | Head |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Misawa | 0 | 5 | 0 | 1 | 3 | 0 | 1 | 1 | 2 | 36 | 9 | 185 | G4 | 0x16D1 |
| Kawada | 2 | 5 | 1 | 7 | 2 | 0 | 7 | 3 | 0 | 39 | 24 | 183 | G4 | 0x1689 |
| Taue | 3 | 5 | 0 | 8 | 2 | 0 | 8 | 2 | 0 | 0 | 10 | 192 | G4 | 0x1689 |
| Kobashi | 4 | 5 | 1 | 4 | 3 | 0 | 4 | 3 | 0 | 0 | 13 | 186 | G4 | 0x1689 |
| Akiyama | 5 | 3 | 1 | 5 | 2 | 0 | 5 | 0 | 1 | 0 | 15 | 188 | G5 | 0x16AD |
| Vader | 14 | 7 | 0 | 14 | 10 | 2 | 0 | 0 | 3 | 43 | 11 | 190 | G3 | 0x1641 |
| Izumida | 18 | 6 | 1 | 12 | 2 | 1 | 12 | 0 | 2 | 20 | 1 | 185 | G2 | 0x16D1 |

## Outputs

- `assembled/<name>.obj` + `.mtl` (textured, height-scaled)
- `textures/faces/`, `textures/body/`, `textures/hair/`, `textures/boots/`,
  `textures/composite/` (face composites)
- Renders: `~/workspace/showcase/hidden-25-models/` (7 PNGs + grids)
