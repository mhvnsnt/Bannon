# Revenge mapping (WCW/nWo Revenge, Unlocked) — hidden-25

ROM: `roms/WCW-nWo Revenge (Unlocked).z64`, 16,777,216 B,
SHA-1 `dca0333c5071dce88d695cb8e85cbe0cddc9bb2f`.
666 models extracted (`revenge/models/`, 0 unparseable) via
`tools/extract_game_models.py`.

## Constants (VPWStudio DefaultGameData.cs, Revenge_NTSC_U)

| Table | ROM addr | Size |
|---|---|---|
| FileTable | 0xCE2752 | 30,632 B = 7,657 files |
| FirstFile | 0xDAC50 | |
| WrestlerDefs (pointer table) | 0x3ADEC | 90 ptrs → 24-byte WrestlerDefinition |
| BodyTypeDefs (pointer table) | 0x323F0 | 208 B = 52 ptrs → BodyModelDef_Early (17 u16 + 0000 terminator) |
| CostumeDefs (pointer table) | 0x36AA4 | 592 B = 148 ptrs → 3-ptr lists → CostumeDef (72 B) |
| WrestlerDefaultCostumeDefs | 0x36D04 | 0x4A0 = 74 sets × 16 B (4 attires × head/costume/c1/c2) |
| WrestlerDefaultCostumePointers | 0x371A8 | 360 B = 90 ptrs |
| HeadDefs | 0x33744 | first u32 → group list of per-wrestler mask-list ptrs |
| WrestlerHeightTable | 0x324C0 | |

Pointer conversion (VPWStudio Z64Rom.PointerToRom):
`rom = (ptr & 0x0FFFFFFF) + 0xC00`.

## Wrestlers (CORRECTED 2026-11-20 — see "Costume-number resolution" below)

| Wrestler | Def | id4 | Height | Costume | BodyType | BT models |
|---|---|---|---|---|---|---|
| Giant | 1 | 0002 | 7'4" (224 cm) | 4 (black singlet) | 49 | 0x051E–0x052E |
| Raven | 14 | 0501 | 6'1" (185 cm) | 39 (dark red top + jeans) | 27 | 0x04C2–0x04D1 + 0x04E6–0x04E8 (non-contiguous) |

Giant's alternate attires (same mask): costume 5 (BT50, shirtless + white
trunks — from the `giantmatch.png` screenshot) and costume 20 (BT42, black
nWo shirt + jeans). Raven's alternates: costumes 40 (no jacket), 41.

Heads (MaskDef_Early: neck/head/extra model + pal/tex + skin):

| Wrestler | Neck model/tex | Face (head) model/tex | Hair (extra) model/tex |
|---|---|---|---|
| Giant | 0x0A81 / 0x0A82:0x0A80 | 0x0A84 / 0x0A85:0x0A83 | 0x0A7E / 0x0A7F:0x0A7D |
| Raven | 0x0AE4 / 0x0AE5:0x0AE3 | 0x0AE7 / 0x0AE8:0x0AE6 | 0x0AE1 / 0x0AE2:0x0AE0 |

Face textures verified visually: Raven = long hair + goatee, Giant = bearded.
In Revenge the MaskDef "Head" model is the FACE mesh and "Extra" is the HAIR
shell (bounds confirm: face z 4..16 front-only, hair z −10..13 wrapping back).

## BodyModelDef_Early slot order (17 models, ReadData == declaration order)

pelvis, stomach, chest, L shin, L thigh, L foot, L palm, L fingers,
L forearm, L upperarm, R shin, R thigh, R foot, R forearm, R palm,
R fingers, R upperarm. (Terminator 0x0000 follows.)

## Costume-number resolution (2026-11-20) — READ THIS BEFORE TRUSTING COSTUME NUMBERS

