# Penta '26 — thirteen's 2K26 mod as The Matador's third attire

Lane (i) PERSONAS (full 2K26 pull), 2026-11-22. Persona Card Pack content:
Penta is the pack's premium Penta WrestleMania 41 persona; this is
thirteen's free public **PENTA '26** (Pro Wrestling Mods id 14379), the
2K26-native red-gear look, converted as a third attire for PENTAGON_JR
(The Matador).

## Source

- PWM id 14379, thirteen, 2K26 (zip also carries the 2K25 1351 slot —
  that side is already the repo's `penta_2k25.glb`). This PR converts the
  **2K26 side only**: `613_Alt_Attire/613_Attire.mcd` + BaseModel.
- Downloaded + verified by the DLC/persona hunt lane
  (`bannon-dlc-personas/hunt/downloads2/penta26_2k26.zip`, 124,896,327 B,
  sha256 `3222340c32fc21ad2a3714c8449dcba40631f5a5f0dd5a8faece516f51cf3909`).

## NOT a duplicate of the default

Verified by direct geometry comparison against the repo's
`penta_default.glb` (wave 3b, thirteen's Lucha Underground-era Pentagon Jr.):

| | Default (LU era) | Penta '26 (this PR) |
|---|---|---|
| Meshes | 17 | 18 |
| Verts | 35,852 | 47,317 |
| Tris | 61,642 | 82,998 (+35%) |
| Jacket | no | yes |
| Wristbands | no | yes (L/R) |
| Kneepads | yes | no |

Different model, different era. The LU-era look stays the default — it is
the hunt list's canon default for The Matador. The '26 is the higher-tris
model; promoting it to default is a canon call for Mars/coordinator, not
taken here.

## Conversion

- FIXED converter only (PR #330: ZYX Euler + vector-strip + BLENDINDICES
  skin path + 3-variant BONE detection). 175-joint 2K26 rig.
- Textures: 15 textured materials (body, head, eye, eyelash, mask,
  jacket, tops, tights, belt, shoes, l/r arm accessories, l/r wrists);
  3 flat are the legit small interior ones (tongue, teeth, mouthbag).
  Zero unresolved grey.
- Measured height 1.963 m (bind pose); target_height stays 1.962.

## Gates + renders

- verify_gate.py (A0–A10 incl. A9 upright + A10 no-vector-weight): **PASS**
  (A5 normal/winding 99.76%; worst mesh M_Teeth, interior).
- verify_gate_jboy.py: **PASS**.
- Front render (Blender Cycles, bind pose) + posed renders (real 2K26
  idle frame — Entrance 8407 f=1355, 60/60 bones applied; never the fake
  Euler pose): look-checked PASS — red mask, black jacket with PENTA
  lettering, red/white/black tights, no tears, no spikes, no tilt.

## Wiring

- `model_sources.json`: PENTAGON_JR attires ring2 (`'26`) + model_sources
  entry; bio sentence appended. Structural splice — only that row changed.
- Engine files (both): library 465 → 466 pairs; PENTAGON_JR alts row +1
  entry; defaults untouched; CHAR_TARGET_HEIGHT byte-identical.
