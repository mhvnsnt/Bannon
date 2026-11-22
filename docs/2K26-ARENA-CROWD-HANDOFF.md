# HANDOFF — 2K26 Arena + Crowd + Creation Data → Crowd/Arena Program

**From:** full-pull lane (e3) arena-files · **To:** crowd/arena program
(`bannon-crowd-arena-program/`) — creator-build lane (c) especially ·
**Date:** 2026-11-22 · **Branch:** `muse/web-upgrade`

This is decoded DATA + the guide to build from it. The in-game build is
yours; this lane does not touch engine files. Full field reference:
`docs/2K26-ARENA-CROWD-DATA.md`. Reproduction: `build_compact.py` +
`tools/jsfb-walk.js` in the lane workdir
(`~/workspace/bannon-full-2k26-pull/arena-files/`).

## What landed, where, what format

All JSON, all on `muse/web-upgrade`. PR #343 (merged b91f33bf) + PR #350
(merged 2bc4c15c, interim bf03-only) + PR #360 (merged ee4dbca1, full
bf01+bf03 set) + PR #361 (merged 68c0802c, bf03 PropsSets + Inferno) +
PR #2c-2 (bf01 Environment remainder: CAA templates, collisions,
setups, PropsSet additions, Inferno bf01 comparison — this PR).
The bf01 `Environment/` pull is now COMPLETE (189 defs + 183
PostProcess + 149 remainder = all 521 files in hand).

### Arenas — start here

| File | What it is | Use it for |
|---|---|---|
| `assets/data/wwe2k26-arena-definitions.json` | 197 arenas, RESOLVED: each arena's slots -> part-file paths (`Arena/Commonness/.../*.jsfb`) + variant | The arena assembly list: which part files make up arena N. Slot ids: 3 Preload, 4 Barricade, 7 crowd-set name, 8 Ceiling_Lighting, 10 Floor, 11 Fence, 12 Floor_Mattress, 15 Global_Illumination, 21 Skydome, 23 Stadium, 26 Ring. |
| `assets/reference/wwe2k26/arenas/wwe2k26-arena-definitions-raw.json` | Same 197 defs, RAW: u64 part hashes + 6 refs pairs per def | Hash joins; bf01-vs-bf03 diffs (bf03 wins; `bf01_version` kept when they differ — all 24 overlapping pairs differ). |
| `assets/reference/wwe2k26/arenas/wwe2k26-arena-data.json` | 198 stock arenas (game ids) + 17 default-displayed ids | Arena id <-> definition join (`id` = def number, except 92/93 which have NO def, and def 423 with no ArenaData row). f6 = variant/base id. |
| `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` | 143 prop sets (88 bf02 + 14 bf03 + 41 bf01-main; 37 bf01 overlaps differ and are kept in `older_versions`), 3,220 props placed | Positions are CENTIMETRES (divide by 100), rotations DEGREES. `PropsSet_CAA_N` = Create-A-Arena templates; bf03 adds 6 CAA announce-table variants (single/double x plain/curved/emissive) + 3 ClassicAT steel-barricade sets; `PropsSet_Gameplay_*` = announce-table / brawl / chamber variants; `PropsSet_Orion_*` = Island. **Ring steps + announce tables: place from THESE sets** (Mars's 2026-11-22 order: exact positions from the 2K26 files' own assembly data, both corners). |
| `assets/reference/wwe2k26/arenas/wwe2k26-inferno-match.json` | Inferno match definition (bf03 main + bf01 version, which DIFFERS) | Fire-match def, compacted generically; field semantics UNVERIFIED. |
| `assets/reference/wwe2k26/arenas/wwe2k26-caa-arena-templates.json` | 15 CAA templates + 39 preset names | `template_names` = the CAA preset names (CAA_Classic, CAA_ECW_OneNightStand, venue Day/Evening/Night variants) — the creator-consumable part. Numeric fields unverified. |
| `assets/reference/wwe2k26/arenas/wwe2k26-game-area-collisions.json` | 21 per-arena collision volumes (00023..00983 + Default) | Gameplay-area collision volumes per arena; map the volume shapes against arena geometry. |
| `assets/reference/wwe2k26/arenas/wwe2k26-environment-setup.json` | ArenaPlayerObjects + PropsPositions | Placement tables (5 vectors); positions expected in centimetres like PropsSets — confirm experimentally. |
| `assets/reference/wwe2k26/arenas/wwe2k26-particle-sets.json` | ParticleSet_322 + ParticleSet_950 | Per-arena particle-effect sets (pyro / atmosphere refs). |
| `assets/reference/wwe2k26/arenas/wwe2k26-arena-common.json` | Arena_Common + ColorOverrides | Arena_Common is nearly EMPTY in the shipped game (f0=72, f2=4, six empty refs) — don't expect a shared part list there. ColorOverrides = per-arena color overrides. |
| `assets/reference/wwe2k26/arenas/wwe2k26-arena-postprocess.json` | Per-arena lighting/grade settings (192 numbered + 7 named = 199 files, bf01+bf03) | Ambient/fog color = `settings.f10.f1` u8 triple (e.g. 00023 = [200,200,250], ORION = [21,31,58]). Everything else is raw f32 grade data — field meanings UNVERIFIED, map experimentally, do not guess. |

