# Retro AJ Styles — Chep '02-'23 pack conversion

Lane: DLC/persona. Date: 2026-11-22. Mars's order 2026-11-21 ~19:38: get ALL
the DLC + season pass moves + all the persona models — especially retro AJ
Styles + retro Jeff Hardy (~2000).

## Source

Chep's **AJ STYLES '02-'23** (WWE 2K23, Pro Wrestling Mods id 11012, free
public file) — 60 attires, 2002–2023. Downloaded from Google Drive
(`1tiElqBlaYKr7BGVT8v6bWPTIGNotx6h0`), 694,665,216 B, sha256
`cc32d459c989b25a328e8ada5f760828c8a6769af650f07d2ee758cf4ed11bf2`.

**The download is truncated** (curl cut at the 180s exec timeout): the RAR
lists 1,039 entries but ends at `2007-2016/04 Lockdown '08`. The full
2002-2006 era (20 attires) extracted intact; the 2007-2023 attires are NOT
in hand (resume with `curl -C -` if ever wanted). The four attires in this
PR all come from the intact 2002-2006 / 2005 set.

## What this PR lands

| Attire | GLB | Meshes | Verts | Tris | Role |
|---|---|---|---|---|---|
| NWA-TNA June '02 | aj_styles_june_02.glb | 18 | 41,203 | 67,260 | **NEW DEFAULT** for The Phenom (AJ_STYLES) |
| NWA-TNA Nov '02 | aj_styles_nov_02.glb | 23 | 45,463 | 74,458 | Alt (entrance1) |
| Unbreakable '05 | aj_styles_unbreakable_05.glb | 21 | 43,873 | 68,667 | Alt (ring2) |
| Bound For Glory '05 | aj_styles_bfg_05.glb | 21 | 43,873 | 68,667 | Alt (entrance2) |

The NotJulian Sept 2025 look (the placeholder default) is kept as the
**legacy** later attire — never deleted.

## Converter

The FIXED converter only (PR #264, now merged): ZYX Euler + pal guard +
top-4 weight fix with parent redistribution + BONE-variant detection (33B
records + 0xFFFF .mdl sentinel). Source: `bannon-2k-skinning/converter/`
(mcd.py + mcd2glb.py). All four GLBs: 199 joints.

## Texture mapping (the ObjectN problem)

The Chep .mdl files name six meshes `Object3`–`Object9` (no semantic name).
They were mapped by bounding-box region + the modder's own in-game
reference JPGs per attire (in `texture_glbs.py` OVERRIDES):

- Object4/5 → l/r_elbowpad (upper arm, mirrored pair)
- Object8/9 → l/r_wrist (wristbands)
- Object6 → u_a_acce (necklace — black cord + silver pendant)
- Object3 → shoes_color (boots + shin guards share the shoes atlas — the
  Nov '02 shoes texture visibly contains the silver guards)
- hooddown/hoodup → jacket_color (hood is part of the jacket)
- tops → body_color (torso shell — renders as bare skin in-ring)

Result: 16–18 textured materials per GLB; the only flat materials are the
five legit small ones (tongue, eyeshadow, mouthbag, teeth, hair — same as
wave 3e).

## Deliberate mesh removal

**June '02 only — elbow pads + necklace (Object4/5/6).** The June '02 .mdl
ships elbow-pad + necklace meshes that the game HIDES for that attire: the
modder's in-game screenshot shows bare arms and no necklace (July '02
likewise; Nov '02 and the '05 attires show the pads + necklace). The three
meshes were removed from the June '02 GLB (`tools/remove_meshes.py`, run
before texturing) so the model matches the in-game look.

**Nov '02 only — M_Tops + M_H_Other.** The first Nov '02 render showed two
defects: (1) M_Tops (torso shell, no tops texture shipped) z-fought the
body, mottling the chest — the reference shows a bare chest in-ring and
under the open vest, so the game hides it; (2) the M_H_Other headband is
entrance-only (the in-ring reference has no headband) and rendered over the
eyes. Both meshes were removed; the re-render is clean. The gate's A4 check
honors the `removed_meshes` list recorded in the conversion index for both
attires — neither removal is a silent drop.

## Gates + renders

- verify_gate.py (A0/A1/A7/A2/A3/A4): **4 PASS, 0 FAIL**
- verify_gate_jboy.py (A1/A7/A5/A6/A2/A3/A4): **4 PASS, 0 FAIL**
  (A5 normal/winding agreement 99.69–99.71%; worst mesh M_Teeth, interior)
- Front renders (Blender Cycles): look-checked PASS against the modder's
  reference JPGs — June '02 bare arms + white wristbands + black/white
  trunks; BFG '05 blue vest + black pads + necklace + STYLES shin guards.
- Posed renders: look-checked PASS (no tears, no spikes).

## Wiring

`model_sources.json`: AJ_STYLES default → june_02; attires ring1/entrance1/
ring2/entrance2; legacy_default = September 2025; 5 model_sources rows;
target_height_m 1.988 → 1.960 (measured from the June '02 GLB bind pose).
Engine files regenerated with the repo's `tools/models/gen_model_wiring.py`
(one local run adaptation: the bonemap guard also accepts the live row's
`'J_Chest'` — the repo generator's exact-match would assert on the current
engine file; that drift is flagged separately, not fixed here). Diff
verified: 0 dropped library URLs, 4 new AJ URLs, CHAR_TARGET_HEIGHT change
is AJ_STYLES only, defaults row swapped, alts row added (4 entries).

## What this does NOT do

- The S6 "AJ Styles Retro" persona (Season 6, Oct 28 2026) is post-v1.06 and
  NOT in any file in hand — this PR lands the TNA 2002–2005 look, which is
  the hunt list's true default and what Mars asked for ("retro AJ Styles").
- The 2007–2023 Chep attires are not in hand (truncated download) — 16 more
  2002–2006 attires ARE in hand in the workdir and can follow as later
  attires in a follow-up PR.
