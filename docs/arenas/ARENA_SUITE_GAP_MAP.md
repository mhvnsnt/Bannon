# Arena suite gap map — what's already in the repos vs what the Steam downloads must bring

Written 2026-11-19 by Lane G (arena suite). Every count below was checked
in this run with `git ls-tree` against the live branches (FETCH-VERIFIED),
unless marked otherwise. Branch heads checked: Bannon main `6ca9494`,
Bannon `wwe2k-wireup` `aead3fd`, Bannon `muse/owner-2k-unreal` (Lane A)
`1d69541`, western-heart main `01c95363a`.

## 1. The short version

- **Bannon already has the arena system.** The Unreal data model
  (`UBannonArenaDefinition`, 26 arenas as JSON), the web arena creator
  (K2-styled, with per-post LED, announcer tables, barricade images,
  venue toggles, stage parts, templates), and the reskin pipeline (WWE
  arena → Bannon arena) all exist. What is missing is the **2K content
  itself**: no 2K arena/ring mesh, texture, or arena-config file is in
  any repo yet.
- **The 2K19 extraction has zero arena files.** Western-heart's 1,673
  extracted 2K19 files are wrestlers and motions only (see §2).
- **Everything 2K-arena rides on the game-file pulls.** 2K19 comes from
  Mars's owned Steam copy (app 817130, DepotDownloader). 2K25 (app
  2878960) and 2K26 (app 3717070) are NOT owned on Steam — do NOT buy
  them; source the installs from anywhere (modding communities, repacks,
  file-sharing). The exact pull targets are in §4.
- **One blocker is already solved:** the free `.cak` unpacker the
  October research listed as "unconfirmed" now exists — Aurora Forge
  v1.7.5 CAK Foundry, free, tested on all 15 2K26 CAKs (see §4.3).

## 2. What is already in the repos

### 2.1 Bannon main (`6ca9494`) — the Unreal arena system (PR #102)

