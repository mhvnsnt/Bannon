# God Within Sources — INVENTORY

**Date:** 2026-11-20 · **Ordered by:** Mars (2026-11-20 ~10:23) — pull the files
from ALL the actual games mentioned for God Within mode.
**Build plan:** Bannon repo `docs/GOD_WITHIN_mode.md` — MDickie **Super City /
Hard Time 3D / School Days 3D** lineage crossed with a **Skyrim-style open
world**, base logic from Wrestling MPire's `World.bb` (roam/camera),
`Meetings.bb` (encounters), `Promos.bb` (dialogue), `Career.bb` (progression).
**Workdir:** `~/workspace/godwithin-sources/` · **Manifest:** `SHA256SUMS`
(1,133 files) · **Total pulled:** ~88 MB, all local — nothing downloaded to
the Oracle VM (2.2G free), no multi-GB game installs anywhere.

## How to read the God Within mapping

Each part maps to a build-plan step from `GOD_WITHIN_mode.md`:

| Step | Build-plan item | What it needs |
|---|---|---|
| 1 | **Open hub map** — locker room → arena → parking lot → street, MDickie block-load style | World/area loading, block loads, camera |
| 2 | **Populated world** — NPCs with schedule/attitude | NPC schedules, encounters, dialogue |
| 3 | **Daemon core** — persona system, quests, allegiance, turns escalate the daemon | Quest/stage systems, relationship/allegiance, progression |
| 4 | **Backstage as space** — walkable locker room/office (Meetings.bb) | Meeting/encounter rooms, interactions as spaces |
| 5 | **Persistence** — roam progress saved | Career/save structure |
| 6 | **Follow-cam `camType`** — hard-cam / follow-behind / MDickie roam | Camera modes |

Evidence labels follow the repo's EVIDENCE-LABEL LAW: **FETCH-VERIFIED** =
bytes pulled in this run (size + sha256 in `SHA256SUMS`); **SEARCH-VERIFIED**
= page text seen, no bytes pulled; **UNVERIFIED** = fetch failed (exact error
recorded). Licence verdicts are in `PROVENANCE.md`.

---

## 1. MDickie — Wrestling MPire source code (the base logic) ⭐

**Status: COMPLETE — all four base-logic files pulled and verified.**

| Item | Value |
|---|---|
| Source | archive.org `mdickie_sourcecode` — `mdickie_sourcecodes.rar` (4,746,075 B, size-verified on download) + `mdickiesourcecodearchives` — `MDickie Source Code Archives.rar` (4,557,423 B, size-verified) |
| What it is | The complete released Blitz3D source for **28 MDickie PC games**: **436 `.bb` files, 614,197 lines** |
| Location | `sources/mdickie/extracted/games/<game>/` (canonical) + original archives in `sources/mdickie/archives/` + the organised collection in `sources/mdickie/extracted/archives/` (same zips + per-game README.txt files) |
| Licence | Author-released for **modding and study only** — "do not fork the game or part of the source code and claim it as your own" (see PROVENANCE.md). Study + build original equivalents, as with all Bannon teardowns. |
| Evidence | FETCH-VERIFIED |

### The four base-logic files (Wrestling MPire 2008, Career Edition)

All four live in `sources/mdickie/extracted/games/wm2008ce/` (29 `.bb` files)
and identically in `wm2008me/` (Management Edition, 29 `.bb` files):

| File | Lines | Functions | What it is | God Within step |
|---|---|---|---|---|
| `World.bb` | 1,886 | 23 | `LoadArena()` — loads Hall/Stadium `.3ds`, `DecorateArena()` / `DecorateRing()` / `PrepareScenery()`, video/banner textures. The world/area loader. | **1** open hub map |
| `Meetings.bb` | 4,912 | 8 | `RiskBookerMeetings()` / `RiskExternalMeetings()` / `RiskWrestlerMeetings()` / `RiskLateMeetings()` / `PrepareMeeting()` / `LoadMeeter()` / `Meeting()` / `AdjustAttitude()` — the full encounter system. | **4** backstage as space, **2** populated world, **3** allegiance |
| `Promos.bb` | 4,467 | 20 | Dialogue system: `Speak()` (gestures + moving lips, 3 actors), `PushTurn()` (face/heel turns), `ChangeRelationship()` (friendship/rivalry −1/0/+1), `Pop()` crowd reactions, `PromoData` registry. Documented further on mdickie.com's code tutorials. | **2** TALK, **3** allegiance |
| `Career.bb` | 1,736 | 41 | Career progression incl. `AssignPromo()` (weaves storylines into matches). | **3** quests/progression, **5** persistence |

