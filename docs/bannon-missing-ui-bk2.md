# Bannon missing-list lane 4 — UI screen-file extraction + .bk2 study

Date: 2026-11-22. Owner: Marquis Whitacre. Repo: mhvnsnt/Bannon (private).
Scope: (a) UI `.jsfb` screen files — what exists where, parse what is parseable;
(b) `.bk2` — locate, count, give the study route. Bannon ships MP4/WebM, never `.bk2`.

**Method note / blocker:** GitHub read calls verified the items below until a
GitHub HTTP 429 (rate limit) hit during the PR #384 file-list call. Per the
rate-limit rule that is a hard stop for GitHub in this run — no further GitHub
calls were made after it. Everything marked "verified this run" was returned by
a GitHub read tool before the 429, or checked locally in `~/workspace`.
Everything marked "carried" comes from prior workspace reports, not re-verified
here. Nothing in this file is guessed.

## 0. Verdict in one paragraph

- UI inventory stands as catalogued: **8,073 paths, 83 screens, 96 projects,
  29 state machines, 69 ingame_HUD layouts** (verified this run from
  `tools/frontend/data/wwe2k26_ui_catalog.json` + `docs/2K26_UI_PULL.md` on
  main). Still **1/83 screens parsed** — `CAS_Screens.jsfb` only.
- **No UI screen `.jsfb` file exists anywhere in `~/workspace` as a loose
  file.** The only UI `.jsfb` in the workspace at all is one 1,456 B ShowAssets
  nameplate file inside `EliasPorts.zip`. All 82 other screens are
  catalogued-not-extracted (VM disk-blocked) — unchanged.
- **Three requested filenames do not exist in 2K26 under those names**
  (`MainMenu_Screens.jsfb`, `MatchSelect_Screens.jsfb`, bare
  `ShowPresentation.jsfb`). The real files are named differently (§2) — prior
  reports used shorthand names. Use the real names from now on.
- **PR #384 (create_moveset) is MERGED** (2026-11-22 20:51:18Z, into
  `muse/web-upgrade`), but its **landed file paths were NOT verified this run**
  — my first path guess was wrong on both branches and the file-list call hit
  the GitHub 429 (§5). Do not cite a path for those 13 files until re-checked.
- **`.bk2` files DO exist in hand** — 3 in the repo on main (Titus O'Neil
  entrance, 11,597,868 B) and 11 inside `~/workspace/bannon-mods` zips
  (1,009,254,612 B). The 219-file / 5.45 GB bf90 set is catalogued only, not
  extracted (§7).

## 1. UI inventory — verified counts (repo, main, sha eb352e4b)

Source files (both read this run on `main`):
- `tools/frontend/data/wwe2k26_ui_catalog.json`
  (SHA 71bc3af69562b55544bbb2c99e3f39938a900430)
- `docs/2K26_UI_PULL.md` (SHA 250cfdf166f2c3e9ee584f2f62343ccb56ca269a)
- `tools/2k26-everything-sweep/extracts/extract_ui_screens.txt`
  ("109 files": 69 bf01 + 1 bf02 + 39 bf03 entries, **83 unique paths**,
  1,684,828 B total across all entries)

| Count | Verified value | Note |
|---|---|---|
| Unique UI paths | **8,073** | bf01 6,676 / bf02 2 / bf03 2,113 / bf50 0 / bf52 1,405 (catalog `counts.by_bakedfile`; sums to 10,196 with overlap — 8,073 is the de-duplicated total) |
| UI screen files | **83** | `UI/Screens/*_Screens.jsfb`, unique paths in `extract_ui_screens.txt` |
| Project groups | **96** | `UI/Projects/*` |
| State-machine UI flows | **29** | `StateMachine/UI/*` |
| ingame_HUD layouts | **69** | `UI/Projects/ingame_HUD/*.jsfb` |
| 2k22_HUD layouts | **37** (catalog) | ⚠️ `docs/2K26_UI_PULL.md` prose says 38 — off by one vs the catalog list, which I counted as 37 entries. Flag, do not smooth over. |
| Main-menu tiles | **48** | `MM_Tile_*` in catalog |

