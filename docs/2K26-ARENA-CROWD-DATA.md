# WWE 2K26 Arena + Crowd + Creation Data

Decoded data tables from WWE 2K26 v1.06 (FitGirl), landed by the full-pull
program's arena-files lane (e2). **Data only** — the in-game build is the
crowd/arena program's job (`bannon-crowd-arena-program/`); see the HANDOFF
doc (`docs/2K26-ARENA-CROWD-HANDOFF.md`, lands with PR #2) for the
build-from-this-data guide.

No schema ships with the game. Every JSON below keeps the FlatBuffers field
numbers (`f0..f115`) and names a field's meaning ONLY where verified. u64
values are decimal strings. Hashes are u64 FNV-1a 64 of the lowercased
catalog path (lane (f) finding, proven 808/808 on PropsData) — resolve them
against `assets/reference/wwe2k26/cak-catalog-unified.json`.

Decoder: `tools/jsfb-walk.js` (arena-files workdir, built on Aurora's
jsfb-append-lib) + `build_compact.py` (compaction; re-reads two ArenaData
vector fields straight from the `.jsfb` bytes). Lane (f)'s decoder lives
in `tools/jsfb/jsfb_dump.py`.

## What landed (PR #1)

| File | Source | Contents |
|---|---|---|
| `assets/reference/wwe2k26/arenas/wwe2k26-arena-data.json` | bf02 `Arena/ArenaData.jsfb` | 198 stock arenas (game-internal ids) + 17 default-displayed ids. f55/f57 full u32 vectors extracted from raw bytes. |
| `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` | bf02 `Environment/PropsSet/*.jsfb` | 88 prop sets (incl. 6 deprecated): placed props with pos_cm / rot_deg / scale. Positions are CENTIMETRES. |
| `assets/reference/wwe2k26/audience/wwe2k26-crowd-defs.json` | bf01 `Audience/AudienceDefs/Crowd*.jsfb` | 4 crowd defs (Crowd00, japanese, mexican, no_kids): the 14 bodies with weights/heights, hand props, 57 act rows. |
| `assets/reference/wwe2k26/audience/wwe2k26-audience-texture-params.json` | bf01+bf03 `Audience/AudienceTextureParameters/*.jsfb` | 42 crowd texture sets (one per show/era/region), 46 rows each. ArenaDefinition kind-7 records name these files. |
| `assets/reference/wwe2k26/audience/wwe2k26-audience-composite-colors.json` | bf01 `.../compositecolors.jsfb` | 166-entry crowd shirt/composite color palette (index -> [R,G,B]). |
| `assets/reference/wwe2k26/audience/wwe2k26-legacy-act-lookup.json` | bf01 `Audience/Animation/LegacyActLookup.jsfb` | 590 crowd animation-act lookups (hash -> group/index). |
| `assets/reference/wwe2k26/audience/wwe2k26-audience-texture-refs.json` | bf01 `Audience/<Body>/textureRefs.jsfb` | 14 bodies × 39 texture-ref hash pairs. |
| `assets/creation/wwe2k26-create-show-menus.json` | bf02 `CreateShow/*MenuAssetData.jsfb` | 6 Create-A-Show menu tables (831 rows). |
| `assets/reference/wwe2k26/entrances/wwe2k26-entrance-lists.json` | bf02 `Entrances/EntranceListData.jsfb` + `VictoryListData.jsfb` | Entrance groups (3× 2,080-row lists + 76/9/88/304/631) + 606 victory rows. |
| `assets/creation/wwe2k26-cas-screens.json` | bf02 `UI/Screens/CAS/CAS_Screens.jsfb` | 199 CAS editor screens (named: `Arena_InfoBox`, `cas_info_pl...`) + 15 supporting tables. |

## What landed (PR #2b — full bf01+bf03 set)

- `assets/reference/wwe2k26/arenas/wwe2k26-arena-definitions-raw.json` —
  ALL 197 ArenaDefinitions (bf01 189 + bf03 32, 24 overlap; bf03 wins
  where they differ and the bf01 version is kept — all 24 overlapping
  pairs differ), raw hashes + refs.
- `assets/reference/wwe2k26/arenas/wwe2k26-arena-postprocess.json` —
  per-arena lighting/grade settings, 199 files (192 numbered + 7 named,
  bf01+bf03; 100 overlapping pairs differ, bf01 settings kept).
  4-byte fields decoded as f32; u8 triples are RGB colors.
- `assets/data/wwe2k26-arena-definitions.json` (lane (f) #325, 32 defs)
  extended to the full 197 via the same FNV-1a 64 join (1,797 resolved
  / 0 unresolved of 1,940 slots; the 143 slots without a part file are
  the kind-7 crowd-set name slots + 4 variant-only slots, as in the
  source).
- `docs/2K26-ARENA-CROWD-HANDOFF.md` — the sibling lane's build guide
  (updated to the full-set numbers).

## What landed (PR #2c-1 — bf03 PropsSets + Inferno)

- `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` — 88 ->
  102 sets: the 14 bf03 sets (all NEW names) — 6 CAA announce-table
  variants (single/double x plain/curved/emissive), 3 ClassicAT steel
  barricade sets, 3 Orion, 2 Showcase. Per-set `cak` provenance.
- `assets/reference/wwe2k26/arenas/wwe2k26-inferno-match.json` — Inferno
  match def (bf03), compacted generically; field semantics unverified.

## What landed (PR #2c-2 — bf01 Environment remainder, 149 files)

- `assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json` — 102 ->
  143 sets: the 106 bf01 sets — 41 NEW names (incl. `PropsSetEmpty`,
  `PropsSet_505` + CNA Showcase, `PropsSet_63_StoolTest`, 2 more
  deprecated Orion AOT sets) + 65 overlaps with bf02/bf03, of which 37
  differ (bf01 version kept in `older_versions`) and 28 are identical.
  3,220 props placed in total.
- `assets/reference/wwe2k26/arenas/wwe2k26-caa-arena-templates.json` —
  15 Create-A-Arena templates (CeilingLight, Crowd, CrowdPit, Entrance,
  IBL, LED_Apron, LED_CornerPost, Match/ConstructionLightSettings,
  MenuImage, RingsideLayout, Sign, Skydome, Spotlight, Stadium) +
  `template_names` (39 preset names: CAA_Classic,
  CAA_ECW_OneNightStand, CAA_Fleet_Center2017 - Day/Evening/Night, ...).
- `assets/reference/wwe2k26/arenas/wwe2k26-game-area-collisions.json` —
  21 per-arena gameplay-area collision volumes (Arena 00023..00983 +
  Default).
- `assets/reference/wwe2k26/arenas/wwe2k26-environment-setup.json` —
  ArenaPlayerObjects + PropsPositions (5 placement vectors: 27/5/32/5/1
  records).
- `assets/reference/wwe2k26/arenas/wwe2k26-particle-sets.json` —
  ParticleSet_322 + ParticleSet_950 (small files, 144 B each).
- `assets/reference/wwe2k26/arenas/wwe2k26-arena-common.json` —
  Arena_Common (nearly EMPTY in the shipped game: f0=72, f2=4, six
  empty ref records) + ColorOverrides (3 vectors: 7/2/4 records).
- `assets/reference/wwe2k26/arenas/wwe2k26-inferno-match.json` — the
  bf01 Inferno copy (23,552 B) DIFFERS from the bf03 one (23,704 B);
  kept as `bf01_version`.

Pull notes: the GameDrive `bakedfile01.cak` does NOT work with the CAK
pipeline (key unrecovered, 0-byte decompress on every protected file);
only the fg-01 re-extract via unarc/Wine produces a working CAK. The
first pull's unarc hit the wine exit-hang (CAK complete + FDIR-valid
after ~15 min, process idle for 70 min) — the script's size+FDIR check
lets it continue past a killed/timed-out unarc. `cak-verify.js` clean
on both selections (189 + 183); CAK deleted after (streaming pattern).
The 2c-2 pull reused lane (k)'s already-extracted CAK in a shared
window (its unarc done, its pull still running): `cak-verify.js` clean
149/149 in 10 seconds, no second unarc, CAK left for lane (k).

## Already in the repo — do not re-decode

- Arena definitions, resolved (slot -> partFile): `assets/data/
  wwe2k26-arena-definitions.json` (lane (f) #325; extended by this lane).
- Props (859, 100% resolved): `assets/data/wwe2k26-props.json` (#325).
- Movies (3,582) + tron packages (524): `assets/data/wwe2k26-movies.json`
  (#325). Tron setup per superstar: the creator lane's
  `wwe2k26-tron-setup.json` (from `Entrances/SuperStarTronSetup.jsfb`).
- Logos incl. CrowdSigns (1,549) + ArenaLogos (383):
  `assets/data/wwe2k26-logos.json` (#325).
- CAW parts (14,440) + part names: `assets/creation/
  wwe2k26-caw-parts*.json` (#224/#257/#258).
- Ring assembly data: PR #312 (`docs/2K26-RING-ASSEMBLY.md`).
- Crowd head textures (64 merged): `assets/reference/wwe2k26/audience/
  heads/` (#283). All 14 bodies textured + faced: crowd-upgrade lane,
  PR #332 (open).
- Arena presets (18): #218/#266. Lighting rig + fixtures: #317
  (`BANNON_ARENA_SYSTEMS`). Book shows (7): #324.
- Lightshow chases (1,179), pyro index, titantrons (225): creator lane
  stage data (from the 2026-11-20 sweep, PR #174 catalogs).

## Verified field meanings

- **ArenaData**: `id` (f2) = game-internal arena id (matches
  ArenaDefinition filenames + the default list). f6 = variant/base arena
  id (= id for 185/198). f103 = second arena-id ref (= id for 72/198).
  f50 = constant 90. f55/f57 = u32 vectors (f57 values look like item
  ids: 200001, 1100001, ...).
- **ArenaDefinition kind 7** = ALWAYS the crowd texture set (string
  naming an AudienceTextureParameters file).
- **PropsSet positions are centimetres**; rotations are degrees
  (yaw-only is the common case: 90/180/225/-90).
- **Arena ids vs `.arenaprofile` slot_ids are DIFFERENT numberings**
  (181-189, 801-824, 990-993 are Create-A-Arena custom slots — zero
  overlap with ArenaData ids).

## Gaps / blocked

- ArenaData ids **92 and 93 have NO ArenaDefinition** in bf01 or bf03
  (verified against the catalogs); def **423** has no ArenaData row.
- The `_jap`/`_mex` head TEXTURES (103/167 variants) live in Tier 4 CAKs
  (bf51/52/56/57/60/61/80/90/100) — unreachable until the DODI download
  lands (blocked on the Oracle account / disk expansion). The other 13
  bodies' heads exist in hand as raw `.dds`.
- The CreateShow `*Data.jsfb` companions (CommentaryData, EtcDesignData,
  MatchUpScreenAsset, NameplateData, ReplayData, ShowLoadData,
  CopyrightData, NameplateAnimeData) live in bf03 and are NOT extracted.
- bf03 holds 1,003 `Arena/` files (part `.jsfb` geometry refs) and bf01
  holds 2,301 — the part FILES they point at are mostly Tier 4 (models /
  textures). The resolved defs file tells you which part file each slot
  needs; the models lane owns pulling them.
- PostProcess field semantics beyond the RGB triples are UNVERIFIED —
  map experimentally, do not guess.
- bf51 is genuinely corrupt as authored (FitGirl md5 matches) — SETTLED,
  do not re-verify.