The default-costume numbers in `WrestlerDefaultCostumeDefs` are **PER-WRESTLER
indices, NOT global indices** into the CostumeDefs pointer table. Proof: Sting
(set 0) and Giant (set 1) BOTH list costume 1 as attire 0, but they wear
different outfits in-game. VPWStudio's `DefaultCostumeData.cs` notes a
"separate per-wrestler body table" it doesn't handle; the game's lookup
routine (8000CFD4) takes the wrestler ID4 AND the costume number. The
per-wrestler costume-pointer lists were NOT located in this session — so
costume identity for the two renders was established by TEXTURE EVIDENCE +
IN-GAME SCREENSHOTS, not by table index:

- **Sets are ID2-ordered with Wrath skipped.** The 74 sets at 0x36D04 are in
  ID2 order (set 0 = Sting 01, set 1 = Giant 02, ...) EXCEPT Wrath (ID2 2A)
  has no set — his pointer goes to the fallback set 73 — so every wrestler
  after him shifts down one: Raven (ID2 2C) = set 42, not 43. (Verified
  against the VPW docs `defaultcos.txt`: 62 wrestler sets + 11 manager
  sets + fallback = 74; Raven's pointer → 0x36FA4 = set 42.) Raven's set 42
  attire 0 = costume 0x27 (39). His costume-39 textures (dark red top
  0x0680 + blue jeans pelvis 0x0822 + denim legs 0x08EC) match Raven's look.
  The FIRST build used costume 3 (Zbyszko's set 14 — WRONG, bright red
  jacket); the second build used costume 13 (a miscount — also red).
- **Giant's costume was found by screenshot + full-table scan.** The VPW
  docs archive has in-game screenshots: `big_giant_intro.png` /
  `big_giant_intro2.png` show Giant in a BLACK SINGLET (both intros);
  `giantmatch.png` shows him shirtless in WHITE TRUNKS. The first build
  (costume 1, red shirt) and the second (costume 2 — a BLACK BUSINESS SUIT
  with a tie, not a singlet) were both wrong. A luminance scan of ALL 147
  costumes' chest/stomach/pelvis + arm/leg textures found only ONE
  black-torso costume with SKIN arms and legs: **costume 4 (BT49)** — chest
  0x0578 (black singlet, scoop neck showing bare chest), stomach 0x0584
  (black), pelvis 0x0590 (black), skin arms (uarm 0x059C lum 189) and legs
  (0x05BC lum 143). Costume 5 (BT50) is the shirtless + white trunks look.
- **The cosdump.txt parenthetical labels are UNRELIABLE.** They assume
  global costume numbering ("Normal Costume 1 (Sting)" = table index 60,
  whose arms are dark red — not Sting's bare arms). Use them only as hints.
- **Body palettes are single 16-color palettes** (32-byte files) — no
  sub-palette selection for body textures (verified: palette fids 0x0843,
  0x0883, 0x057F, 0x067F, 0x0597, 0x0879 all decode to 32 bytes). Face
  palettes are 512-byte CI8. The `Costume_UseSubpalette` toggle in
  VPWStudio does not apply to Revenge body parts.
- **The CostumeDefs pointer table is a SHUFFLED permutation** of the
  cosdump ROM-order records (e.g. table[0]→rec 142, table[6]→rec 0,
  table[7]→rec 97; rec 146 is skipped). The 3-pointer lists sit inside
  each 88-byte record (72-byte CostumeDef + 3 self-pointers + null).

## CostumeDef (Revenge) quirks — VERIFIED

- **BodyType byte high bit is a flag**: body type = byte & 0x7F. Giant's
  costume 4 has the 0x80 flag set; Raven's costume 39 does NOT (flag 0x0).
  Meaning unknown.
- **Right-side field order differs from the class declaration**: ReadData
  reads boot, leg, foot, FOREARM, palm, fingers, upperarm (not
  boot/leg/foot/palm/fingers/forearm/upperarm). Parser fixed in
  `tools/parse_revenge.py`.
- **BodyTypeDefs are NOT always contiguous**: BT27 (Raven) mixes fids from
  two ranges (pelvis 0x04E6, thighs 0x04E7/0x04E8 + body 0x04C2–0x04D1).
  `build_revenge.py` takes an explicit 17-fid `models` list for Raven;
  Giant's BT49 is contiguous (0x051E–0x052E).
- **Default-costume pointer table (0x371A8) is ID4-ordered, not
  def-ordered.** Its 12 fallback pointers (→ set 73) are for REMOVED /
  unknown wrestlers (Ric Flair 0006, unknown WCW/nWo members, Miller,
  Wrath), NOT for the 12 defs previously listed here. The old "identity
  mapping" note was wrong; the sets are ID2-ordered (see above).

## Attire

Revenge has NO separate ring-attire meshes and no "Ring Attire" labels in its
DB. The trunks/tights ARE the pelvis texture (verified: Raven jeans 0x0822,
Giant black singlet 0x0590). No attire-mesh step is needed; the pelvis renders
fully clothed via its texture.

## BT46/BT51 right-palm anomaly (NOT in the final builds — historical note)

BT46 slot 14 (R palm) = model 0x053D: 56 verts, 60 faces, bounds
x[−7,17] y[−14,29] z[−4,23] — a tall tapered CONE with a rectangular tab,
NOT a hand (a normal palm is ~23 verts, 13 units tall). Its costume texture
0x0A50 is RED with a gold pattern, not skin. Only 2 of 52 body types have
an anomalous slot 14 (BT46 and BT51, whose slot 14 is 0x045D, z[−41,47]).
This mattered for the FIRST (wrong) Giant build, which used BT46 and mirrored
the left palm as a workaround. The final builds use BT49 (Giant) and BT27
(Raven), neither of which is anomalous — no workaround needed.
(Wireframe proof was in /tmp/model_053D.png and /tmp/giant_palms.png — lost
in the 2026-11-20 VM restart; the finding is recorded here.)

## Known render quirks

- **Raven's hands**: costume 39's palm (0x0884) renders white and fingers
  (0x089C) dark red — faithful to the costume data, but odd-looking (white
  gloves + red fingertips). At grid size it's invisible. If Mars flags it,
  the standard skin palm/fingers (0x087A/0x0894, used by most costumes)
  can be substituted — but that would deviate from costume 39's data.
- **Giant's hair**: the hair shell (extra 0x0A7E) + face-texture side hair
  read as long dark hair, matching the intro screenshots (Giant had long
  hair in Revenge).

## Assembly

`tools/build_revenge.py` reuses the VPW2 chain math from `assemble.py`
(endpoint-chained Y, right-side parts shifted X by −15 — verified symmetric
for Revenge bounds: L/R part centers differ by exactly 15). Textures:
`revenge/textures/` (extracted by `tools/extract_game_textures.py`).
Output: `revenge/assembled/{raven,giant}.obj`.
Giant (BT49): head_top=150.0, scale=1.493; Raven (BT27): head_top=165.0,
scale=1.121. The pelvis-thigh overlap is +14 (not VPW2's +4) to close the
crotch — Revenge has no attire meshes, so the pelvis must overlap deep
enough that the thigh tops reach where it is wide enough to cover them.

## VM restart note (2026-11-20 ~01:36 UTC)

The VM rebooted mid-task: /tmp was wiped (all wireframe proofs + the VPW64
child's test renders lost) and the apt Blender binary + its system libs
(libEGL etc.) were gone. The system runs an os-intent replay on boot that
reinstalls recorded apt packages from the local cache — Blender 4.0.2 came
back within minutes, but the Mesa/EGL libs lagged behind, so renders had to
wait for libEGL.so.1 + libGL.so.1 to reappear. A standalone Blender also
survives in `~/workspace/bin/blender-4.0.2-linux-x64/` but needs the same
system libs. Lesson: never stage deliverables in /tmp; render straight to
the showcase dir.