Only parsed screen, re-verified this run: the walk JSON exists on main at
`moveset-creator/sources/CAS_Screens.jsfb.walk.json` (same SHA also at
`docs/lane-records/2k26-ui/research/CAS_Screens.jsfb.walk.json`):
`CAS_Screens.jsfb`, size **159,872 B**, file id **`CasS`**, root_off 44,
**string_count 332** (`strings_all` length 332). The "199 root entries" figure
from prior reports was **not** re-verified this run (the fetched JSON's
top-level fields are `root_vector` len 2, `table_shapes` len 20 — 199 does not
appear at that level; do not re-cite it as verified until the JSON is
re-inspected).

## 2. Name corrections — three requested filenames do not exist

Checked against the 83 unique paths in `extract_ui_screens.txt` (verified
this run). Literal-name search results: `MainMenu_Screens.jsfb` **absent**,
`MatchSelect_Screens.jsfb` **absent**, bare `ShowPresentation.jsfb` **absent**
(no such file; GitHub code search for `MainMenu_Screens` also returned 0).

| Requested (shorthand) | Real file(s) in 2K26 | Size / bakedfile | Status |
|---|---|---|---|
| `MainMenu_Screens.jsfb` | `UI/Screens/MainMenu/MainMenuAnimsAndPositions.jsfb` | 492 B, bf01 + bf03 | Catalogued, not extracted |
| | `UI/Screens/MainMenu/MainMenuBackgroundSplashes.jsfb` | 1,040 B, bf01 | Catalogued, not extracted |
| | `UI/Screens/SmartMenu_Screens.jsfb` (the actual main-menu screen file) | 39,560 B bf01 / 40,336 B bf03 | Catalogued, not extracted |
| | `UI/Screens/SmartMenuBG_Screens.jsfb` | 1,080 B bf01 / 1,168 B bf03 | Catalogued, not extracted |
| `MatchSelect_Screens.jsfb` | `UI/Screens/MatchSelect/MatchSelectMenu_Screens.jsfb` | 2,704 B, bf01 only | Catalogued, not extracted |
| `ShowPresentation.jsfb` | `UI/Screens/Universe/UniverseShowPresentation/UniverseShowPresentation_Screens.jsfb` | 1,848 B, bf01 only | Catalogued, not extracted |

Related, verified from the same list: `UI/Screens/MatchCreator/MatchCreator_Screens.jsfb`
2,568 B bf01; `CustomMatch_Screens.jsfb` 928 B bf01;
`UI/Screens/Game/PauseMenu_Screens.jsfb` 52,936 B bf01 / 54,120 B bf03;
`UI/Screens/CreateShow/CreateShow_Screens.jsfb` 13,104 B bf01;
`UI/Screens/Exhibition/ExhibitionSlotSelectionOrder.jsfb` 4,516 B bf01.

## 3. Per-target catalogue

### (a) ingame_HUD — priority layouts first (1v1 / tag / triple / fatal 4-way)

All 69 layouts are **legacy `2K18_`-prefixed files** — there are no 2K26-named
1v1/tag files. Catalog is paths-only; **per-file sizes are not in the repo**,
so no sizes are given here (do not invent them). Priority extraction order:

| Match type | File | Variant |
|---|---|---|
| 1v1 | `UI/Projects/ingame_HUD/2K18_1on1.jsfb` | `2K18_1on1_managers.jsfb` |
| Tag (2v2) | `UI/Projects/ingame_HUD/2K18_2on2.jsfb` | `2K18_2on2_managers.jsfb` |
| Triple threat | `UI/Projects/ingame_HUD/2K18_3threat.jsfb` | `2K18_3threat_managers.jsfb` |
| Fatal 4-way | `UI/Projects/ingame_HUD/2K18_4way.jsfb` | `2K18_4way_managers.jsfb` |
| Specials (same project) | `Super_Finisher_Prompt.jsfb`, `referee_meter.jsfb`, `inferno_meter.jsfb`, `Quit_Match_Minigame.jsfb`, `MITB_CashIn_Notification_Layout.jsfb`, `Gauntlet_Count.jsfb`, `Gauntlet_Name.jsfb`, `WarGames_count.jsfb`, `WarGames_Generic_Count.jsfb` | — |