### Crowd

| File | What it is | Use it for |
|---|---|---|
| `assets/reference/wwe2k26/audience/wwe2k26-crowd-defs.json` | 4 defs (Crowd00, japanese, mexican, no_kids) | The 14 bodies with selection weights + height ranges, hand props (sign / FoamHand / Camera / Mobile), 57 act rows. |
| `assets/reference/wwe2k26/audience/wwe2k26-audience-texture-params.json` | 42 texture sets (per show/era/region) | Crowd look per show. ArenaDefinition kind-7 slot NAMES the set file (e.g. `Modern_RAW1`, `Generic_USA`) — join on that string. |
| `assets/reference/wwe2k26/audience/wwe2k26-audience-composite-colors.json` | 166-color shirt palette | Crowd shirt colors (index -> [R,G,B]). |
| `assets/reference/wwe2k26/audience/wwe2k26-legacy-act-lookup.json` | 590 act lookups | Crowd animation acts (hash -> group/index). |
| `assets/reference/wwe2k26/audience/wwe2k26-audience-texture-refs.json` | 14 bodies × 39 texture-ref hash pairs | Body texture refs (names live in the `.mtls` files, e.g. `c_00_h0_color`). |
| `assets/reference/wwe2k26/audience/heads/` | 64 crowd head textures (#283) | Head textures for the 14 bodies. |
| `assets/data/wwe2k26-logos.json` | CrowdSigns (1,549) + ArenaLogos (383) (#325) | Crowd sign textures + arena logos. |

Bodies themselves: crowd-upgrade lane PR #332 (all 14 textured + faced).
Crowd placement fix: PR #328. Both open + mergeable at handoff time.

### Creation suite / shows / entrances

| File | What it is | Use it for |
|---|---|---|
| `assets/creation/wwe2k26-create-show-menus.json` | 6 Create-A-Show menu tables (831 rows) | Show-creator menu picks (commentary / etc-design / matchup / music / replay / show-load). |
| `assets/creation/wwe2k26-cas-screens.json` | 199 named CAS editor screens | Creator screen names (`Arena_InfoBox`, `cas_info_pl...`) — the screens the 2K26 CAS editor shows. |
| `assets/reference/wwe2k26/entrances/wwe2k26-entrance-lists.json` | EntranceListData (9 groups) + VictoryListData (606 rows) | Entrance/victory motion refs. Companion: creator lane's `wwe2k26-tron-setup.json` (SuperStarTronSetup, 302) + #325 `wwe2k26-movies.json` (3,582 movies + 524 tron packages). |
| `assets/creation/wwe2k26-caw-parts*.json` | CAW parts (14,440) + names (#224/#257/#258) | Superstar creator parts. NOT this lane — already in repo. |
| `assets/data/wwe2k26-props.json` | Props (859, 100% resolved) (#325) | Prop catalog (`.mcd` / `.mtls` / behavior `.jsfb` / collision `.ycl`). |
| `docs/2K26-RING-ASSEMBLY.md` + `BANNON_RING_ASSEMBLY` | Ring assembly data (#312) | Ring slot table, `_CM` color slots, canvas branding. NOT this lane. |

## Join keys (how the files connect)

- **Arena id** (ArenaData `id`) = ArenaDefinition number = PostProcess
  number = PropsSet number (where the set is named `PropsSet_NNN`).
- **Part hash** = u64 FNV-1a 64 of the lowercased catalog path. Resolve
  against `assets/reference/wwe2k26/cak-catalog-unified.json`. The
  resolved defs file already did this join for you.
- **Kind-7 slot** (ArenaDefinition) = crowd texture-set NAME string ->
  `wwe2k26-audience-texture-params.json` file of the same name.
- **Arena ids vs `.arenaprofile` slot_ids are DIFFERENT numberings.**
  Do not join them (zero overlap by construction).
- **PropsSet positions are centimetres; rotations are degrees.**

## What's still blocked (not this lane's to unblock)

- **Tier 4 CAKs** (bf51/52/56/57/60/61/80/90/100): most arena part
  MODELS/textures the resolved defs point at, and the 103/167 `_jap`/
  `_mex` crowd head textures. Gated on the DODI download (Oracle account
  + disk expansion). bf51 is corrupt as authored — SETTLED.
- **CreateShow `*Data.jsfb` companions** (CommentaryData, NameplateData,
  etc.) live in bf03, unextracted. Follow-up pull (GameDrive bf03 CAK
  works with `cak-extract-plan.js`); the menu tables are the
  creator-consumable part and are landed.
- **PostProcess semantics** beyond RGB triples: unverified. Map
  experimentally.
- **Arena part `.jsfb` geometry files** (bf01 2,301 + bf03 1,003 `Arena/`
  files): the part files the defs point at are mostly still in the CAKs.
  Pull them per-arena with `cak-extract-plan.js` as the creator needs
  them (bf01 needs the fg-01 re-extract — see `pull-arena-bf01.sh` in
  the lane workdir; the GameDrive bf01 CAK does NOT work).

## What the creator lane already stages (do not duplicate)

`bannon-crowd-arena-program/creator-build/stage/data/`:
`wwe2k26-tron-setup.json`, `wwe2k26-lightshow-chases.json` (1,179),
`wwe2k26-pyro-index.json`, `wwe2k26-titantrons.json` (225),
`wwe2k26-creation-suite-extended.json`, `wwe2k26-customize-slots.json`.

## Reproduction

- Compact JSONs: `python3 build_compact.py` in the lane workdir (needs
  `decoded/raw/`, `decoded/raw-pp*/`, `decoded/raw-defs-bf01/` walker
  outputs + `bf02-full` for ArenaData vectors).
- Walker: `node tools/jsfb-walk.js <file.jsfb> <out.json>`.
- Resolved defs: `python3 tools/build_arena_defs_full.py` (dumps via
  lane (f)'s `jsfb_dump.py`, FNV-1a join over all 7 CAK catalogs).
- VM pulls: `pull-arena-bf01.sh` (bf01, fg-01 re-extract — REQUIRED, the
  GameDrive bf01 CAK fails); bf03 pulls work against the GameDrive CAK
  directly (`cak-extract-plan.js` + `run-batches.sh`).
- VM sources (extracted, still on the VM):
  `/data/2k/extracted/2k26-subsets/bakedfile01/Environment/{ArenaDefs,
  PostProcess,CAA_ArenaDefs,GameAreaCollisions,EnvironmentSetup,
  ParticleSet,PropsSet,Match_Types}/` (521 files — the full bf01
  `Environment/` pull) and
  `bakedfile03/Environment/{ArenaDefs,PostProcess}/`.