Supporting files in the same game: `AI.bb` (2,509 lines), `Moves.bb`
(2,774), `Negotiations.bb` (2,587), `News.bb` (2,447), `Values.bb` (2,960),
`Gameplay.bb` (the main file per the README), `Aftermath.bb`, `Training.bb`,
`Tournaments.bb`, `Items.bb`, `Ground.bb`, `Buckles.bb`.

**Camera (step 6)** — confirmed present in wm2008ce: `Camera()`,
`GetCamera(option)`, `CamConflict(command)`, `CamViable(cyc)`,
`IdentifyCentres(task)` ("0=for ref, 1=for camera").

**Verification:** Bannon's own `tools/bbparse/bbparse.mjs` ran clean on all
four files — ASTs in `notes/bbparse-test/` (`World.ast.json`,
`Meetings.ast.json`, `Promos.ast.json`, `Career.ast.json`, `_index.json`).
Domain routing: World/Meetings → reference only; Promos → dialogue pools;
Career → Node meta backend. The ingestion path the Bannon side already built
works on this source as pulled.

### The other 27 games (all in `extracted/games/`)

| Game | `.bb` files | Notes for God Within |
|---|---|---|
| `wm2008me` | 29 | Management Edition — same four base files + `Court.bb` (backstage politics) |
| `remix_ce` / `remix_me` | 28 / 29 | Wrestling MPire Remix (2011) — the final, most refined Blitz3D version; compare against 2008 for the best implementation of each system |
| `wencore` / `bencore` | 25 / 25 | Wrestling Encore / Booking Encore (2006) |
| `wmpire` | 12 | Wrestling MPire 2004, the original (no World.bb/Meetings.bb yet — those arrived in 2008) |
| `bmpire` | 13 | Booking MPire 2004 |
| `hardtime` | 18 | **Hard Time (2007)** — the prison sim: `Crimes.bb`, `Missions.bb`, schedule-driven NPC life in a facility. Closest MDickie analogue to a populated roam world. Steps **1, 2** |
| `reach` | 20 | Reach (boxing) — WM2008 was largely based on it |
| `develop` | 27 | Under Development — unreleased experiments |
| `fedbooker` / `fedwrestling` | 14 / 11 | Federation Booker / Federation Wrestling |
| `popscene` / `popscene2` / `popcorn` | 14 / 17 / 15 | Popscene (music-industry sim) — career/relationship systems in a non-wrestling setting |
| `prophet` / `youtestament` | 19 / 19 | The Making of a Prophet / The You Testament — quest/narrative structure in a story-driven game |
| `worldwaralpha` | 16 | World War Alpha |
| `wrecked` | 13 | Wrecked (driving) |
| `roots` | 17 | Grass Roots |
| `mdshow` | 7 | The MDickie Show |
| `bigbumpz` | 7 | Big BumpZ |
| `sureshot3D` / `sureshot2D` / `surewars` | 8 / 1 / 1 | Sure Shot series |
| `bstory` / `cvg` | 1 / 1 | Boxer's Story / CVG Strikes Back (single-file sources) |

Note: the standalone `hardtime_code.zip` (archive.org `hardtime_code`,
144,326 B) was also pulled and extracted, then confirmed byte-identical to
`extracted/games/hardtime/` and removed as a duplicate — `games/` is canonical.

### MDickie Unity era — modding guide (official docs)

| Item | Value |
|---|---|
| File | `sources/mdickie/guides/mdickie-unity-modding-guide.pdf` — 1,064,320 B, 7 pages, PDF 1.4 |
| Source | mdickie.com/guides/hardtime3_mods.pdf (official) |
| Covers | Wrestling Empire + Hard Time III modding: BepInEx code mods, content mods, manual install, save locations (`Save.bytes` / `ModdedSave.bytes`), troubleshooting |
| God Within | Steps **1, 5** — how the modern Unity MDickie games structure worlds, saves, and mods |
| Evidence | FETCH-VERIFIED |