Status for all 69: catalogued, not extracted, not parsed. Bannon side (carried,
not re-verified): React `HUD2K.tsx` covers the 1v1 shape only;
`K26_HUD_LAYOUTS` maps 30/69 by match type.

### (b) create_moveset — see §5 (PR #384 merged, paths unverified)

Catalogued (pre-merge, 2026-11-20) 13 files under
`UI/Projects/2K21_CREATE/create_moveset/`:
`CAM_ai_attributes.jsfb`, `CAM_attributes.jsfb`, `moveset_ai_select.jsfb`,
`moveset_combo_select.jsfb`, `moveset_copy_from_superstar.jsfb`,
`moveset_help.jsfb`, `moveset_mainmenu.jsfb` (**1,052,040 B** per prior reports),
`moveset_mainmenu_combo.jsfb`, `moveset_practice_match_options.jsfb`,
`moveset_preview_moves.jsfb`, `moveset_superstar_nameplate_placement.jsfb`,
`moveset_swap_moves_replace.jsfb`, `moveset_swap_moves_select.jsfb`.

### (c) CreateShow / ShowPresentation

- `UI/Screens/CreateShow/CreateShow_Screens.jsfb` — 13,104 B, bf01.
  Catalogued, not extracted.
- `UI/Screens/Universe/UniverseShowPresentation/UniverseShowPresentation_Screens.jsfb`
  — 1,848 B, bf01. Catalogued, not extracted.
- `CreateShow/` 42 files + `UI/Projects/CreateAShow/create_show_select_theme.jsfb`
  (carried from prior reports; per `docs/2K26_SHOWS.md` the `CreateShow/` +
  `GMMode/` + `Arena/` dirs under `bakedfile02` are empty — catalogued paths
  only, nothing extracted).
- No `.showprofile` format exists in 2K (carried).

### (d) MatchUp (show-graphics / match-card themes)

- Project group `UI/Projects/MatchUp` exists in the catalog (96 groups).
- Partial file list verified this run from
  `docs/lane-records/2k26-ui/research/ui_paths_bakedfile03.txt` (search hits):
  `UI/Projects/MatchUp/MatchUp_nitro_1995_2K19/2K19_match_card.jsfb`,
  `MatchUp_org80s_2K19/2K19_match_card.jsfb`,
  `MatchUp_orgModern_2K19/2K19_match_card.jsfb`,
  `MatchUp_orgNeon_2K19/2K19_match_card.jsfb` (at least 4 theme subdirs, each
  with a `2K19_match_card.jsfb`).
- **Full MatchUp file list NOT verified this run** (the paths-file fetch was
  cut off by the 429 stop). Status: catalogued, not extracted.

### (e) GhostWriter — 22 files

Verified this run from `docs/2K26-EVERYTHING-SWEEP.md` (main):
"22 files: StorySystem DataTables (CameraPresets, CameraZooms, Cameras,
Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs,
StorySystemAnimations), Talk DataTables (Animations, DialogAnimations,
DialogColors…), MoveSlotPresets" — `GhostWriter/`, bf01, **~500 KB total**,
status **MISSING** (no directory anywhere in any extracted subset, per
`docs/2K26-PULL-TIERS.md`). Note: the repo's `src/utils/GhostWriter.ts` is
Bannon's own file-writer utility, **unrelated** to 2K's GhostWriter story
system — do not confuse them. Also note a possible double-count:
`GhostWriter/MyGM/Dramas/MyGMDramasTable.jsfb` (358,372 B) is cited both under
GhostWriter and under MyGM's 44 files.

