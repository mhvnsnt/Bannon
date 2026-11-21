# Lane G — WWE 2K ring + arena pieces + full arena/ring creation suite — WORKLOG

Lane: arena suite. Branch: Bannon `muse/owner-arena-suite` (off main `6ca9494`).
Workdir: `~/workspace/grok-declined-items/lane-arena-suite/`.
Date: 2026-11-19. Coordinator: Grok-declined-items (Mars directive ~11:21 EST).

## What this lane did

1. **Audited every starting point before writing anything** (see §Sources).
   The headline finding: Bannon already has the whole arena system — the
   Unreal data model (PR #102, 26 arenas), the K2 web arena creator
   (per-post LED, announcer tables, barricade images, venue toggles,
   reskin pipeline), and Lane A's lighting rig. What is missing is the
   2K content itself: **zero 2K arena/ring files exist in any repo**.
   The 2K19 extraction (1,678 files) is wrestlers + motions only.
2. **Wrote the spec** (`docs/arenas/WWE2K_ARENA_SUITE_SPEC.md`): the nine
   CAA categories, every piece, file formats (2K19 loose `pac/arena/`,
   YOBJ, DDS, Bink `.bk2`, 2K25/26 `.cak`), image canvas sizes, and the
   12 data tables the suite needs. Every claim carries an evidence label.
3. **Wrote the gap map** (`docs/arenas/ARENA_SUITE_GAP_MAP.md`): in-repo
   inventory (counts verified by `git ls-tree`), the 10 gaps, and the
   exact Steam download targets (app ids, depots, paths, sizes, tool
   list). Resolved the October open item: a free public `.cak`
   unpacker exists now (Aurora Forge v1.7.5 CAK Foundry).
4. **Wrote the wiring plan + UI flow spec**
   (`docs/arenas/ARENA_SUITE_WIRING.md`, `ARENA_SUITE_UI_FLOW.md`):
   2K category → Bannon system map, the web creator gaps (per-side ×
   per-tier ropes, ring size/shape/type, crowd tab, movie/LED options,
   128 props, venue shell, 26 templates), the proposed additive UE
   fields (per-post LED, per-tier pads — specified, NOT implemented, to
   keep the integration merge clean), and the full K2 UI flow for the
   missing sections.
5. **Built the scaffold** (push 2):
   - `unreal/Content/Bannon/Data/DT_BannonArenaParts_2K.json` — 27-row
     arena-part DataTable in Lane A's exact DT field shape.
   - `src/data/arena_parts_2k.ts` — the same 27-row catalog as typed
     web data + canvas sizes + ring sizes + LED modes + category map.
   - `src/data/arena_spec_bridge.ts` — pure-TS web save →
     `FBannonArenaSpec` JSON converter + `ArenaSuite2KFields`
     extension interface + `validateArenaSpec()` (web mirror of the UE
     `Validate()` rules).
6. **Verified the scaffold**: 22-check Node smoke test (all pass) +
   the REAL repo validator (`tools/arenas/validate_arena_json.cjs`
   from main) passes on bridge output: "arena JSON valid against
   BannonArenaDefinition.h". Test script at `/tmp/arena-bridge-test.mjs`
   (copies the TS files to /tmp with the import extension added —
   Node ESM needs it; the repo files keep bundler-style extensionless
   imports, matching the repo convention).

## What this lane deliberately did NOT do

- No second arena creator component — `ArenaCustomizer.tsx` already
  exists and is K2-wrapped; the wiring doc specifies additive changes
  to it instead of duplicating it.
- No edits to `BannonArenaDefinition.h`, `BannonArenaAsset.h`, or the
  26 arena JSONs — the integration merge already has a known conflict
  on the arena headers (Lane A vs PR #102); this lane adds only new
  files so it adds no third side.
- No invented file formats or paths — every UNVERIFIED item is marked
  (2K19 ring-part subfolders, misc01/04 subfolder, CAK inner paths,
  2K25/26 save layout, per-surface DDS variants).
- No western-heart branch — no western-heart content was produced
  (the 2K19 arena pull is Steam-gated work for the download lane).

## Pushes (both verified live via GitHub API, 2026-11-19)

- Push 1 (docs, 4 files): `3584a2b054f7c071a76aa945202581d38de20b1e`
  — spec, gap map, wiring plan, UI flow.
- Push 2 (scaffold, 3 files): `af11ffb2552544749956d95d2fdc24ebb39ecf7a`
  — arena-part DataTable, TS part catalog, web→UE spec bridge.
- Branch `muse/owner-arena-suite` was created by push-files off
  current main (`55758c121d`, PR #107 merged — main had moved past
  the audited `6ca9494`; the lane's files are additive, no conflict).
- Gitleaks 8.24.3 run on both staging dirs before pushing: clean,
  no leaks found. Zero deletions in both pushes.

## Sources (evidence labels)

- FETCH-VERIFIED: `git ls-tree` audits of Bannon main `6ca9494`,
  `wwe2k-wireup` `aead3fd`, Lane A `1d69541`, western-heart main
  `01c95363a` (counts in the gap map); dgpWEB 2K24 review (page text
  read); 2K Support patch notes 1.07 (page text read); markum
  arena-modding notes (page text read); in-repo docs read in this run
  (PR #102 design doc + catalog, `BannonArenaDefinition.h`, `buc.json`,
  Lane A lighting doc + rig, K2 kit, `ArenaCustomizer.tsx`,
  `arena_reskin.ts`, `ARENA_MAP_WWE.md`, `CREATORS_2K.md`, PAC/YOBJ
  format docs, 2K creation-suite targets + 2K22 research, local
  `wwe2k-moveset-ui-teardown-2026-11-18/report.md`).
- SEARCH-VERIFIED: SteamDB 2K26 depot 3717071 (142.03 GiB, build
  25975975, Oct 28 2026); 2K newsroom 2K26 Ringside Report; MKAU
  Gaming 2K26 review; SmackDown Hotel 2K26 page; SmackTalks arena
  threads (misc01/04, arentrance/arstadium, assetconv, ads);
  Operation Sports 2K26 mods guide; Aurora Forge v1.7.5 Patreon
  announcement + GitHub release (SHA-256 as published); 2K25 CAK
  inventory (15 files, sizes vary by patch — corroborated across
  multiple public file listings; torrent-site URLs NOT cited in the
  repo docs).
- Via PR #102 design doc (could not re-fetch — reddit.com blocked by
  policy in this run; see BROWSER-QUEUE.md): r/WWEGames CAA report
  (2K24), CAA sizes (2K23), 2K26 CAA breakdown, CAA improvements
  request.
- UNVERIFIED (marked in the docs): 2K19 ring-part subfolder names;
  misc01/04 subfolder; CAK inner arena paths; 2K25/26 save-file CAA
  layout; per-surface DDS variants; mat canvas size as a 2K value;
  WWE→Bannon arena pairs (Mars's call); Tribute arena slot ids
  (single-source examples only).

## Corrections to prior lane notes (found in this run)

- CREATORS_2K.md (wwe2k-wireup) says the K2 arena rebuild is
  "follow-up work" — the K2-wrapped ArenaCustomizer already exists on
  that branch (1,703 lines, per-post LED, barricade images, venue
  toggles). One stale line; fix at integration.
- The task brief said the 2K19 extraction holds arena pieces to check
  — it holds none. Verified: 1,000 motion + 641 edit + 32 ch, zero
  arena paths.
- The October research listed a public `.cak` unpacker as
  "UNCONFIRMED" — Aurora Forge v1.7.5 (free, Sep 2026) resolves it.
- 2K26 is now 142.03 GiB (build 25975975, Oct 28 2026), up from the
  ~122–128 GiB noted for v1.04. Disk warning for the download lane:
  2K25 + 2K26 do not both fit on the Oracle VM's 200 GB boot disk.

## Follow-ups

- Download lane: §4 of the gap map (2K19 `pac/arena/` first, then
  2K25/2K26 CAK listing + arena subset). Needs Mars's Steam login.
- Integration pass: §5 of the wiring doc (Lane A asset merge, the
  two proposed additive spec fields, CREATORS_2K.md stale line).
- Web follow-up: §2 of the wiring doc (the creator gaps) + UI flow
  spec — implement on the merged ArenaCustomizer.
- Mars's calls: WWE→Bannon arena pairs; 2K19-first vs newest-first
  download order; Oracle VM disk (one game at a time vs extra disk).
- Browser queue: BROWSER-QUEUE.md (3 Reddit threads, low priority).