| What | Where | Count / state |
|---|---|---|
| Arena definitions (JSON) | `unreal/Content/Data/Arenas/*.json` | 26 arenas (17 presets + 3 themes + 5 envs + canon The Pit) + `_index.json` + 6 venue shells |
| Arena data model | `unreal/Source/BannonEngine/Public/Arena/BannonArenaDefinition.h` | `UBannonArenaDefinition` + `FBannonArenaSpec`: venue, stage, tron, mini-trons, ramp, ring, ringside, lighting, crowd, signage, props (max 128), branding, canon, legacy web |
| Arena builder | `unreal/Source/BannonEngine/.../Arena/BannonArenaBuilder.{h,cpp}` | `ABannonArenaBuilder`: assembles the venue at real scale from a definition or JSON name; editor preview |
| JSON library | `unreal/Source/BannonEngine/.../Arena/BannonArenaJsonLibrary.{h,cpp}` | JSON ↔ spec via `FJsonObjectConverter` |
| Arena catalog + design docs | `docs/arenas/ARENA_CATALOG.md`, `ARENA_CREATOR_DESIGN.md` | 26 arenas, ring/wide shots in `docs/arenas/img/` (47 files), real-world dimensions, 2K category map |
| Arena tools | `tools/arenas/export_web_arenas.cjs`, `validate_arena_json.cjs` | Regenerate JSON from the web build; engine-free schema check (18 structs, 8 enums, 26 arenas) |
| Legacy arena asset | `unreal/Source/BannonEngine/Public/BannonArenaAsset.h` | `UBannonArenaAsset`: ArenaID, BarricadeMesh, RampMesh, TronMaterial (4 fields — the pre-#102 asset) |
| Core arena actor | `unreal/Source/BannonCore/Public/BannonArena.h` | `ABannonArena` (owns the rope physics) + `EBannonRingTheme` (Fire/Cold/Void) |
| Arena props (KayKit) | `assets/models/arena_props/` | 23 GLBs (barrier, banners, barrels, boxes, columns, pillars, stairs, tables, torches, walls...) + `props_manifest.json` + licence |
| Crowd figures (KayKit) | `assets/models/crowd/` | 9 GLBs |
| MDickie arena shells | `assets/models/env/mdickie/world/ht3/Arena.glb`, `.../il/Arena.glb` | 2 GLBs |
| Ring images | `assets/ring/bannon_mat_logo.png`, `bannon_mat_fire.png` | Mat logos |
| Web arena customizer (old) | `src/components/ArenaCustomizer.tsx` | The 9-field original (mat, barricade, ramp, tron scale, side trons, lighting, pyro, rope colour, soundtrack) — the K2-expanded version lives on `wwe2k-wireup` only |

**Not on main:** the K2 kit, the expanded ArenaCustomizer, the reskin
module, `docs/ARENA_MAP_WWE.md`, `docs/CREATORS_2K.md`, the WMXIX and
Urban Reign stages — all of those are on `wwe2k-wireup` only (see §2.2).
The integration merge (main + `wwe2k-wireup` + lane branches) reunites
them; nothing here duplicates that work.

### 2.2 Bannon `wwe2k-wireup` (`aead3fd`) — the K2 kit + web creation suite

| What | Where | Count / state |
|---|---|---|
| K2 kit | `src/components/wwe2k/k2Theme.ts`, `K2Shell.tsx`, `K2CategoryList.tsx`, `K2Counters.tsx`, `K2Prompts.tsx`, `K2SearchSort.tsx` | The 2K look: dark navy-black, red `#e31837`, list left + preview right, prompt bar |
| 12 creators (11 built) | `src/components/wwe2k/*.tsx` | Entrance, Show, MITB, Video, Image, Signs, Match, Victory, Championship, Community Creations, HUD2K + CAW screens (Attire/BodyParts/UpperBody/LowerBody/Personas). Arena is the 12th — it lives in `ArenaCustomizer.tsx`, not in `wwe2k/` |
| Arena customizer (K2) | `src/components/ArenaCustomizer.tsx` | 1,703 lines, K2-wrapped. Tabs: templates, visuals, ring, tables, barricades, stage, lighting, venue, logos, reskin, effects. Per-post LED colours, announcer tables (cover/base separately), barricade corner images, 20 stage parts, venue-feature toggles, 6 templates. Saves one object under `customArena` |
| Reskin pipeline | `src/data/arena_reskin.ts` | `ReskinPlan` (source WWE slot → target Bannon arena + palette/logo/name/trim swaps), `WWE_ARENA_SLOTS` (8 venue types), `BANNON_ARENA_TARGETS` (6), `createReskinPlan` / `applyReskinPlan` / `describeReskinPlan` |
| WWE→Bannon arena map | `docs/ARENA_MAP_WWE.md` | Mapping doc — every WWE pairing explicitly **UNCONFIRMED, needs Mars's call** |
| Creators guide | `docs/CREATORS_2K.md` | The 12 creators + storage keys + where game-file content drops in. **Stale on one point:** it says the K2 arena rebuild is "follow-up work", but the K2-wrapped ArenaCustomizer already exists on this branch |
| Creation Suite hub | `src/pages/CreationSuite.tsx` | Hub page; Arena entry uses `ArenaCustomizer` ("wiring unchanged") |
| WMXIX arenas | `assets/stages/wmxix/` | 1,209 files: 40 OBJ point clouds (0 faces — not playable stages) + 1,167 PNG textures (aprons, mats, trons, barricades) + `ARENA-MAP.md`. Identities "likely", unconfirmed |
| Urban Reign stages | `assets/moves/urban-reign/stages/` | 22 files, 7 decoded brawl arenas (back-alley / bar / rooftop / Chinatown / junkyard) — fit the Backyard/brawl slot, not the WWE ring slots |
| 2K19 reference (small) | `assets/reference/wwe2k19/` | 49 files: character models only (`ch/` + `edit/ch/`) — a subset of the western-heart extraction |
| Announcer desk | `assets/models/props/wwe2k22_announcer_desk.glb` | 1 GLB (2K22-sourced prop) |

### 2.3 Bannon `muse/owner-2k-unreal` (Lane A, `1d69541`) — arena lighting rig

| What | Where | State |
|---|---|---|
| Lighting rig actor | `unreal/Source/BannonCore/Public/BannonArenaLightingRig.h` + `Private/BannonArenaLightingRig.cpp` | Builds the rig at BeginPlay from the arena asset; pyro cue markers; mobile tier (shadows off except key, max 4 lights) |
| Lighting doc | `docs/UE_ARENA_LIGHTING_2K.md` | Lumen baseline + mobile tiers, post-process baseline (ACES, bloom, vignette, fixed exposure) |
| Extended arena asset | `unreal/Source/BannonEngine/Public/BannonArenaAsset.h` (Lane A version) | Adds per-surface tron materials, per-post LED colours (4), light list (`FArenaLight`), pyro cue points, crowd lighting, `bUseLumen` |

**Known integration conflict (already flagged by the coordinator):**
Lane A's `BannonArenaAsset.h` was branched from pre-#102 main, so it
extends the 4-field asset — it does not know about PR #102's
`UBannonArenaDefinition` system. The integration merge must keep both:
the definition system (main) and the lighting-rig fields (Lane A).
This lane does NOT touch `BannonArenaAsset.h`, to keep that merge
clean. See `ARENA_SUITE_WIRING.md` §5.

### 2.4 Western-heart main (`01c95363a`) — 2K19 extraction + toolchain

| What | Where | Count / state |
|---|---|---|
| 2K19 extraction | `teardown/wwe2k19/extracted/` | **1,673 files: 1,000 `ingame/motion` (motion blocks), 641 `edit/` (607 CAW `ch` + fullbody/head/hair/body), 32 `ch/` (character models). ZERO arena/ring/stage/crowd files.** Verified by `git ls-tree` audit in this run — no path under the extraction mentions arena, ring, stage, ramp, crowd, tron, or barricade |
| PAC toolchain | `tools/wwe/` | `pac_unpack.py`, `yobj.py`, `yobj_to_gltf.py`, `yanm.py`, `catalog_yanm.py`, `yuke_bpe.py`, `oodle_krk.py` + `docs/PAC-FORMAT.md`, `docs/YOBJ-YANM.md` (PR #1763). Verified on 66-PAC moves pack + 920-PAC entrance pack. **This toolchain already unpacks arena pacs** (same HSPC/SHDC containers) — it needs arena pacs fed to it, not new code |
| 2K creation-suite research | `customization/wwe2k-caw/`, `docs/research/WWE2K*.md`, `docs/research/pulls/wwe-2k*/pull.json` | CAW breakdown, combined creation-suite spec, 2K25/2K26 targets (SteamDB layout), pull plans. Arena content in these docs: the 2K26 pull JSON lists "Arena parts: ring, apron, mat logos, titantron, crowd balance flags" as extractable — as a target list, not extracted files |
| No Mercy arenas | `arenas/drafts/2026-10-22/assets/no-mercy/` + `nomercy/` | 11 arenas (Raw, SmackDown, WrestleMania, Royal Rumble, SummerSlam, Survivor Series, King of the Ring, Armageddon, Backlash, No Mercy, cage) + 5 backstage areas + lobby, as OBJ and GLB + manifest |
| 2K CAW DataTables (Lane A) | Bannon Lane A branch, `unreal/Content/Bannon/Data/DT_BannonCreationParts_2K19.json` | 45 rows, all `DecodeStatus: Undecoded` (CNPC/CNCT part data not decoded yet) |

### 2.5 In flight (other lanes, not yet on any branch)

- **Lane D (JP sourcing):** VPW2 full extraction complete — 9 arenas
  among 28,321 files. Pushed to western-heart `muse/jp-sourcing`
  (`9a653e5b`). VPW2 arenas are N64-era and feed the arcade + the
  multi-source roster, not the 2K suite — but they are the only other
  game's arena geometry in the pipeline.
- **Lane F (multi-source):** per-wrestler models + movesets; does not
  cover arenas.

## 3. What is missing (the gaps)

| # | Gap | Why it matters | Fills from |
|---|---|---|---|
| G1 | No 2K arena/ring mesh or texture in any repo | The UE spec slots (`FBannonArenaPart.Mesh/Material/Texture`) are all empty soft pointers; every arena renders placeholders | Steam downloads (§4) |
| G2 | No 2K arena config data (`misc01`/`misc04`, arena assignment) | Without the assignment tables, part ids can't be mapped to arena slots | 2K19 `pac/` or CAK inner (UNVERIFIED which CAK) |
| G3 | No 2K crowd textures / chair images | Crowd is KayKit figures + tiered fill today | Steam downloads |
| G4 | No 2K tron/stage movies (`.bk2`) | Tron movies are `gen:` placeholders today | Steam downloads (reference only — Bannon videos come from the Video Creator) |
| G5 | No 2K19 `pac/arena/` pull at all | The 2K19 extraction skipped arenas entirely (batch 1 was characters + motions) | 2K19 install (app 817130) — the cheapest arena source; see §4.1 |
| G6 | CAK inner arena paths unknown | Can't target the pull inside 2K25/2K26 without listing the CAKs first | Aurora Forge CAK Foundry listing step (§4.3) |
| G7 | 2K25/2K26 save-file CAA layout unknown | The finished-arena data tables live in the save, not the install | Capture userdata saves with the downloads |
| G8 | Web creator missing 2K depth | One rope colour (not per-side × per-tier), no ring size/shape/type, no pads per tier, no steel steps, no LED apron, no crowd config, no movie/LED options per screen, 20 stage parts (not 128 prop points), no venue shell size | This lane's scaffold (push 2) + follow-up UI work — see `ARENA_SUITE_WIRING.md` |
| G9 | No web → UE bridge | A web-created arena can't become a `UBannonArenaDefinition` JSON today | This lane's scaffold (`src/data/arena_spec_bridge.ts`, push 2) |
| G10 | WWE→Bannon arena pairs unconfirmed | The reskin pipeline's source slots are venue types, not mapped pairs | Mars's call (see §5) |

## 4. Download targets — what the game-file pulls must bring back

### 4.1 The three installs

| Game | Steam app id | Content depot | Size | Build (checked) | Notes |
|---|---|---|---|---|---|
| WWE 2K19 | 817130 | (loose `pac/` tree) | ~51 GB | — | Delisted from Steam; owned copies still downloadable. **Easiest arena source:** loose files, mature tooling, no Denuvo, no CAK step |
| WWE 2K25 | 2878960 | 2878961 | 102.47 GiB on disk / 99.28 GiB download | 20915020 (2025-11-24, per Oct research — re-check at download time) | 15× `.cak` = 82.04 GiB + 93× `.pck` audio = 19.92 GiB (audio excluded). No Denuvo. **Not owned on Steam — do NOT buy; source the install from modding communities / repacks / file-sharing** |
| WWE 2K26 | 3717070 | 3717071 | 142.03 GiB on disk / 137.63 GiB compressed | 25975975 (Oct 28, 2026, SteamDB — checked 2026-11-19) | 120 files. Denuvo on the exe — file reads OK, process injection blocked. Newest assets: LED barricades, expanded apron/table customisation. **Not owned on Steam — do NOT buy; source the install from modding communities / repacks / file-sharing** |

Recommended order for ARENAS (cheapest first): **2K19 → 2K25 → 2K26**.
2K19's loose `pac/arena/` tree is directly listable and the in-repo PAC
toolchain unpacks it today. 2K25/2K26 need the CAK listing step first
(§4.3), and 2K26 is the biggest download (142 GiB).

**Disk warning for the download lane:** the Oracle VM has a 200 GB boot
disk. 2K26 alone is 142 GiB installed; 2K25 + 2K26 together do not fit
alongside the OS and the other downloads. Download one game at a time,
extract the arena subset, then delete the install (or the unneeded CAKs)
before the next. The arena subset is a small fraction of each install —
measure it at extraction time and report the real number.

### 4.2 2K19 — exact paths to pull (inside `steamapps/common/WWE 2K19/`)

Copy ONLY these (never the full 51 GB, never exes/DLLs):

| Priority | Path | Why |
|---|---|---|
| P0 | `pac/arena/` (whole tree) | Every arena/ring/stage part: `entrance/`, `stadium/`, `barricade/`, `apron/`, `trons/`, `minitrons/`, `walls/`, `headers/`, `floors/`, `misc objects/`, ring parts |
| P0 | `pac/root/misc01_start.pac` + `misc04_arena.pac` | Arena assignment/config (exact `pac/` subfolder for the misc files is **UNVERIFIED** — confirm by listing; modding threads reference them without a folder path) |
| P0 | `pac/audio/assetconv_p30.pac` | Titantron assignment |
| P1 | `pac/prop/` | Arena props |
| P1 | `pac/root/createmode.pac`, `createmode_p20.pac` | Create-mode strings/hex codes |
| P1 | `movies/titantron/*.bk2` | Titantron videos (reference; Bink) |
| P2 | `pac/arena/` file listing + sizes | Even if the pull is deferred, the listing itself (names + sizes) fills the UNVERIFIED subfolder names in the spec |
| P2 | Steam userdata save files for 2K19 | Created-arena save layout |

After the pull: run `tools/wwe/pac_unpack.py` on the arena pacs, then
`tools/wwe/yobj_to_gltf.py` on the YOBJs. Record per-file DDS headers
(DXT1/DXT5/BC7) — that answers the open texture-format question.

### 4.3 2K25 / 2K26 — CAK targets

The 15 CAK files (2K25 sizes from the install listing; 2K26 same
naming, sizes vary by patch):

```
bakedfile00.cak  (~248 bytes — near-empty)
bakedfile01.cak  ~2.8 GB
bakedfile02.cak  ~2.2 MB
bakedfile03.cak  ~1.3–1.4 GB
bakedfile50.cak  ~6 KB
bakedfile51.cak  ~12 GB
bakedfile52.cak  ~5.6 GB
bakedfile56.cak  ~12 GB
bakedfile57.cak  ~11.1 GB
bakedfile60.cak  ~12 GB
bakedfile61.cak  ~12.4 GB
bakedfile62.cak  ~2.5 GB
bakedfile80.cak  ~1–1.7 GB
bakedfile90.cak  ~1–2.5 GB
bakedfile100.cak ~4.6–6.1 GB
```

**Step 1 — list, don't guess.** Open each CAK in **Aurora Forge
v1.7.5 CAK Foundry** (free; get it from auroraforge.live — the GitHub
repo `davegranlet/AuroraForge_WWE_PC-Game_Modding_Tool` 404s as of
2026-11-19, deleted/renamed/private; the current free release is the
NT100 Stable line, which has a Linux x64 build for the Oracle VM.
SHA-256 `9616EFF638E195763CE6260DA5416F6902BC58684C7F3A0D789381F2B65F3748`
as published on Patreon — re-verify from the site at download time) and
dump the full inner file listing. This resolves the open item from the
October research ("public `.cak` unpacker not confirmed") — it is
confirmed now, and free. The Foundry browses, extracts, rebuilds, bakes,
and verifies all 15 CAKs, tested on the 2K26 release + v1.14 builds
including the substantially different `bakedfile100.cak`. It ships no
WWE files and no Oodle DLL — the game's own install supplies Oodle.

**Step 2 — find the arena subtree.** Look for the arena equivalents
of the known 2K20/2K22 landmark (`bakedfile00.cak` →
`Characters/charactermapping.jsfb`). Candidate inner paths are
**UNVERIFIED** — record what the listing actually shows (whether the
`pac/arena/` tree survives inside the CAKs, and in which baked file).
Known 2K25 modding facts that help: custom arenas install by numeric
slot id via Tribute (example ids 608/609/611 seen in a listing);
the game reads loose `.pac` overrides from `_mods`.

**Step 3 — extract the arena subset only:** arena/stage/ring/
barricade/apron/tron/crowd/prop files + the misc/assignment
equivalents + `movies/titantron` equivalents. Exclude: exes, DLLs,
`.pck` audio (19.92 GiB in 2K25), Bink cutscenes outside titantrons,
The Island / DLC content.

**Step 4 — also capture:** the Steam userdata save folder for the
app (`steamapps` sibling `userdata/<id>/2878960/remote` for 2K25,
`.../3717070/remote` for 2K26) — created arenas live there — and
`Documents\WWE2K25\config.ini` / `WWE2K26` equivalent.

**Tools the download lane needs on the Oracle VM (all free except
where noted):** Aurora Forge v1.7.5 CAK Foundry (free, auroraforge.live);
ARC Tool / Grix (free, `.pac` all versions); CakeTools + Cake Hook /
Cake View (2K22–2K25 pair; CakeView bakes `.cak` — free per the
Aurora Forge author); Data Editor / CCT (free, `.pofo`/`.moveset`);
WrestleMINUS (free, 2K19–2K20 PAC/SHDC/BIN + Oodle). NOT needed:
Tribute / CakeView Patreon installers (paid — only needed to
*install mods back into the game*, not to extract); X-Packer (paid).
Do not buy anything — extraction is fully covered by the free tools.

### 4.4 What "done" looks like for the download lane (arena subset)

- [ ] 2K19 `pac/arena/` listing (names + sizes) recorded, even if the
      full pull is deferred
- [ ] 2K19 arena pacs unpacked with `pac_unpack.py`; YOBJ → GLB via
      `yobj_to_gltf.py`; DDS headers recorded
- [ ] 2K25 + 2K26 CAK inner listings dumped (Aurora Forge) and the
      arena subtree located + recorded (no guessing)
- [ ] Arena subset extracted from the CAKs (meshes, textures, config)
- [ ] `misc01`/`misc04` (or CAK equivalents) decoded far enough to map
      arena slot → part ids
- [ ] Save-file CAA layout captured for at least one game
- [ ] Everything landed in the private store / western-heart teardown
      area per the standing rule (extracted files → private repo;
      derived catalogs → public repos), with `FILES-SHA256.txt`
      manifests

## 5. What needs Mars's call

1. **WWE→Bannon arena pairs** (`docs/ARENA_MAP_WWE.md`): which WWE
   arena (if any) each Bannon arena maps to. All pairs are currently
   UNCONFIRMED by design. The reskin pipeline works without them
   (slots are venue types), but the mapping decides what the download
   lane prioritises.
2. **2K19 vs 2K25 vs 2K26 order:** this lane recommends 2K19 first
   (cheapest, loose files, tooling ready). If Mars wants the newest
   assets first (LED barricades are 2K26-only), say so — it changes
   the download order, not the plan.
3. **Disk on the Oracle VM:** 2K26 (142 GiB) + 2K25 (102 GiB) do not
   both fit on the 200 GB boot disk with the other downloads. One at
   a time, extract, delete — or approve extra disk. (No spend without
   his word, per the standing rule.)
4. **Steam login timing:** only the 2K19 pull needs his Steam login +
   Guard code via the ttyd page (owned copy, DepotDownloader). 2K25/2K26
   are sourced from anywhere, not Steam — no login gates them.
