# WAVE-2 CONVERSION — Scott Hall / Boogeyman / Ricochet

Conversion batch 2026-11-21: 3 mods, 9 attires, 9/9 gated PASS, 9/9
look-checked. Pipeline: the fixed mcd2glb converter (raw UVs, no flip) +
texture_glbs.py + verify_gate.py + render_fixed.py (Blender Cycles CPU,
32 samples, 768×1024, 3/4 front).

## What converted

| Model | Source | Meshes | Verts | Tris | Gate |
|---|---|---|---|---|---|
| scott_hall/default | Jeb 2K26 '98 Pack | 16 | 38,075 | 62,874 | PASS |
| scott_hall/nwo | Jeb 2K26 '98 Pack | 16 | 36,219 | 59,589 | PASS |
| scott_hall/kilt | Jeb 2K26 '98 Pack | 12 | 41,621 | 67,992 | PASS |
| scott_hall/lone_wolf | Jeb 2K26 '98 Pack | 16 | 38,075 | 62,874 | PASS |
| scott_hall/white_nwo | Jeb 2K26 '98 Pack | 13 | 41,687 | 67,583 | PASS |
| scott_hall/wolfpac_black | Jeb 2K26 '98 Pack | 16 | 38,075 | 62,874 | PASS |
| scott_hall/wolfpac_red | Jeb 2K26 '98 Pack | 16 | 38,075 | 62,874 | PASS |
| boogeyman/default | Breezus 2K26 '05 | 17 | 39,224 | 63,545 | PASS |
| ricochet/pwg | j_m_s 2K25 PWG | 16 | 38,010 | 61,471 | PASS |

Look-checks (all 9 renders vs the mod's own textures — no reference
screenshots ship in any of the three archives): clean thighs, clean chest,
clean face, correct beard color, all parts attached. Text proofs of correct
UVs: "Hall" reads correctly on the trunks (lone_wolf, wolfpac_black/red),
"nWo" reads correctly on the shirts (kilt, white_nwo), "The Outsiders" +
Hall/Nash photo reads correctly (nwo).

## Fix 1: BC7 textures (BLOCKED all 7 Scott Hall attires)

114 of the Hall pack's 163 textures are BC7 (DXGI 72/98) — including
body_color + head_color in every set. Pillow's DDS plugin only handles
DXT1/3/5 and fails with "Unimplemented DXGI format 72". No BC7 tool was on
the VM (no texconv, nvcompress, compressonator, ImageMagick).

**Fix:** `tools/mcd2glb/dds_load.py` — tries Pillow first, falls back to
FFmpeg's native DDS decoder (which handles BC7), disk-cached by content
hash. Verified: head_color.dds decodes to a correct 2048×2048 face texture
(natural skin, dark slicked hair, grey-streaked beard, no channel swap).
`texture_glbs.py` and `verify_gate.py` (A3 pixel-match) both use it.
This is a permanent pipeline fix: every future 2K26 mod with BC7 textures
converts without a new workaround.

## Fix 2: the fold-in landed mid-batch (Boogeyman M_U_Acce)

The first conversion ran with the pre-fold-in converter. The crowd lane's
`_parse_lods` fold-in landed in the canonical mcd.py/mcd2glb.py at 06:09 UTC
2026-11-21 — DURING this batch. The old parser dropped M_U_Acce's indices
(the Boogeyman's clock pendant: 80 verts, 384 indices in the file, emitted
unindexed — triangle soup by construction, 80 not divisible by 3). The gate's
A0 check caught it.

**Fix:** re-converted all 9 with the current canonical converter. Only the
Boogeyman GLB changed (+128 tris — exactly M_U_Acce's triangles); the other
8 are byte-identical. Boogeyman re-textured + re-rendered; the pendant now
renders as a clean hanging shape. This PR ships the CURRENT canonical
converter (mcd.py md5 0e814fb9…, mcd2glb.py md5 c84989b1…) — NEWER than
PR #198's copies (8433a88b… / 4a99f6fe…). On merge, the newest wins.

## Fix 3: eyeshadow with no source texture (Ricochet)

The Ricochet pack ships eyelash_color.dds but no eyeshadow_color.dds, so
M_transB_eyeshadow resolved to DEFAULT_FLAT grey (0.5,0.5,0.5) and the
gate's A3 rightly failed it. **Fix:** `eyeshadow` added to FLAT_COLOR in
texture_glbs.py as an intentional dark flat (0.10, 0.08, 0.08) — dark
makeup, not unresolved. (Same class as teeth/tongue/mouthbag/eyelash.)

## Fix 4: painted-face gate rule (Boogeyman A2)

The gate's A2 face check samples skin tones — but the Boogeyman's face is
dark red paint + black spots (head UVs land on 40% skin: dark red fails
g>=b-5, black spots fail r>40). **Fix:** verify_gate.py now measures the
skin fraction at ALL head UVs first; below 50% the face is painted and the
face check is N/A (logged explicitly). UV orientation is still proven by
thigh/chest/shin, which must pass. This is NOT a weakening: the
discriminating checks are unchanged, and a flipped UV still fails them.

## Wiring note: CHAR_MODEL_DEFAULTS is the only default path

The engine's in-ring default resolves ONLY through CHAR_MODEL_DEFAULTS
(`charModelFor`: CHAR_MODEL → CHAR_MODEL_DEFAULTS → procedural). The
BANNON_MODEL_SOURCES brick feeds the attire picker, not the default.
gen_model_wiring.py only adds defaults rows for candidate/numbered +
NEW_CANON characters — so this PR adds SCOTT_HALL, BOOGEYMAN, RICOCHET to
NEW_CANON in tools/models/gen_model_wiring.py, then runs merge +
gen_model_wiring and VERIFIES the rows exist in both HTML files before
committing.

**FLAG for the JOEMASHUPS follow-up:** PR #198's branch has NO
CHAR_MODEL_DEFAULTS rows for ANY of its 19 characters (verified live:
0 2k26 rows in CHAR_MODEL_DEFAULTS, MODEL_LIBRARY, and CHAR_ALT_MODELS —
only the brick carries them). Its merge-test showed rows, but the real
branch doesn't match the merge-test (108 chars vs 53). Those 19 need the
same NEW_CANON treatment + a re-run of gen_model_wiring, or their imported
models stay picker-only and procedural stays the default.