### MDickie — already covered elsewhere (NOT re-pulled)

- **Wrestling Empire decompile** — 43 C# files in
  `mhvnsnt/game-reverse-engineering` `teardown/wrestling-empire/decompiled/Assembly-CSharp/`
  + local copy in `w3-mdickie/gre/teardown/wrestling-empire/`. The modern
  Unity systems (promotion manager, Atlas, CPU logic) are already wired from
  this by the w3-mdickie lane (Bannon PRs #119/#120).
- **Hard Time III + Infinite Lives Unity extraction** — catalogs in the
  Bannon lane work (`assets/mdickie_extracted/{infinite_lives,hard_time_iii}_catalog.json`,
  per `MDICKIE_QUEUE.md`); textured MDickie city/jail already wired into God
  Within roam (CITY tiles the town block, JAIL = The Yard).
- **Wrestling Empire Steam extraction** — planned in
  `MDICKIE_STEAM_EXTRACTION.md` (DepotDownloader app 1620340, needs Mars's
  Steam login) — not this lane's job; the doc is the shopping list.

### MDickie — gap: Super City / School Days (2D mobile)

Super City (2016) and School Days (2015) are 2nd-generation **mobile 2D**
games — no source was ever released for them (the Blitz3D source release
covers the PC era only). Their 3D successors are **Old School** (2023,
school) and the Unity remakes. No pull exists for these two without an APK
teardown, which was not started (no APK downloaded — would need a store
purchase/download decision). The lineage they contribute (roam-a-school /
roam-a-city, schedule-driven NPC life) is already represented by the Hard
Time source + Hard Time III catalogs above. Flagged as a gap, not a blocker.

---

## 2. Bethesda — Skyrim first (the open-world model)

### 2a. UESP format documentation (pulled via Wayback — UESP blocks direct curl)

UESP's servers return "Your request was blocked" to direct requests, so all
UESP pages were pulled through the Wayback Machine (snapshots 2021–2025) and
converted to clean text. Both the raw `.wayback.html` and converted `.txt`
are kept under `sources/bethesda/uesp/`.

| Page | `.txt` size | What it documents | God Within step |
|---|---|---|---|
| `Skyrim_Mod_Mod_File_Format` | 16,545 B | ESP/ESM/ESL plugin format: TES4 header, record types, groups, fields — the whole plugin model | **1, 5** (world data + save structure) |
| `Skyrim_Mod_Archive_File_Format` | 9,252 B | BSA v104/v105 archive format: header, folder/file records, compression | **1** (asset pipeline) |
| `Skyrim_Mod_String_Table_File_Format` | 6,615 B | .STRINGS/.ILSTRINGS/.DLSTRINGS localisation tables | **2** (dialogue text) |
| `records/PACK` | 15,047 B | **PACK records — AI packages**: PSDT schedule (time windows), procedure trees, conditions (CTDA), idle sets, package flags (Must Complete, Once Per Day, Always Sneak…). The NPC-schedule model. | **2** populated world ⭐ |
| `records/QUST` | 19,952 B | **QUST records — quests**: stages, objectives, aliases, scripts | **3** daemon core quests ⭐ |
| `records/DIAL` | 5,371 B | **DIAL records — dialogue topics** | **2** TALK |
| `records/INFO` | 5,481 B | **INFO records — dialogue branches/responses**, conditions, scripts | **2** TALK |
| `records/CELL` | 7,641 B | **CELL records — cells**: interior/exterior, persistent refs, water, lighting | **1** open hub map |
| `records/WRLD` | 6,365 B | **WRLD records — worldspaces**: cell grids, LOD, parent/child worlds | **1** open hub map |
| `records/NPC` | 12,039 B | **NPC_ records — actors**: AI data, package lists, factions, outfits, stats | **2** populated world |
| `ck-data-file` | 12,777 B | Creation Kit wiki: master/plugin files, FormIDs, load order | **1, 5** |
| `ck-usage` | 27,028 B | Creation Kit Usage: AI packages in practice (named `FactionActivityStartxDuration`, priority ordering, sandbox radius 512), references, ownership | **2** |
| `oblivion-mod-file-format` | 10,144 B | Oblivion's plugin format (BSA v103, TES4) — the format family across games | **1** (format lineage) |

Evidence: FETCH-VERIFIED (via Wayback). PACK took three attempts (Wayback
bot-block page twice, then a 2022 snapshot landed) — see WORKLOG.md.

**The design model in one paragraph (from the PACK + CK Usage docs):** every
NPC carries an ordered package list; the top package wins for its time
window (PSDT start hour + duration), and packages are named
`FactionActivityStartxDuration` (e.g. Aela's `CompanionsShift1Train15x5` =
train from 15:00 for 5 hours). Conditions (CTDA) gate packages on weather,
location, relationships, and quest state. Idle/sandbox packages fill the
gaps with a radius (default 512 units). That is the schedule system God
Within's populated world is modelled on.

### 2b. xEdit — the complete record definitions + archive tools

| Item | Value |
|---|---|
| Source | GitHub `TES5Edit/TES5Edit` — shallow clone (`--depth 1`), 581 files, 42 MB |
| Location | `sources/bethesda/xedit/` |
| Licence | **MPL 2.0** (LICENSE.txt verified in-repo) |
| Evidence | FETCH-VERIFIED |

What matters in it for God Within:

| Path | What it is |
|---|---|
| `Core/wbDefinitionsTES5.pas` | **Complete Skyrim record definitions** — every record type (QUST, DIAL, INFO, PACK, CELL, WRLD, NPC_, etc.) with every subrecord, in code. The authoritative format reference; the UESP pages are the prose version of this. |
| `Core/wbDefinitionsTES4.pas` / `wbDefinitionsTES3.pas` | Oblivion / Morrowind definitions — the format lineage |
| `Core/wbDefinitionsFO3.pas` / `wbDefinitionsFNV.pas` / `wbDefinitionsFO4.pas` / `wbDefinitionsFO76.pas` / `wbDefinitionsSF1.pas` | Fallout 3 / New Vegas / 4 / 76 / Starfield definitions — the other Bethesda games covered by the same tool |
| `Core/wbBSA.pas` / `Core/wbBSArchive.pas` | BSA archive read/write implementation |
| `Core/wbDataFormatNif.pas` / `wbNifScanner.pas` / `wbNifMath.pas` | NIF mesh parsing |
| `Core/wbHash.pas` / `wbImplementation.pas` | Plugin loading, FormID resolution, hashing |
| `BSArch*` (repo root) | BSArch — Bethesda archive browser/packer (Delphi) |
| `Core/Hardcoded/*.esp` | Reference plugins (Skyrim.esp, Oblivion.esp, Fallout4.esp…) — hardcoded form tables |

Note: xEdit is a Delphi/Windows tool — it is pulled here as **format
reference + archive code to study**, not to build on this Linux box. No
build was attempted.

### 2c. NIF mesh format — nif.xml

| Item | Value |
|---|---|
| File | `sources/bethesda/niftools/nif.xml` — 565,041 B |
| Source | GitHub `niftools/nifxml` (raw file, master) |
| Licence | **GPL-3.0** |
| What it is | The community-maintained machine-readable NIF format definition (NetImmerse/Gamebryo mesh format, all Bethesda versions incl. Skyrim SE 20.2.0.7). Powers NifSkope + the Blender Niftools add-on. |
| God Within | **1** — mesh pipeline for any Bethesda-sourced world assets |
| Evidence | FETCH-VERIFIED |

### 2d. Archive extractors

| Tool | Location | Licence | Notes |
|---|---|---|---|
| **BSArch** | inside `sources/bethesda/xedit/` (root `BSArch*`) | MPL 2.0 (same as xEdit) | Bethesda archive browser/packer — the primary BSA tool |
| **BAE** (Bethesda Archive Extractor) | `sources/bethesda/bae/` — shallow clone, 244 KB | **No licence declared** on GitHub — reference only, do not reuse code until clarified | matortheeternal/bae — second implementation, CLI extractor |
| **fo4docs BA2 spec** | `sources/bethesda/fo4docs/ba2-archives.html` — 39,148 B | CC BY-SA 4.0 (verified in page) | BA2 format (Fallout 4): BTDX header, GNRL/DX10/GNMF types, hash algorithm, DDS reconstruction |

### 2e. What was NOT pulled (deliberate)

- **No whole game installs.** No Skyrim/Oblivion/Morrowind/Fallout game data
  was downloaded (each is 6–30+ GB). The task said: formats, tools, docs,
  and specific useful data only — and the VM has 2.2G free. If a specific
  Skyrim asset is later needed for God Within (e.g. a world layout reference
  or a specific mesh), the pull is: Steam download on the Oracle VM (Mars's
  library — Skyrim is not in his 88-game Steam list per `STEAM_LIBRARY.md`,
  so it would be a purchase decision) or archive.org. Flagged, not started.
- **No Papyrus scripting reference** beyond the CK Usage page. The Creation
  Kit wiki's Papyrus docs are a follow-up pull if the daemon-core quest
  scripting needs them.
- **Morrowind/Fallout format pages** beyond xEdit's definitions. The xEdit
  `wbDefinitions*` files cover all of them in code; separate UESP prose
  pages were not pulled (Oblivion's was, as the format-family bridge).

---

## 3. Already covered elsewhere (do NOT redo)

| Source | Where it lives | Status |
|---|---|---|
| **WWE 2K26 The Island** | Full 2K26 pull program (Bannon side) | In progress — open hub model |
| **Urban Reign** | `game-reverse-engineering` teardown (~95% complete) + expanded-moves inventory (`~/workspace/expanded-moves-pull/INVENTORY.md`) | Decoded: 3,357 motions, 72 fighters, 1,151 moves — wiring only |
| **Tekken 5 Devil Within** | `game-reverse-engineering` teardown (Tekken 5) | Format docs exist |
| **Wrestling Empire** | `game-reverse-engineering` decompile + w3-mdickie lane | Wired (PRs #119/#120) |
| **Hard Time III / Infinite Lives** | Bannon lane Unity catalogs | Catalogued; city/jail wired into roam |

---

## 4. Build-plan coverage summary

| Step | Covered by | Gap |
|---|---|---|
| 1. Open hub map | World.bb (arena/world loading), CELL/WRLD docs, BSA/BA2 + NIF pipeline, HT3/IL catalogs | None — build from these |
| 2. Populated world | Meetings.bb encounters, Promos.bb dialogue, PACK schedules, NPC_ records, DIAL/INFO, Hard Time schedule sim | None — build from these |
| 3. Daemon core | Career.bb progression, QUST stages, Promos.bb PushTurn/ChangeRelationship (allegiance) | Papyrus quest-scripting reference (follow-up pull if needed) |
| 4. Backstage as space | Meetings.bb (the whole file is the meeting-room system) | None |
| 5. Persistence | Career.bb, CK save/plugin model, MDickie Unity save docs | None |
| 6. Follow-cam | Camera()/GetCamera()/CamConflict()/CamViable() in wm2008ce | None |

## 5. Disk / repo notes

- Everything lives in `~/workspace/godwithin-sources/` (~88 MB). Nothing
  was downloaded to the Oracle VM.
- **Raw and whole-game files CAN go in repos** (Mars, 2026-11-20 — the old 'no whole-game binaries' line was AI-written, not his; removed). The
  `.bb` files are author-released source (study/modding terms — see
  PROVENANCE.md); the Bannon side decides what, if anything, derived from
  them goes into a repo, per the standing rules.
- No repo pushes were made from this lane (the sweep handles it).
- No paid purchases were made.

---

## Addendum — 2026-11-20 ~22:00 (God Within Stream 3: per-person stories + Bethesda saves)

| Item | Value |
|---|---|
| File | `sources/bethesda/uesp/Skyrim_Mod_Save_File_Format.wayback.html` (54,180 B) + `Skyrim_Mod_Save_File_Format.txt` (10,711 B) |
| Source | UESP `Skyrim_Mod:Save_File_Format` via Wayback (2024 snapshot) — UESP blocks direct curl, same as the other UESP pages |
| What it documents | The `.ess` save file: magic `TESV_SAVEGAME`, header (version, saveNumber, playerName, playerLevel, playerLocation, gameDate, playerRaceEditorId, playerSex, XP, filetime, screenshot size), screenshot data, plugin info, file location table, global data tables (incl. type 107 Quest Static Data), change forms (incl. QUST change form), formID array, visited worldspaces |
| Used for | `Bannon` docs/GOD_WITHIN_SAVE_FORMAT.md — the worked reference for the God Within v2 save format |
| Evidence | FETCH-VERIFIED |
