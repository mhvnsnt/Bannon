# WAVE-3c CONVERSION — AJ Styles / Ric Flair / The Miz / Karl Anderson

Conversion batch 2026-11-21 (Hunt C): 4 mods, 6 attires, 6/6 gated PASS
(both gates: A0–A4 + A5/A6), 6/6 look-checked. Pipeline: the fixed mcd2glb
converter (raw UVs, no flip) + texture_glbs.py + verify_gate.py +
render_fixed.py (Blender Cycles CPU, 32 samples, 768×1024, 3/4 front).

## What converted

| Model | Source | Meshes | Verts | Tris | Joints | Gate |
|---|---|---|---|---|---|---|
| aj_styles/default | NotJulian 2K25 Sep 2025 | 19 | 63,567 | 98,224 | 525 | PASS |
| ric_flair/clash_of_the_champions_xxxi | pudabrown 2K26 '97 | 16 | 51,655 | 71,103 | 219 | PASS |
| ric_flair/great_american_bash_97 | pudabrown 2K26 '97 | 15 | 43,437 | 68,148 | 219 | PASS |
| ric_flair/bash_at_the_beach_97 | pudabrown 2K26 '97 | 15 | 43,448 | 68,148 | 219 | PASS |
| the_miz/default | NicolasSync 2K25 '09 | 20 | 54,878 | 84,086 | 226 | PASS |
| karl_anderson/default | Mark/Rampage 2K23 G1 22 | 17 | 29,824 | 52,856 | 199 | PASS |

Look-checks (all 6 renders vs the mod's own textures — no reference
screenshots ship in any of the four archives): clean thighs, clean chest,
clean faces, correct beard/goatee colors, all parts attached. Text proofs
of correct UVs: "P1" + "1" read correctly on AJ's tights, "Bullet Club"
reads on Anderson's shirt, the Machine Gun logo reads on his kneepads,
"Miz" reads on the Miz shorts + hat.

Gate detail (A2 UV orientation — thigh/chest/shin/face): AJ 74/99/100/93,
Anderson 74/100/92/91, Flair BATB 100/99/100/98, Flair Clash 100/99/100/98,
Flair GAB 100/99/100/98, Miz 73/100/100/99. A5 normals/winding agreement:
AJ 99.78%, Anderson 99.99%, Flair BATB 100.00%, Flair Clash 100.00%, Flair
GAB 99.86%, Miz 99.74% (the few flipped triangles are teeth — tiny
interior faces, same as the wave-2 models). A6 skipped (no separate torso
mesh — expected for .mcd/.mdl).

## Fix 1: .mdl skeletons were silently dropped (BLOCKED Karl Anderson)

The 2K23 Karl Anderson mod ships .mdl files (not .mcd). The converter's
docstring claims 2K15–2K24 .mdl support, and the geometry converted fine —
but the GLB came out UNRIGGED (0 joints, 0 skins). Root cause, two parts,
both in tools/mcd2glb/mcd.py:

1. **BONE section layout differs.** .mcd reads the bone count at b+16 with
   33B records [u32 flags][u16 idx][u16 parent][6f][u8] from b+20. .mdl
   puts the count at b+12 (b+16 is 0 — so the old parser read count 0 and
   returned no bones at all) with 32B records [u16 idx][i16 parent][6f]
   [u32 flags] from b+20 (flags at the END, no trailing u8). Proven on
   both Anderson files: 199 bones, 12 + 199*32 == section size exactly,
   idx 0..198 in sequence, flags 0xFFFFFFFF.
2. **Skin palette is a sentinel.** .mcd stores the bone count in the skin
   palette field (e.g. 209); .mdl stores 0xFFFF (full skeleton). The old
   `_parse_skin` rejected pal > 512, so every .mdl model got skin=None.
   The index/weight/aux blocks follow the .mcd layout exactly (proven:
   trailing_len − used == 8B footer on the body mesh).

**Fix:** `_parse_bones` branches on `is_mdl` (count at b+12, 32B records);
`_parse_skin` accepts pal == 0xFFFF and records the bone count as the
palette. Regression proof: all 5 .mcd GLBs re-converted byte-identical
(md5-verified) — the .mcd path is untouched. Anderson now converts with a
199-joint skeleton + skin weights and passes every gate check. This is a
permanent pipeline fix: every future 2K15–2K24 .mdl mod (wave 3a has two
2K23 mods) now converts rigged instead of as a statue.