### (f) MusicList.jsfb

Verified this run from `docs/2K26-EVERYTHING-SWEEP.md`:
`MusicList.jsfb` **64,392 B, bf01 — MISSING**. Companion:
`RosterExclusiveMusic.jsfb` (size not stated in the hit). Jukebox context:
19 UI paths + `CustomPlaylists.jsfb` (52 B) + `Soundtracks.jsfb`. Do not
invent a track list.

### (g) MyStats_Database.db

Verified this run from `docs/2K26-EVERYTHING-SWEEP.md`:
`MyStatsDB/MyStats_Database.db` **139,264 B, bf01 — MISSING**.

### (h) director2_wwe.iff

Verified this run from `docs/2K26-EVERYTHING-SWEEP.md`:
`Director/director2_wwe.iff` **1,783,272 B (1.78 MB), bf01 — MISSING**.

### (i) Other UI-adjacent files named in the task (for completeness)

- `MatchCreator/MatchCreatorTables.jsfb` 73,280 B, bf02 — extracted, not
  decoded (Tier 0; carried).
- `Subtitle_Promo.jsfb` 329,536 B, `Subtitle_Universe.jsfb` 118,656 B,
  `Subtitle_Career.jsfb` 19,316 B, `Subtitle_Showcase.jsfb` 16,968 B — all
  bf01, missing (verified via sweep doc this run).
- `HideCtrlData` 6.8 MB, `TutorialModes.jsfb` + FTUE subtitles — catalogued,
  not extracted (carried).

## 4. What `.jsfb` files exist in `~/workspace` (checked locally this run)

Loose files (not in zips): **4 files = 2 unique files × 2 duplicate dirs**
(`~/workspace/bannon-mods/extracted/` and `~/workspace/bannon-cak-extracted/`,
same light-tube mod in both). **None is a UI screen file.**

| File | Size | FlatBuffers file_id | Parse result (header-level, this run) |
|---|---|---|---|
| `…/BakeMe/Environment/EnvironmentSetup/PropsPositions.jsfb` | 2,360 B | `Prop`, root_off 24 | Valid FlatBuffers header; no readable strings beyond `Prop` — position data, not human-readable. Not a screen file. |
| `…/BakeMe/Environment/PropsSet/PropsSet_ExtremeRules.jsfb` | 32 B | `Prop`, root_off 16 | Essentially an empty stub (32 B). Not a screen file. |

Inside `~/workspace/bannon-mods/*.zip`: **88 `.jsfb` total**. Breakdown by
kind (from `unzip -l` listings): PropConfig (arena/weapon props), CaeAdvanced
cutscene files, CutsceneAssembly, Lights, LightShow/Chases, PostProcess,
Particle/Superstar — and **exactly 1 UI file**:

| File (inside zip) | Size | FlatBuffers file_id | Parse result (header-level, this run) |
|---|---|---|---|
| `EliasPorts.zip` → `EliasPorts/Files/UI/Projects/ShowAssets/superstar_nameplates/EliasPerformance.jsfb` | 1,456 B | `Scre`, root_off 24 | Strings: `Movie1`, `Movie`, `Scene00`, `dummy_0` — a ShowAssets nameplate screen referencing a movie. The ONLY UI `.jsfb` found anywhere in the workspace. Header-level only; full decode needs the repo walker (see below). |

