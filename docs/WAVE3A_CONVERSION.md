# WAVE-3A CONVERSION — Nash / Rock / Jericho / Steiner / Cactus Jack / Titus / Sting

Conversion batch 2026-11-21: 7 mods (Hunt A remainder), 14 attires, 14/14
gated PASS, 14/14 look-checked. Pipeline: the fixed mcd2glb converter (raw
UVs, no flip, section-aware `_parse_lods`, .mdl support) + texture_glbs.py
+ verify_gate.py + render_fixed.py (Blender Cycles CPU, 32 samples,
768×1024, 3/4 front).

## What converted

| Model | Source | Meshes | Verts | Tris | Gate |
|---|---|---|---|---|---|
| kevin_nash/default | Jebuscrisps 2K25 '03 | 16 | 46,966 | 68,705 | PASS |
| the_rock/a0_2002 | CryiNinja 2K25 '02 | 43 | 381,861 | 553,039 | PASS |
| chris_jericho/wm28 | SES_HEAD 2K25 WM28 | 15 | 59,701 | 103,940 | PASS |
| scott_steiner/default | Jebuscrisps 2K25 '03 | 15 | 57,718 | 75,456 | PASS |
| cactus_jack/default | pudabrown 2K25 | 16 | 57,162 | 72,456 | PASS |
| cactus_jack/nowayout | pudabrown 2K25 NWO | 17 | 62,358 | 81,287 | PASS |
| titus_oneil/default | Foltzyyy 2K24 port | 14 | 34,567 | 54,627 | PASS |
| sting/cotc_xv | WTF 2K23 CoTC XV | 15 | 39,223 | 63,598 | PASS |
| sting/havoc89 | WTF 2K23 Havoc '89 | 15 | 39,223 | 63,598 | PASS |
| sting/iquit | WTF 2K23 I Quit | 15 | 39,223 | 63,598 | PASS |
| sting/njpw_rude | WTF 2K23 NJPW/Rude | 15 | 39,223 | 63,598 | PASS |
| sting/poster | WTF 2K23 Poster | 15 | 39,223 | 63,598 | PASS |
| sting/vs_rich91 | WTF 2K23 vs Rich '91 | 15 | 39,223 | 63,598 | PASS |
| sting/havoc93 | WTF 2K23 Havoc '93 | 15 | 39,223 | 63,598 | PASS |

Look-checks (all 14 renders vs the mods' own reference screenshots where
they exist — Rock Preview 1-7.png, all 7 Sting RAR PNGs — else vs the
source textures): clean thighs, clean chest, clean faces, correct hair and
beard colours, all parts attached. Text proofs of correct UVs: "BIG DADDY"
reads correctly (Nash singlet), "The Rock" reads correctly (Rock trunks),
"JERICHO" reads correctly (Jericho boots), "WANTED / CACTUS JACK" reads
correctly (Cactus shirt), "STINGER" reads correctly (Sting tights),
scorpions read correctly on all 7 Sting tights.

## Fix 1: 2K23 .mdl mods (Titus + Sting)

Titus O'Neil (Foltzyyy 2K23 port) and all 7 Sting RARs (WTF 2K23) ship
`.mdl` files, not `.mcd` — no .mcd in either mod. The canonical converter
handles .mdl natively (mcd.py: the MDL! section directly, no MCD! wrapper
or trailer — 2K15-2K24 format), same call pattern, same texture layout
(BaseModel/Textures + attire Textures). Both converted cleanly on the
first pass (Titus 14 meshes, Sting 15 each). This is the first .mdl batch
through the fixed pipeline — no converter change was needed.

## Fix 2: Jericho wrist alias (plural mesh, singular texture)

SES_HEAD's Jericho meshes are named `l_wrists` / `r_wrists` (plural) but
the textures are `l_wrist_color.dds` / `r_wrist_color.dds` (singular), so
both wrists resolved to DEFAULT_FLAT grey. **Fix:** `l_wrists` → `l_wrist`
and `r_wrists` → `r_wrist` added to TEXTURE_ALIASES in texture_glbs.py
(the established pattern — same class as `nail` → `nails`).

## Fix 3: Rock Ula Fala (no source texture)

CryiNinja's Rock ships no texture for the M_Ula_Fala mesh (the Samoan seed
necklace — verified by bounds: neck/upper-chest, y 1.43-1.69). The mod's
own preview shows red-dominant seeds. **Fix:** `ula_fala` added to
FLAT_COLOR as dark red (0.45, 0.08, 0.08). Renders as the red seed
necklace, matching the preview.