## Fix 2: AJ Styles' jacket is three meshes, one material

The AJ attire splits the jacket into M_Jacket / M_Jacket_noHood / M_HoodUp,
but the .mtls has ONE "jacket" material (jacket_color.DDS covers all
three). The texturer only matched M_Jacket by name, so the vest + hood
rendered DEFAULT_FLAT grey and A3 failed. **Fix:** `jacket_nohood` and
`hoodup` added to TEXTURE_ALIASES in texture_glbs.py (both → `jacket`).
Re-rendered: black hooded vest, no grey, no z-fighting (the two jacket
shells are slightly offset — they read as one vest).

## Fix 3: Karl Anderson's eyes are split meshes (.mdl naming)

The 2K23 .mdl names the eye parts `eye_r` + `eye_overlay` (not M_EYE), so
neither matched `eye_color.DDS` and both rendered DEFAULT_FLAT grey — the
opaque grey overlay shell hid the eyeball entirely. **Fix:** `eye_r` and
`eye_overlay` added to TEXTURE_ALIASES (both → `eye`). Verified with a
head close-up render: white sclera + brown iris on both eyes. (The overlay
shell's UVs cover the iris region — it samples the same eyeball texture,
so the eye reads correctly.)

## Fix 4: Flair's Clash robe tie has no source texture

The Clash of the Champions XXXI attire has an S_Belt mesh (69 verts — the
vertical tie strip down the robe front) with NO texture in the source (no
belt material in the .mtls, no belt_color.DDS). **Fix:** `s_belt` added to
FLAT_COLOR in texture_glbs.py as an intentional near-black (0.08, 0.08,
0.08) — the robe is black (jacket_color's dominant color) and the tie
reads black in the render. Same class as teeth/tongue/mouthbag/eyeshadow.

## Fix 5: the gate's A2 only knew .mcd mesh names

A2 looked for meshes named M_Body / M_Head. The .mdl base meshes are named
`body` / `head` (no M_ prefix), so Anderson failed A2 with "no M_Body
mesh" even though the body UVs are correct. **Fix:** verify_gate.py's A2
now accepts `body` / `head` alongside `m_body` / `m_head`. The check
itself is unchanged (same regions, same thresholds) — Anderson passes at
74/100/92/91. Applied to both gate copies (PR #215's A0 gate + PR #216's
A5/A6 gate).

## Fix 6: the generator crashed on unmerged NEW_CANON characters

gen_model_wiring.py's NEW_CANON lists wave 2's SCOTT_HALL / BOOGEYMAN /
RICOCHET, but this branch is cut from muse/web-upgrade (wave 2 not merged
— those keys aren't in model_sources.json), so the generator died with
KeyError. **Fix:** NEW_CANON gains the 4 wave-3c keys, and the defaults
loop SKIPS keys missing from model_sources.json (logged, not crashed) —
the row lands when that character's PR merges and the generator re-runs.
This is a robustness fix for every future wave: the generator must work
on any branch, not just ones where every NEW_CANON character has landed.

## Wiring note: CHAR_MODEL_DEFAULTS is the only default path

Same as wave 2: the engine's in-ring default resolves ONLY through
CHAR_MODEL_DEFAULTS. This PR adds AJ_STYLES, RIC_FLAIR, THE_MIZ,
KARL_ANDERSON to NEW_CANON, runs merge + gen_model_wiring, and VERIFIES
the rows exist in both HTML files before committing (all 4 rows present
in BANNON_v150.html and BANNON_v150.src.html).

## Source note: Karl Anderson is bald in the mod

The Anderson .mdl files contain NO hair mesh (base: 8 models, attire: 9 —
no hair in either). The real G1-2012 Anderson had short dark hair, but
the mod as shipped is bald with a goatee. The conversion is
source-faithful; the Bullet Club 2014–2016 Anderson (the hunt list's true
default) is the model that should carry hair. Flagged in the roster bio.
