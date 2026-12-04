Lane (i) PERSONAS (full 2K26 pull). Two things in one PR:

## 1. Penta '26 — new third attire for The Matador (PENTAGON_JR)

thirteen's free public **PENTA '26** (PWM id 14379), 2K26-native red gear +
black jacket. Persona Card Pack content (Penta WM41 is the pack's premium
persona). Converted with the FIXED converter (PR #330: ZYX + vector-strip +
BLENDINDICES), 175-joint rig, 18 meshes / 47,317 verts / 82,998 tris.

**Verified NOT a duplicate of the default:** geometry-compared against the
repo's `penta_default.glb` (wave 3b, LU-era Pentagon Jr. — 17 meshes /
35,852 verts / 61,642 tris, kneepads, no jacket, no wristbands). The '26
has a jacket + wristbands, no kneepads, +35% tris. Different model,
different era.

- Textures: 15 textured, 3 legit flat (tongue/teeth/mouthbag), 0 grey.
- Gates: verify_gate.py (A0–A10) PASS + verify_gate_jboy.py PASS.
- Renders: front + real-2K26-idle posed (Entrance 8407 f=1355, 60/60
  bones), look-checked PASS.
- Wiring: structural splice only — model_sources.json PENTAGON_JR row
  (ring2 `'26` + model_sources entry); engine library 465 → 466;
  PENTAGON_JR alts row +1 entry; defaults untouched;
  CHAR_TARGET_HEIGHT byte-identical.
- The LU-era look **stays the default** (hunt list's canon default).
  The '26 is the higher-tris model — promoting it to default is a canon
  call for Mars/coordinator, flagged here, not taken.

## 2. Persona survey — 40 groups / 102 charIds (v1.06)

`docs/2K26-PERSONA-SURVEY.md`: lane (f)'s assembly table (#325) joined
against all 7 catalogued CAK catalogs. Headline: **99/102 Tier 4-gated**,
3 resolve (312 CM Punk, 1455 Booker T, 1481 CM Punk MyFACTION dup of 312
default — all already landed). **Zero new persona models convertible
from official v1.06 files.**

The Hardys: Matt + Jeff have **no charId anywhere in v1.06** (verified
across the 936-charId audit, 567-char assembly, 1,846-row costumes
table). They are Season 4 DLC (Jul 22, 2026) — post-v1.06. The DODI
v1.06 download does NOT unblock them; they need post-v1.06 depot data.
Current stand-ins (Smokey RAW '02 Jeff, Breezus TNA '26 Matt) untouched.