Note: the Rock GLB has 43 meshes / 381,861 verts because the mod carries
a 27-piece hair-physics system (hair_hp01-27, ~14k verts each). The 2002
Rock is bald — and the render confirms the hair pieces are invisible
(inside the head / zero-scale in the source); the model renders bald,
exactly as the mod's own preview shows. The pieces are left in place
(source-faithful — the converter does not drop meshes).

## Fix 4: Sting jacket fringe (u_acce) — per-attire flats

All 7 Sting attires rendered with GREY fringe panels under the arms. The
M_U_Acce mesh is the jacket fringe (verified by bounds: y 1.15-1.53,
x +/-0.69, behind the body). No `u_acce` texture exists in any RAR, the
.mtls has no u_acce material, and the fringe UVs sample a mixed strip of
the jacket texture (V 0.01-0.22: mostly dark + accent flecks) — so a
texture mapping would be wrong. The mod's own reference screenshots show
solid-colour fringe matching each jacket's accent (bright green in
Thunderdome.png for Havoc '89, purple in IQuitMatch.png, light on the
white NJPW jacket).

**Fix:** new FLAT_COLOR_ATTIRE table in texture_glbs.py (same shape as
HAIR_COLOR_ATTIRE, checked before FLAT_COLOR), one colour per attire,
each sampled from the mod's reference screenshot and/or jacket texture:
havoc89 + havoc93 bright green (0.49, 0.74, 0.23), iquit purple (0.54,
0.29, 0.51), njpw_rude white/silver (0.85, 0.85, 0.85), cotc_xv gold
(0.56, 0.52, 0.38), poster teal-green (0.29, 0.40, 0.36), vs_rich91 pink
(0.70, 0.36, 0.58). All 7 re-rendered and look-checked after the fix.
Zero DEFAULT_FLAT grey remains in any of the 14 GLBs.

## Fix 5: Nash nash.mcd is a duplicate, not a second attire

The Nash pack ships `nash.mcd` (2.29 MB) alongside `335_Attire.mcd`
(10.4 MB) in the same attire dir. Probe conversion of both with the same
base produced IDENTICAL geometry (16 meshes / 46,966 verts / 68,705 tris
/ 355-bone skeleton; GLBs differ by 20 bytes — the label string only).
nash.mcd is the modder's working copy left in the archive. Nash has ONE
attire in this batch.

## Gate notes

- **Sting painted faces:** all 7 Sting faces are painted (orange/green
  lightning, multi-colour, white/red, pink/blue), so the gate's A2 face
  skin check is N/A for them (same painted-face rule as the Boogeyman).
  UV orientation is proven by thigh/chest/shin, which must pass.
- **B2 reference-match:** the gate only recognises `Screenshot*.png`
  references; these mods ship `Rock Preview N.png` / `Thunderdome.png` /
  etc., so B2 reports "no in-archive reference" for all 14. The manual
  look-checks against those references (above) are the real B2 — the
  comparison was done by eye, not skipped.
- **Sting geometry:** all 7 RARs share identical geometry (15 meshes /
  39,223 verts / 63,598 tris) — the attires differ in textures only, as
  the mod ships them. Each converts with its OWN baseModel.mdl path so
  texture resolution follows that set's own Textures/ dir.

## Wiring note: CHAR_MODEL_DEFAULTS is the only default path

Same as wave 2: the engine's in-ring default resolves ONLY through
CHAR_MODEL_DEFAULTS. gen_model_wiring.py only adds defaults rows for
candidate/numbered + NEW_CANON characters — so this PR adds KEVIN_NASH,
THE_ROCK, CHRIS_JERICHO, SCOTT_STEINER, CACTUS_JACK, TITUS_ONEIL, STING
to NEW_CANON in tools/models/gen_model_wiring.py, then runs merge +
gen_model_wiring and VERIFIES the rows exist in both HTML files before
committing.

Also fixed in this PR's merge script (merge_wave3a_models.py):
derive_meta now passes `attire_order` through — wave-2's dropped it, so
Sting's 7 attires would have slotted alphabetically instead of
chronologically. Sting's slots are chronological: Havoc '89 (default),
vs Rich '91, CoTC XV, NJPW vs Rude.
