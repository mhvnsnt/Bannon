# Wave 3b — Hunt B/D remainder (10 mods → 18 GLBs, wired as MAIN attires)

Branch: `muse/wave3b-huntbd` (vs `muse/web-upgrade`). Workdir:
`~/workspace/joemashups-convert-wave3b/`. Date: 2026-11-21.

> CORRECTION 2026-11-21 (Titan split, Mars's order ~17:25): the
> original version of this report folded Abyss + Great Khali into
> TITAN (Abyss as default, Khali as attire). Mars overruled that —
> they are standalone characters (ABYSS, GREAT_KHALI; canon names
> TBD, his call). TITAN keeps its pre-3b wiring. This report has
> been updated throughout; the converter notes below (joint counts,
> skinning fixes, Khali's old-converter GLB) still stand.

> CORRECTION 2026-11-21 (Aerialist + Melissa splits, Mars's orders
> ~19:00–19:01): the original version of this report folded Will
> Ospreay + Ricochet into The Aerialist under one RICOCHET entry and
> mapped Chyna to Melissa Kennedy as the "Chyna half". Mars ruled
> Ospreay IS The Aerialist (Ricochet is his own character, canon
> name TBD) and Chyna is her own character (canon name TBD);
> Melissa Kennedy is Stephanie McMahon with a Chyna-type build via
> 2K26 body morphing. The wiring now keys Ospreay as OSPREAY and
> Chyna as her own entry (canon null). This report has been updated
> throughout.

Mars's wire-up order (~22:18 2026-11-20): get ALL of it done and wired up
to the characters they need to go to AS THE MAIN ATTIRES.

## What landed

| Mod | Creator | Game | Canon character | GLBs | Gate | Render |
|---|---|---|---|---|---|---|
| Chyna Summerslam 2000 | DivaDash | 2K26 | Chyna (own character; canon TBD) | 1 | PASS | PASS |
| Pentagon Jr. | thirteen | 2K26 | The Matador | 2 (2K26 + 2K25) | PASS | PASS (both; same attire, two game versions) |
| The Great Muta '05 | ThaGreatMuta | 2K25 | Kiko Tanaka | 1 | PASS | PASS |
| Abyss | JJ2001 | 2K23 | Abyss (own character; canon TBD) | 1 | PASS | PASS |
| The Great Khali | felipevaldebbnn | 2K24 | The Great Khali (own character; canon TBD) | 1 | PASS | PASS |
| Road Warrior Animal | tkn57 | 2K22 | The Animal | 1 | PASS | PASS |
| Matt Hardy TNA '26 | Breezus | 2K26 | Mokk Gnarly | 1 | PASS | PASS |
| Shane Attitude Era (5 attires) | Jeb | 2K26 | Sam Kennedy | 5 | PASS | PASS (all 5; distinct jerseys, text reads correctly) |
| Damian Priest '25 | Jebuscrisps | 2K25 | Sombra Negra | 1 | PASS | PASS (vest override proven right) |
| Will Ospreay FKR | FKR | 2K19 | The Aerialist | 4 | PASS | PASS (see jacket quirk note below) |

18 GLBs, 92,021,620 bytes. Index: `assets/models/2k26/wave3b-index.json`
(the Ospreay entry is the only 2k19 one; its GLBs live under
`assets/models/2k19/osprey/`). Roster meta:
`assets/models/2k26/roster-meta-wave3b.json`.

## Canon mappings (seven confirmed; Abyss + Khali + Chyna standalone, canon TBD)

- Chyna → **CHYNA** (standalone character; canon name TBD — Mars's
  call). Summerslam 2000 is the PLACEHOLDER default until the
  1997–98 DX Chyna (the hunt list's true default, HUNT_LIST #18)
  lands. NOT a Melissa Kennedy attire (split 2026-11-21 per Mars's
  order ~19:01 — Melissa is Stephanie McMahon with a Chyna-type
  build via 2K26 body morphing, PR #268).
- Penta → **The Matador** (HUNT_LIST #30; 2010s Lucha Underground
  Pentagón Jr. = default — matches).
- Muta → **Kiko Tanaka** (standing rule: Muta mods as attires).
- Abyss → **ABYSS** (standalone character; canon name TBD — Mars's
  call). JJ2001's 2K23 mod is his default. NOT a Titan attire (split
  2026-11-21 per Mars's order; HUNT_LIST_PHASE2 #3's "monster from
  the deep" is Titan's archetype, not a mapping).
- Khali → **GREAT_KHALI** (standalone character; canon name TBD —
  Mars's call). felipevaldebbnn's 2K24 mod is his default. NOT a
  Titan attire (same split).
- Animal → **The Animal** (HUNT_LIST #34; 1983–90s LOD = default).
- Matt Hardy → **Mokk Gnarly** (HUNT_LIST #12). TNA '26 is the
  PLACEHOLDER default until the 1999–2001 Team Xtreme Matt (true
  default) lands.
- Shane → **Sam Kennedy** (HUNT_LIST #17; Mars confirmed 2026-11-20).
  WrestleMania XV (1999) defaults as the oldest of the pack's 5 attires.
  Mars wants YOUNG + OLDER models — the pack's range is the start.
- Priest → **Sombra Negra** (Mars's ruling 2026-11-19; a community
  Priest mod is the only 2K route — Priest has no .mcd in the 2K26 set).
  The un-wired SOMBRA_NEGRA.glb stays out until its likeness is verified.
- Ospreay → **The Aerialist** (HUNT_LIST #32; Ospreay 2016–19 NJPW
  junior = default — Ospreay IS The Aerialist, Mars 2026-11-21
  ~19:00; Ricochet is his own character now, canon name TBD).
  Red&black defaults, white&purple second, both entrance jackets
  after.

## Default promotions (Mars can overrule)

One existing character got a new default — the old default was
GENERIC, and Mars's quality hierarchy puts a community mod of the
actual character above a generic:

- **KIKO_TANAKA**: Muta '05 promoted over the two Tripo models. Old
  default (attire02) moved to legacy_default + entrance1. Slots now
  Muta / attire02 / attire01.

**TITAN's promotion was overruled** (Mars, 2026-11-21 ~17:25):
Abyss was promoted over the AshLanev2 model in the original merge,
but Mars ruled Abyss + Great Khali are standalone characters, not
Titan attires. TITAN is back to its pre-3b wiring (AshLanev2
attire01 default, TITAN_v2.glb legacy, attire02 entrance1); ABYSS
and GREAT_KHALI are new characters with their own defaults.

The merge script (`tools/models/merge_wave3b_models.py`) only promotes
when the roster-meta sets `promote_default`, and REFUSES if the current
default's game looks like an official 2K26 model (the wave-2
never-demote rule stands for official defaults). Scales for appended
models are recomputed against the existing target height.

## Wiring (verified in the branch, both HTML files)

- `model_sources.json`: 34 → 43 characters (9 new: CHYNA, PENTAGON_JR,
  ROAD_WARRIOR_ANIMAL, MATT_HARDY, SHANE_MCMAHON, DAMIAN_PRIEST,
  OSPREAY, ABYSS, GREAT_KHALI). KIKO_TANAKA appended + promoted;
  TITAN reverted to its pre-3b block (Abyss/Khali split out).
- `CHAR_MODEL_DEFAULTS`: 52 → 61 distinct rows (62 rows incl. a
  pre-existing MAIME duplicate), 0 lost, only KIKO_TANAKA changed
  (TITAN's default restored to attire01). All 10 wave-3b defaults
  (9 new + KIKO's changed row) verified present in BOTH
  `BANNON_v150.html` and `BANNON_v150.src.html` (the PR #198 gap —
  models wired picker-only with no defaults row — does not repeat).
- `MODEL_LIBRARY`: 94 generated rows. `CHAR_ALT_MODELS`: TITAN 4
  entries (hand-added Unmasked/White preserved; Abyss/Khali alts
  removed — they are standalone characters now), KIKO 2, OSPREAY 3,
  SHANE 3, PENTAGON_JR 1 — 0 duplicate ids, 0 duplicate urls.
- Shane's 5th attire (Invasion) is library-only (4-slot schema cap —
  same as Scott Hall's 3 extras in wave 2).
- The fixed (refreshing) `gen_model_wiring.py` lands, replacing the old
  skipping version on this branch. NEW_CANON gains the 7 new canon keys
  (CHYNA, PENTAGON_JR, ROAD_WARRIOR_ANIMAL, MATT_HARDY, SHANE_MCMAHON,
  DAMIAN_PRIEST, OSPREAY); SCOTT_HALL/BOOGEYMAN/RICOCHET stay (union
  with PR #215 — RICOCHET is Ricochet's own entry on the merged
  tree, see merge notes).

## Converter findings (all proven by byte inspection)

### BONE chunk variants (.mcd/.mdl) — PR #221's converter is incomplete

`mcd.py` `_parse_bones` assumed the 2K26 layout (count at b+16, 33-byte
records). The real files vary by game:

| File | b+8 | b+12 | b+16 | True layout |
|---|---|---|---|---|
| 2K24 Khali | 0 | 0 | 130 | .mcd (count +16, 33B) |
| 2K23 Abyss base/attire | 0x40000000 | 199/368 | 0 | count +12, 32B |
| 2K22 Animal base/attire | 130/188 | 0xFFFF0000 | 904,335,381 | count +8, 28B |

The old converter on 2K22 read n=904M → OOM-kill (twice). On 2K23 it
read n=0 → silently STATIC GLB (0 joints). PR #221's converter fixes
ONLY the 2K23 variant: it OOMs on 2K22 (no sanity guard) and REGRESSES
2K24 Khali to 0 joints (reads b+12=0). **#221 needs variant detection**
(b+8/b+12/b+16 + size arithmetic) — converter follow-up, not done here.
**Khali KEEPS the old-converter GLB** (130 joints, 12/12 skinned, gate
PASS).

### Skin-palette bug (the reason for the #221 re-conversion)

2K22/2K23 .mdl files store skin palette = 0xFFFF sentinel; the old
converter read it as a bone count >512 → skin=None for every mesh. The
pre-fix GLBs had joints that moved nothing (abyss 0/12 meshes skinned,
animal 0/15 — both PASSED the old gate). 2K22 has NO trailing skin block
at all — skinning lives in BLENDINDICES (R16×4) + BLENDWEIGHTS (R8×4)
vertex attributes. Fixes applied:

1. Abyss re-converted from ORIGINALS with #221: 12/12 skinned, 368
   joints, 43,601v.
2. `normalize_mdl_bones.py --target v23` (new, lands in
   `tools/mcd2glb/`): rewrites 2K22 BONE chunks to the 2K23 layout.
3. Converter fix in `mcd.py` `skin_data` (lands in `tools/mcd2glb/`):
   when no trailing skin block exists but BLENDINDICES/BLENDWEIGHTS
   attributes exist, decode them (4 influences/vert). Only triggers when
   skin is None, so 2K23+ is unaffected. Animal now 15/15 skinned, 207
   joints, 35,530v.
4. Regressions proven byte-identical: Abyss re-converted after the skin
   fix = same sha256; Chyna .mcd under #221 = binary payload
   byte-identical.

Patched .mdl/.mcd files are workdir intermediates — they do NOT land in
the repo (only GLBs land).

### Khali's generic ObjectN names

The 2K24 .mdl names every mesh ObjectN; the converter merges by name
(last wins) → the first GLB came out HEADLESS (head + one eye dropped)
+ 0 textures. Fixed by rename (proven by vert-count fingerprinting vs
Abyss/Animal + bounds + UV sampling) via `rename_mdl_meshes.py` (lands
in `tools/mcd2glb/`). Khali has NO teeth mesh in the source (beard
covers mouth). After fix: 12 meshes, 8 textured / 4 flat.

### Other gate fixes (all in the landed `verify_gate.py`)

- M_Tights as body alias (Chyna has NO M_Body — M_Tights IS the body);
  Chyna's "mesh" (15,892v) is a second TIGHTS layer, renamed M_Tights2.
- A3 body check follows the body mesh; A3 multi-candidate texture match
  (Muta has TWO head_color.dds — base + attire); A3 collects only dirs
  named exactly "Textures" (Priest's sibling dir held a DIFFERENT
  attire's textures).
- `{"bottoms": "tights"}` alias (Muta has no bottoms_color; UV test:
  tights 84% non-black vs underwear 42%).
- Scoped `TEXTURE_OVERRIDE = {("priest", "tops"): "vest"}` (Priest's
  Tops meshes are sleeveless torso pieces → vest, not jacket/shirt).
- A2 N/A regions (Animal's M_Body is torso-only; legs are M_Bottoms).
- REPEAT-wrap UV sampling (Khali's body v∈[1,2); clamping sampled the
  black bottom row — chest 82% clamped vs 100% wrapped).
- A5/A6 merged from PR #216's gate (normals/winding; A6 skipped for
  .mcd).
- **New A7-skinning**: the body mesh MUST have JOINTS_0+WEIGHTS_0
  (fails the old unskinned Abyss, passes Chyna).
- **New A1 parentage check**: every node may appear in at most ONE
  children list (see Ospreay, below). The old broken Ospreay GLB FAILS
  it (negative control proven).

## Ospreay (2K19 .pac → YOBJ pipeline)

- **Oodle solved**: the `ooz` binary was not on PATH and `install.sh`
  (referenced by the JBOY README) was never landed on PR #216's branch.
  Wrote `tools/yobj2glb/install.sh` (clone zao/ooz + submodule init +
  CMake build, idempotent) — it lands here.
- **pac_unpack.py texlib case fix** (lands): `_looks_like_texlib`
  compared the type code case-sensitively; Ospreay's texlibs write
  uppercase "DDS" (Gangrel's wrote lowercase "dds"), so 000A/000C were
  left as single.bin leaves. Fix: `.lower()` on the comparison.
  Re-unpack: 187 files (was 26), 28 Oodle chunks, 0 errors.
- **Texture map decoded from HIS files** (param records: 24-byte
  name/kind/value, kind 0x000F0018 = texture binding): main 0 head,
  1–9 all_color, 10–11 eye, 12 eye_ov, 13 all_color, **14–15 FLAT
  (cmm_mouth, shared game texture not in .pac)**, 16 head; hair 0 hair;
  gear1 tights/l_kneepad/r_kneepad/shoes; gear2 r_elbowpad; jacket
  jacket/head. (Differs from Gangrel: Gangrel had 13–14 all_color,
  15 FLAT.)
- **Cross-pac identity (md5-verified)**: all 4 pacs share the IDENTICAL
  main 0000.yobj and hair 2715; 2716/2717 identical across colorways;
  2718 (jacket) DIFFERS per colorway. Textures: all_color + eye SAME
  across colorways; head, Hair, tights, shoes, kneepads, elbowpad
  DIFFER; jacket.dds IDENTICAL in all 3 pacs that have it.
- **Merge** (`tools/yobj2glb/merge_yobj_parts.py`, new — generic,
  CLI-driven, byte-identical reproduction of the wave-3b merge proven):
  name-based joint remap (jboy_merge_gear.py assumes gear skeleton ==
  main 1:1, which FAILS for Ospreay: gear1 710 vs main 709, gear2/
  jackets 421). Gear1 added **64 new joints** (appended). Hair 67
  joints all shared (0 new — no Hair_b* chains, unlike Gangrel).
- **Re-parenting bug + fix**: the first merge re-parented 3 shared m*
  nodes (m000_0102, m012_0102, m012_0202) under gear1's Hair_b96_01,
  giving them TWO parents — invalid glTF; Blender refused all 4 GLBs
  (`assert gltf.vnodes[child].parent is None`) and the gate PASSED them
  anyway. Fix: shared children keep main's parentage (main's hierarchy
  is canonical). All 4 GLBs re-merged; the gate's A1 now rejects
  double-parent nodes.
- Merged attires: 23 meshes / 773 joints (match), 25 meshes / 773
  joints (entrance). 448 morph targets preserved on the main meshes.
  23/23 meshes skinned on every attire.
- Gate: 4/4 PASS — A1 (incl. parentage), A5 100.00% normals/winding,
  A6 99.2% torso-outward, A2 thigh/chest/shin/face all 100%, A3 all
  embedded textures match source DDS (diff 0.0–4.0, bar is 8), A4 all
  source sub-objects present.
- **Known quirk (source-faithful, NOT a conversion flaw):** the jacket
  .yobj carries a second subobject — a 144-vert torso wrap (Y 0.51–1.42,
  221 tris) whose ONLY texture binding in the source file is
  `g_texDiffuse -> head` (both colorways, verified from the param
  records; no alpha/color/visibility param). Its UVs span the whole
  head texture, so the face prints across the wrap — visible in the
  entrance renders as face shapes on the coat's inner panels where the
  A-pose splays the coat open. Geometry, UVs, and binding are all
  verbatim from the source; the gate's A3 confirms the embedded head
  texture matches the source DDS. Most likely a mod-authoring quirk
  (the jacket template's inner layer kept the default texture index 0
  = head) that stays hidden under the closed coat in-game. The match
  attires (the defaults) are unaffected. Changing it would mean
  inventing a look the source doesn't have — Mars's call if he wants
  the inner layer re-textured.

## Merge-order notes (for whoever merges second)

- **OSPREAY / The Aerialist (split 2026-11-21, Mars ~19:00 —
  SUPERSEDES the old RICOCHET merge-order note)**: Ospreay IS The
  Aerialist and is keyed OSPREAY; Ricochet is his own character
  (canon name TBD) whose PWG model stays under RICOCHET on
  web-upgrade (PR #215). PR #259 merged the fold first (Ospreay's
  models appended onto RICOCHET as free-slot attires); the
  canon-splits retarget split them out to OSPREAY the same day —
  do NOT append Ospreay's models onto RICOCHET.
- **NEW_CANON must be the UNION** when #198 + #215 + #221 + #222 +
  this PR merge. This branch's generator skips NEW_CANON keys missing
  from the tree's model_sources.json (SCOTT_HALL/BOOGEYMAN are skipped
  here, not crashed on) — a re-run after the merges adds their rows.
- **gen_model_wiring.py alts dedupe**: the append branch now replaces
  by id + dedupes by URL (a promotion re-slots old attires, so blind
  append duplicated TITAN_entrance1/TITAN_legacy). The legacy alt entry
  is skipped when its URL is already a slotted attire (KIKO's old
  default is both legacy AND entrance1).
- **KIKO promotion** (above) is Mars-overridable; the old default is
  preserved, never deleted. (TITAN's promotion WAS overruled — see
  the split note above.)

## Open items / owed follow-ups

- Hunt the true defaults: Chyna 1997–98 DX; Matt Hardy 1999–2001 Team
  Xtreme. (Both current defaults are placeholders, documented in the
  roster-meta bios.)
- Converter follow-up: BONE-variant detection in `mcd.py` (2K22 OOMs
  #221's converter, 2K24 regresses to 0 joints). Khali's GLB keeps the
  old-converter output until then.
- Shane's Invasion attire is library-only (4-slot cap) — surfaces in
  the picker but not in a ring/entrance slot.
- S_H_Other (24 verts) got body_color via elimination pairing in the
  texture step — heuristic misfire, negligible, noted.
- No live in-game verification yet (same caveat as waves 2/3a/3c) —
  needs a v3 deploy for in-game proof.