**No `UI/Screens/*.jsfb` in any workspace zip. No `.jsfb` walker copy in the
workspace** (`jsfb-walk.js` / `jsfb_walk.py` not present; `bannon-predecoded/`
holds only a README). Full FlatBuffers decode of the three files above needs
the repo tool `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197) — not fetched this
run because of the GitHub 429 stop. The three files are small enough that the
walker run is trivial once access resumes.

## 5. PR #384 — create_moveset (verify-first item)

**Verified this run** (`pull_request_read`, before the 429):
- PR #384, "2K26 bf01: create-a-moveset layouts + .mcd handoff (lane k)"
- State: **closed, merged = true**. Merged **2026-11-22T20:51:18Z** by
  `mhvnsnt`. Head `muse/k-bf01-moveset` (sha `5eac7c2…`), base
  **`muse/web-upgrade`** (sha `94bc8a3…`). **28 changed files, 3,961,082
  additions, 1 commit.**
- PR body claims: "The 13 create-a-moveset layout .jsfbs (raw +
  FlatBuffers-decoded JSONs) under `assets/reference/wwe2k26/create-moveset/`".

**NOT verified this run — do not cite as fact yet:**
- The path `assets/reference/wwe2k26/create-moveset/moveset_mainmenu.jsfb`
  **does not exist** on `muse/web-upgrade` nor on `main` (both
  `get_file_contents` calls returned "does not exist"). Either the filenames
  differ (subdirs, `.json` twins, different basenames) or the landing path in
  the PR body is imprecise.
- The PR file list was not obtained — the `pull_request_read` file-list call
  is the one that hit the **GitHub HTTP 429**, ending GitHub work for this run.
- Consequence: the catalog's "create_moveset catalogued, not extracted" note
  is dated 2026-11-20 and **predates the merge — it is stale**, but the
  replacement (exact landed paths) is still unverified. Next step is a single
  PR #384 file-list fetch once the rate limit clears; do not re-guess paths.

## 6. `.bk2` — locations, counts, study route

### 6a. In the repo on main — 3 files, 11,597,868 B (verified this run)

All under `assets/models/2k26/titus_oneil/entrance/` (WAVE3G landing, PR #201
lineage per `docs/WAVE3G_CONVERSION.md`):

| File | Size | SHA (main, eb352e4b) |
|---|---|---|
| `Apron.bk2` | 1,586,764 B | `2987a93233e0585a2f13338c9aaf1557bef2f36d` |
| `Banner.bk2` | 2,002,672 B | `77c56ac0fbc7f2e87c25881caedabdf9debdad95` |
| `titantron.bk2` | 8,008,432 B | `3e2aa49308955a3917e060e982fd4492f866c717` |

Total 11,597,868 B (~11.1 MiB). (The WAVE3G doc's "15.2 MB total" includes the
3.57 MB `Titus O Neil.wem` alongside these three.)

### 6b. In `~/workspace/bannon-mods` zips — 11 files, 1,009,254,612 B (verified this run)

Loose `.bk2` in the workspace: **0**. Inside zips:

**EliasPorts.zip — 6 files, 58,433,720 B (~55.7 MiB):**

| File in zip | Size |
|---|---|
| `EliasPorts/Files/Movies/SS/EliasPerformance/Apron.bk2` | 1,775,308 B |
| `EliasPorts/Files/Movies/SS/EliasPerformance/Banner.bk2` | 1,731,284 B |
| `EliasPorts/Files/Movies/SS/EliasPerformance/Barricade.bk2` | 4,324,036 B |
| `EliasPorts/Files/Movies/SS/EliasPerformance/Stage.bk2` | 30,206,312 B |
| `EliasPorts/Files/Movies/SS/EliasPerformance/Titantron.bk2` | 18,012,136 B |
| `EliasPorts/Files/UI/Assets/movies/superstar_nameplates/EliasPerformance.bk2` | 2,384,644 B |

**EnzoAndCassPorts.zip — 5 files, 950,820,892 B (~906.8 MiB):**

| File in zip | Size |
|---|---|
| `EnzoAndCassPorts/GFX/EnzoAndCass/Apron.bk2` | 198,468,208 B |
| `EnzoAndCassPorts/GFX/EnzoAndCass/Banner.bk2` | 156,945,336 B |
| `EnzoAndCassPorts/GFX/EnzoAndCass/Barricade.bk2` | 198,471,540 B |
| `EnzoAndCassPorts/GFX/EnzoAndCass/Stage.bk2` | 198,466,472 B |
| `EnzoAndCassPorts/GFX/EnzoAndCass/Titantron.bk2` | 198,469,336 B |

Note: the five Enzo/Cass files are each ~157–198 MB and four are within ~5 KB
of 198.47 MB of each other — sizes only, no decode done; verify on decode
before copying them anywhere (they dominate the workspace `.bk2` total).

### 6c. Catalogued only, not extracted — 219 files, 5.45 GB

Verified this run from `docs/2K26-TIER4-PLAN.md` / `docs/2K26-COVERAGE.md`:
**bakedfile90: 219 `.bk2` files, 5,445,116,260 B** — **169 `Movies/` + 50 `UI/`**.
These are the 2K26 titantron videos + bumper movies + UI movies. Not extracted
(disk-blocked); the 5.45 GB figure is from the bf90 catalog, not from files in
hand. Related: `Movies/` overall is 482 files (titantrons + bumpers); only the
slugs are wired, videos missing (sweep doc).

### 6d. Study route (exact, from `bannon-bk2-videos-voiceovers-all-modes.md`, verified 2026-11-22)

- **What a `.bk2` is:** Bink Video 2, RAD Game Tools, proprietary. Magic
  bytes `KB2`. **FFmpeg cannot decode Bink 2** (it decodes Bink 1 only).
  There is no free open-source BK2 encoder or decoder.
- **To study a WWE `.bk2`:** use the Bink tools on the VM (Oracle VM — the
  files and disk live there), decode/transcode it to **MP4 for study only**.
  Never ship the `.bk2`, never ship WWE's video.
- **Tool routes (all verified 2026-11-22):**
  - **A. RAD Video Tools 2026.11** (2026-11-01, 1.4 MB, Windows; Mac version
    too) — free download from radgametools.com. Import MP4 → "Bink It" →
    output `.bk2`; also exports MP4 / image sequences / WAV, batch editor
    built in. **Encoder licence is NOT free for commercial use** — RAD FAQ:
    "in no case can you use our Bink encoder for any commercial use without a
    license." Non-commercial distribution is free only if shipped with a RAD
    player showing the RAD Game Tools credit.
  - **B. Unreal Engine — `Bink2ForUnreal.exe`** — free-to-use Bink 2
    compressor inside UE: `UE_4.27\Engine\Binaries\ThirdParty\Bink\Bink2ForUnreal.exe`
    (pin UE 4.27 / 2022.05 tooling). Same commercial-licence rule applies if
    the output is shipped commercially.
  - **C. Adobe Premiere / Media Encoder plugin** — included with RAD Video
    Tools; same licence as A.
  - Do NOT use "free BK2 converter" websites or repacked RADTools downloads.
- **Smallest study targets already in hand** (no VM extraction needed):
  1. `EliasPorts.zip` → `UI/Assets/movies/superstar_nameplates/EliasPerformance.bk2`
     (2,384,644 B) — smallest `.bk2` in the workspace; a UI nameplate movie.
  2. Repo main `assets/models/2k26/titus_oneil/entrance/titantron.bk2`
     (8,008,432 B) — already in the repo, no zip handling.
  3. Then the Elias `Movies/SS` set (Apron/Banner/Barricade/Stage/Titantron)
     as the full titantron-package example.
- **Bannon ships MP4/WebM, not BK2** (owner direction, standing): a browser /
  phone PWA cannot play `.bk2` at all. Make `.bk2` only for (a) studying a WWE
  slot, (b) a future native/UE build, or (c) dropping a replacement into a
  modded PC install of 2K26. Generated cutscenes are MP4 masters.

## 7. Extraction order (next VM pass, smallest + highest-value first)

All of these are catalogued-not-extracted; the blocker is VM disk, not
knowledge. Sizes are the in-game (expanded) sizes from the verified lists.

1. `UI/Screens/SmartMenu_Screens.jsfb` (39,560 B bf01) — the real main menu.
   Check the 31-tile Bannon map against it (17 tiles unmapped).
2. `UI/Screens/MatchSelect/MatchSelectMenu_Screens.jsfb` (2,704 B) +
   `MatchCreator_Screens.jsfb` (2,568 B) + `CustomMatch_Screens.jsfb` (928 B).
3. HUD priority 8: `2K18_1on1`, `2K18_2on2`, `2K18_3threat`, `2K18_4way`
   (+ `_managers` variants) — sizes unknown, catalog is paths-only.
4. `UI/Screens/Game/PauseMenu_Screens.jsfb` (52,936 B bf01).
5. `UI/Screens/CreateShow/CreateShow_Screens.jsfb` (13,104 B) +
   `UniverseShowPresentation_Screens.jsfb` (1,848 B).
6. `GhostWriter/` 22 files (~500 KB total) — highest-value story-system pull.
7. `MusicList.jsfb` (64,392 B) + `MyStatsDB/MyStats_Database.db` (139,264 B) +
   `Director/director2_wwe.iff` (1,783,272 B).
8. `UI/Projects/MatchUp` theme files (full list first — §3d gap).
9. PR #384 file-list re-check (GitHub 429 clears first) — confirm the 13
   create_moveset landed paths before anyone cites them.
10. Full-decode the 3 workspace `.jsfb` files (§4) with
    `tools/2k26-pull-tiers/jsfb-walk.js` once GitHub access resumes.

Total for steps 1–7 (known sizes, bf01 copies): ~2.6 MB — the whole priority
UI pull is under 3 MB before the HUD layouts (whose sizes are unknown); the block is VM disk/process, not
file size.

## 8. What was NOT verified this run

- PR #384 landed paths (GitHub 429 — see §5).
- Full `UI/Projects/MatchUp` file list (429 cut the paths-file fetch short).
- Per-file sizes for the 69 ingame_HUD layouts (catalog is paths-only; no
  size source exists in the repo that this run found).
- "199 root entries" for `CAS_Screens.jsfb` (carried from prior reports; the
  re-fetched walk JSON confirms size 159,872 B, file id `CasS`, 332 strings).
- `K26_HUD_LAYOUTS` 30/69 mapping and the 31/48 main-menu tile map (carried
  from prior reports + `src/data/wwe2k26_ui.ts`, not re-fetched — 429 stop).
- Whether `muse/web-upgrade` has since merged to `main` (not checked — 429
  stop; PR #384's base proves the 13 files are on `muse/web-upgrade` at
  minimum).
- No `.bk2` was decoded this run — no Bink tool was run; the study route in
  §6d is the documented route, not a fresh decode.

## Sources

- Repo (main, sha `eb352e4b`, read this run before the 429):
  `tools/frontend/data/wwe2k26_ui_catalog.json`,
  `docs/2K26_UI_PULL.md`, `tools/2k26-everything-sweep/extracts/extract_ui_screens.txt`,
  `docs/2K26-EVERYTHING-SWEEP.md`, `docs/2K26-TIER4-PLAN.md`,
  `docs/2K26-COVERAGE.md`, `docs/2K26-PULL-TIERS.md`,
  `moveset-creator/sources/CAS_Screens.jsfb.walk.json`,
  `assets/models/2k26/titus_oneil/entrance/{Apron,Banner,titantron}.bk2`,
  PR #384 (merged 2026-11-22T20:51:18Z).
- Workspace (checked locally this run): `~/workspace/bannon-mods/*.zip`
  (`unzip -l` counts), `~/workspace/bannon-mods/extracted/`,
  `~/workspace/bannon-cak-extracted/`, `find` for loose `.jsfb`/`.bk2`,
  header-level parse (`file_id` at bytes 4–8, `strings`) of the 3 distinct
  `.jsfb` files found.
- Prior workspace reports (carried, not re-verified):
  `bannon-weapons-cages-matchtypes-menus-part-menus.md`,
  `bannon-bk2-videos-voiceovers-all-modes.md`, `bannon-2k-art-replacement-map.md`,
  `bannon-hidden-systems-catalogue.md`, `docs/2K26_SHOWS.md` (repo).
