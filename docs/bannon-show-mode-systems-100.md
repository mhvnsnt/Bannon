# Bannon — show / mode wiring: the 28 systems to 100%

Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private). Companion: `bannon-2k26-show-universe-island.md`
(§1.2 scores, §3 in-hand files, §6 plan) and `bannon-land-all/APPEND_FIX.patch`
(marker fix + BRICKS additions — apply that first; nothing below is live until the append runs).

## 0. Score now — read this before quoting a percent

| Measure | Number | Method |
|---|---|---|
| Structure (registry/brick exists, values may still be missing) | **12/28 ≈ 43%** | §1.2 of the show/universe/island plan, 2026-11-22 |
| Values decoded + wired + playable (score 2) | **0/28** | Same table; score 2 needs wiring + playability proof, not just a file in hand |
| Content-surface, WWE 2K26 alone | **~10%** | `docs/coverage/COVERAGE_AUDIT.md` (2026-11-20, style/parity, zero data live at audit time) |
| Appended / live on main | **A0 append DONE, rest 0** | Correction to older lanes: the 5 `append_bricks.py` bricks ARE live on main @ `eb352e4` (`BANNON_v150.html` 5,614,597 B, SHA `70752044…`, 223 `window.BANNON_*`), plus Create-Show, Create-Arena, Shows, GodWithin Island, Sdb brick (`bannon-missing-append-merge.md` §0, live grep 2026-11-22 ~22:17 EST). Still NOT appended: modes ×4, creation ×1, TIER0, and all 16 pack bricks — that is what APPEND_FIX.patch + this doc land. "0% appended" is stale; "0/28 at score 2" still stands until a fresh `phone_play` census proves playability. |

Score key: **0** = missing / no source in hand. **1** = structure inventoried + registry/brick exists, values inside unextracted files still missing. **2** = values decoded + wired + playable in the hosted build. Live-service-only systems can never score 2 as 2K runs them; they score as "Bannon offline equivalent shipped" (BANNON_CARDS, localStorage saves) per the owner's closed-source direction.

## 1. Per-system wiring table (28 systems)

| # | System | Score | In-hand files | Brick / file that wires it | What plays vs what is blocked |
|---|---|---|---|---|---|
| 1 | Create-A-Show (9 sections) | 1 | Editor mirrors all 9 sections one-for-one; `.showprofile` 19 fields (Bannon-defined — no 2K format exists); `CreateShow/` 42 files + `ShowPresentation.jsfb` catalogued, not extracted | `BANNON_CREATE_SHOW_2K26` (live) + React `ShowCreator.tsx` (PR #170, 6 sections) | RUN SHOW plays match 1 live through the real fight engine; SIM SHOW resolves through the Universe sim (records, momentum, title changes). Blocked: no real 2K26 show data file; the two show creators are unmerged (React 6 sections vs brick 9 sections). |
| 2 | Universe (167 story actions) | 1 | 167 UNI_Action actions inventoried + registry; `UniverseData.jsfb` (238,456 B, bf02) **DECODED on main** — `assets/modes/wwe2k26-universe-data.json` (216,319 B): 29 shows all named, 36 sections, f5 = 391 charId↔charId pairs (391/391), f6 = 358 stat rows (358/358); `Subtitle_Universe.jsfb` 118 KB missing | `BANNON_UNIVERSE` + `BANNON_2K26_MODES` (live) | Rivalries, `simMatch`/`applyResult`, title changes, records/momentum play. Blocked: decoded Universe values not yet wired into `BANNON_UNIVERSE` (rivalries/divisions/power rankings as data); subtitles missing. First batch (§2). |
| 3 | Universe Wizard | 0 | None in Bannon | Build Bannon-original on the 2K26 structure (no 2K code copied) | Blocked: pick weekly shows + PLEs, assign superstars + champions, choose start month — build only after UniverseData is wired (§2). |
| 4 | WWE Draft | 0 | None in Bannon | Build Bannon-original on the 2K26 structure | Blocked: trade superstars between shows over a week, max 8 drafted per playthrough, rules/timeslot customisable or removable — build only after UniverseData is wired. |
| 5 | Watch Show mode | 0 | None in Bannon | Build Bannon-original (pure sim watch) | Blocked: no watch-mode shell exists; needs the Universe sim as its engine. |
| 6 | Promos (11 files) | 1 | Structure wired (Self, Callout, SelfPromoInterrupt, IssueOpenChallenge, AcceptOpenChallenge, PostMatchInterview + Talk screens); `Subtitle_Promo.jsfb` 329 KB missing | `BANNON_2K26_MODES` (live) | Promo structure + types play as data. Blocked: promo text/subtitles missing (biggest subtitle file). |
| 7 | MyGM (30 tables) | 1 | 30 tables inventoried + registry; `stars.jsfb` decoded (`wwe2k26-mygm-stars.json` on main); Dramas table 358 KB + DCGs missing (bf02, Tier 0) | `BANNON_2K26_MODES` (live) | Tables + stars play as structure. Blocked: Dramas/DCGs values inside unextracted `.jsfb`; 50-week season, Power Cards, 3 new GMs (as Bannon promoters) unbuilt. First batch for stars/DCGs decode (§2). |
| 8 | MyRISE (2,451 files) | 1 | Structure wired; chapter contents inside unextracted `.jsfb` missing; `Subtitle_Career.jsfb` 19 KB missing | `BANNON_CAREER` + `BANNON_STORY` Acts + `BANNON_2K26_MODES` (live) | Maps onto Career/Story Acts as structure. Blocked: chapter contents; 2 division-based storylines (heel/babyface decisions) unbuilt. |
| 9 | Showcase: Punked (89 files) | 1 | Structure wired (56 distinct files); ShowcaseMaster/Config values missing; `Subtitle_Showcase.jsfb` 17 KB missing | `BANNON_2K26_MODES` (live) | Structure plays. Blocked: Master/Config values; Bannon canon subject is an owner pick (Punk footage/story is 2K's — structure is the pull, not the footage). |
| 10 | MyFACTION (757 UI paths) | 1 | Structure wired (757 UI paths + MyFMode 9 files + BattlePass 6); card values in unextracted MyF files missing | `BANNON_CARDS` (offline equivalent) + `BANNON_2K26_MODES` (live) | Offline collection plays. Blocked: card values; server play, Quick Swap online, and purchases are live-service — Bannon equivalent is offline by design, never server replication. |
| 11 | Tournament (16 files) | 1 | Structure wired (16 files + TournamentFlow screens + MatchOptions/Values) | `BANNON_2K26_MODES` (live) | Structure plays. Blocked: flow/values missing. |
| 12 | The Island / Orion (808 files) | 1 | 808 files inventoried (127 worlds, 21 quests, 396 Features/Orion, 178 UI); **408 `.jsfb` decoded** (registries 12/12, OrionRewards 861 rows, 5 reward charIds 1465–1469 all named, CAS parts Available 1,617 / Purchasable 1,096 / Rewards 122 / DLC 2); quest `Story_*.jsfb` ×16 NO SOURCE; `Subtitle_Orion.jsfb` not found anywhere; ranks/towers/events/badges NO SOURCE; ENG_Orion.sdb encrypted | `BANNON_GODWITHIN_ISLAND` v1.0.0 (live; 30 walkable zones, 16 quests, harness BFS 127/127) + `assets/data/godwithin/island/` compact tables | Walkable hub plays: locker room → arena → parking lot → street → Main Hub → districts → rings → shops, factions, towers, shops, props. Blocked: no dialogue words anywhere (Sdb); quest story text (Story_*.jsfb); ranks/prestige/XP/towers/events/badges. The Island is NOT a separate mode — it folds into God Within. First batch (§2). |
| 13 | Performance Center (13 drills) | 1 | List wired (13 drills, 26 files); drill contents missing | `BANNON_WARM` / training + `BANNON_2K26_MODES` (live) | Drill list plays. Blocked: drill contents. |
| 14 | GhostWriter story system (22 files) | 0 | MISSING entirely (CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs, StorySystemAnimations, Talk DataTables, MoveSlotPresets) | Extract + decode first; Bannon equivalent on documented structure only if extraction fails | Blocked: no source in hand. Highest value missing piece for God Within story work. |
| 15 | Cutscene engine (12,728 files) | 1 | Refs wired (CutsceneAssembly 3,610 + Cdef/Csa databases + Lights 246 + Sequences 19 + ListData 35); assembly contents missing | Refs in `BANNON_2K26_MODES` (live) | Refs play. Blocked: assembly contents not extracted. |
| 16 | Highlight Reel (189 files) | 1 | Refs wired; contents missing | Refs in `BANNON_2K26_MODES` (live) | Refs play. Blocked: reel contents not extracted. |
| 17 | Jukebox / music | 1 | Engine has `BANNON_JUKEBOX`; 2K26 track list missing (`MusicList.jsfb` 64 KB) | `BANNON_JUKEBOX` + `BANNON_2K26_MODES` (live) | Jukebox engine plays. Blocked: 2K26 track list. |
| 18 | Championships + MITB (99 belts) | 1 | Registry wired (99 belts, 12 logo groups); belt display names missing (Sdb); belt art/geometry missing (2.3 GB in bf01/02/03) | `BANNON_2K26_CHAMPIONSHIPS` (live) + `BANNON_MITB` (pack brick, APPEND_FIX.patch) | Belt registry + CAC editor + canvas preview play. Blocked: names (Sdb), art/geometry (extraction); MITB holder persistence + cash-in flow need the pack brick + Universe values. |
| 19 | Match types (33) + rules | 1 | 33 types, 15 win conditions, 16 rule settings wired; `MatchCreatorTables.jsfb` (73 KB, bf02, Tier 0) decoded — **but it encodes presence-bitmasks, not scalar rule values** (all enabled slots read 0; config→match-type mapping NOT in file; definition hashes unresolved, 0/36 FNV-1a-32) | `BANNON_2K26_MATCHTYPES` (live) + `BANNON_MATCHTYPES_MODES` + `BANNON_MATCH_ENGINES` (pack bricks, APPEND_FIX.patch) | Card types exist and simulate via `simMatch`/`applyResult`; live play is 1v1 only (engine has `standard` + `hardcore`). Blocked: live multi-man engine (tag, triple threat, fatal 4-way, 5–8-man, Rumble, Chamber, WarGames); one live win check per win condition (ladder-grab + cage-escape first). First batch (§2). |
| 20 | Stables / tag teams | 0 | `TeamsTable.jsfb` 14 KB (bf02, Tier 0 — extracted, decode owed); StableAnnounceStrings missing | `BANNON_2K26_MODES` (live) once decoded | Blocked: decode not run. Tier 0 batch (§2). |
| 21 | MyStats | 0 | `MyStats_Database.db` 139 KB missing | None yet | Blocked: file not in hand. |
| 22 | Director (camera) | 0 | `director2_wwe.iff` 1.78 MB missing | None yet | Blocked: file not in hand. |
| 23 | Post effects / palettes | 0 | Missing (bf01: 8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter, …) | None yet | Blocked: files not in hand. |
| 24 | Hide / culling | 0 | HideCtrlData 6.8 MB missing | None yet | Blocked: file not in hand. |
| 25 | Tutorials / FTUE | 0 | `TutorialModes.jsfb` + FTUE subtitles missing | None yet | Blocked: files not in hand. |
| 26 | Community Creations (27 files) | 0 | Category data reusable; upload/download is live-service, not replicable offline | Offline category/config tables only | Blocked by design: no server replication; Bannon equivalent is localStorage saves. |
| 27 | Online (94 files) | 0 | Live-service; rule/lobby config tables reusable offline, not yet pulled | Offline rule/lobby tables only | Blocked by design: no server replication; local equivalents only. |
| 28 | String DBs (Sdb, 12 + 6 Orion) | 0 | 12 extracted, 0 decoded — encrypted (whole-file outer layer). Unlocks: TBD move names (5,596 TBD + 887 unnamed records), belt names, all UI strings, entrance motion names, Island dialogue words. NOTE: a lane reports Sdb strings `714,104 strings (~57 MB .strings.json)` and PR #385 "SDB name join: 247 slots unmasked" — **both UNVERIFIED here** (join table vs partial crack not established); check before citing as Sdb progress. | `BANNON_SDB2K26` (live, 9 hits) | Nothing decoded plays. Blocked: encryption. First batch (§2): check the sibling SDB lane's result first; do NOT start a fresh crack from scratch. |

**Totals: 12 systems at 1, 0 at 2, 16 at 0. Structure 12/28 ≈ 43%. Values-decoded 0/28 at full marks.**

## 2. First batch — Tier 0 + Sdb + Universe + MatchCreator + Island-enable

Land in this order. Each item states its brick, its `node --check` status, and its exit test.
`node --check` honesty note: the repo bricks in this batch (TIER0, MODES, CREATE_SHOW,
GODWITHIN_ISLAND, SDB2K26) have **no copy in this workspace** — their `node --check`
must run on the VM checkout. The 18 pack bricks WERE checked here: **18/18 HTML files
PASS (19 script blocks), re-verified 2026-11-22** (see `bannon-land-all/`; the earlier
"all node --check PASS" record stands and was re-run this session).

### 2.1 Tier 0 — the brick that unlocks the batch
- **Brick:** `tools/bricks-2k26/BANNON_2K26_TIER0.html` (repo, not in the pack).
- **Fix:** `APPEND_FIX.patch` hunks A + C — add it to `BRICKS` (last of the originals) and fix its first line to `<!-- BANNON · 2K26_TIER0 v1.0.0 — …` (marker fix hunk B makes the idempotency check see it; without the header fix every re-run would re-append it).
- **Data it carries:** UniverseData (29 shows, 391 pairs, 358 stat rows), EntranceListData (375,016 B), SuperStarTronSetup (19,092 B), VictoryListData (30,736 B), MatchCreatorTables (73,280 B), TeamsTable (14,608 B), GMMode stars/DCGs, CharProfileTable.
- **`node --check`:** VM checkout (brick not in workspace).
- **Exit test:** `grep -c TIER0 BANNON_v150.html BANNON_v150.src.html` = 1 in each; Tier 0 JSONs stop 404ing on the hosted build; `BANNON_2K26_TIER0` `typeof === 'object'`.

### 2.2 Sdb — verify before any crack attempt
- **Brick:** `BANNON_SDB2K26` — already live (9 hits). No new brick in this batch.
- **Steps:** (1) read the sibling SDB lane's result; (2) verify PR #385's "247 slots unmasked" (join table vs partial crack) and the reported 714,104-string `.strings.json`; (3) only then decide crack-the-outer-layer vs find-a-community-decrypted-copy, on the owner's own files.
- **Exit test:** one named string resolved end-to-end (move name, belt name, or Island dialogue line) from a decoded Sdb — until then Sdb stays score 0 and no system may claim its names.

### 2.3 Universe — wire the decoded values (no new decode needed)
- **Bricks:** `BANNON_2K26_MODES` + `BANNON_CREATE_SHOW_2K26` (both live) + `BANNON_UNIVERSE` (engine).
- **Data in hand:** `assets/modes/wwe2k26-universe-data.json` (216,319 B, on main).
- **Steps:** wire the 29 shows, 391 rivalry pairs, and 358 stat rows into `BANNON_UNIVERSE` as data (rivalries, divisions, power rankings); divisions + power rankings drive card generation and sim boosts (top 3 ranked get a sim boost + show up more on generated cards).
- **Exit test:** a full Universe week (7 weekly shows + 1 PLE) sims on the hosted build; a rivalry pair from f5 appears in-game; power-ranking order changes a generated card.

### 2.4 MatchCreator — consume the bitmasks honestly, then build live play
- **Bricks:** `BANNON_2K26_MATCHTYPES` (live) + `BANNON_MATCHTYPES_MODES` + `BANNON_MATCH_ENGINES` (pack bricks, APPEND_FIX.patch; `node --check` PASS here).
- **Data in hand:** MatchCreatorTables decoded — presence-bitmasks, NOT scalar rule values. Do NOT invent scalar values from them; the config→match-type mapping is not in the file.
- **Steps:** (1) wire the bitmasks as presence data (which slots a type enables); (2) build the live multi-man engine (tag → triple threat → fatal 4-way → 5–8-man → Rumble timed entries → Chamber pods → WarGames two-ring), one type at a time with a live proof each; (3) one live win check per win condition, ladder-grab + cage-escape first.
- **Exit test:** a live (not simmed) triple-threat match completes with the correct win check; `BANNON_MATCH_ENGINES` `typeof === 'object'` on the hosted build.

### 2.5 Island-enable — wire the decoded Island content into the live fold-in
- **Brick:** `BANNON_GODWITHIN_ISLAND` v1.0.0 (live; 30 zones, 16 quests).
- **Data in hand:** `assets/data/godwithin/island/` compact tables (408 `.jsfb` decoded, registries 12/12, OrionRewards 861 rows).
- **Steps:** wire decoded content into the brick, replacing Bannon-assignment stand-ins (5-node towers, numeric faction assignment) with real values where the files earn them; keep the "Bannon assignment" label where they do not. Do NOT ship WWE quest text as Bannon canon — Island quest content is re-skinned to God Within beats. NO SOURCE items stay out: `Story_*.jsfb` ×16, `QuestStoryLines.jsfb`, Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips, `Subtitle_Orion.jsfb` — pull those from the CAKs (disk relief first) before claiming more.
- **Exit test:** Island harness BFS stays 127/127; walk the full 30-zone path on the hosted build; complete a Chapter 1 questline per faction; earn a reward unlock (Bobby Newton / Marshall Thompson / Odette Beaumont / Dahlia Hex / Delilah Hex) through play.

## 3. The 7 weekly shows (what the first batch serves)

One `.showprofile` (19 fields) + one arena preset + one reskin plan per show; each proven by RUN SHOW (live match 1) + SIM SHOW. No WWE branding ships — every show is rebranded to Bannon canon via the reskin pipeline.

| Show | Day | Brand | Arena | Colours |
|---|---|---|---|---|
| MONDAY NIGHT NWC | Monday | NWC | NWC_2K | `#7a3ad0` / `#22ff88` |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | Wednesday | STICKUP | STICKUP_2K | `#ff2222` / `#1e1e1e` |
| FRIDAY NIGHT JPCW | Friday | JPCW | JPCW_2K | `#2c3e78` / `#33ccff` |
| SATURDAY NIGHT LEVEL 99 | Saturday | SHINOBI | SHINOBI_2K | `#39ff14` / `#0a0a0a` |
| SUNDAY NIGHT CORE UNLOCKED | Sunday | BUC | BANNON_2K | `#ffcf33` / `#111111` |
| MONDAY NIGHT IRON | Monday | IRONDOJO | IRONDOJO_2K | `#8895a5` / `#34495e` |
| WEDNESDAY NIGHT VOGUE | Wednesday | HOLLYWOOD | HOLLYWOOD_2K | `#d4af37` / `#111111` |

Two Mondays + two Wednesdays is canon (Book 5), not a mistake. The other 10 brands' weekly show names do not exist in the repo — owner decision, do not guess. PLEs/supercards from the books (Life in Limbo, Ascension Tournament, Tower of Babel, THE CRASH, King of the Pit, The Last Bell & Kayfabe Protocol, …) are shows too — same structure, flagged as events. The Island is NOT a show.

## 4. Clips — the 135 decoded clips this wiring serves

The clips are **pointed at, not copied into**, the landing pack (213 MB — too large for a text push; they land via branch `muse/all-animations-mod-moves` → `muse/web-upgrade`, CHECKPOINT first).

| Bank | Count | State |
|---|---|---|
| Mod-pack clips, decoded 2026-11-22 | **135 unique clips, 137 rows, 135 passed, 0 failed** | `~/workspace/bannon-modded-move-packs/decoded/raw/` (135 clip JSONs + `clips-manifest.json` = 136 files, 213 MB); `verification-report.json`: worst quaternion-norm deviation 3.33e-16; manifest `decoded/clips-manifest.json`: 137 rows, 135 unique files, 146,488,116 B. Workspace-only, 0 playable. Landing: `assets/moves/2k26/clips-animit/` + manifest refresh + add dir to BOTH deploy lists (APPEND_FIX.patch hunk D already adds it). |
| 2K26 AnimIT landed (PR #231) | 97 clips, 26 motions, 71.1 MB | In repo on web-upgrade; only chop 4662 plays live (PR #353). |
| 2K26 baked STUDIO (PR #352) | 150 clips (`.jgz`, 9.20 MB; JSON 59.95 MB) | Merged 2026-11-22 19:51 UTC into web-upgrade; data half only — engine half is PR #130 (open, stacked on #117). |
| Decoded / verified moves (bank) | 169 decoded / 932 verified moves / 4,829 clip records (older census); newer census: `animit-coverage.json` — 11,372 rows, 5,277 decoded/parsed, 5,890 bank-not-extracted, 97 landed | Do not quote the old 4,829/4,779 numbers as current without the re-audit. |
| Live in a match | **1 clip: chop 4662** (stance = frame 0 of that chop) | Everything else is decoded-but-unwired. The moveset creator pack brick (`BANNON_MOVESET_CREATOR.html`, `node --check` PASS) + clip resolver (`BANNON_FILL_GAPS_WIRING.html`, 19/19 harness) are the wiring path: `applyDecoded()` enables the moves in the creator; first live proof owed is Finn Bálor doing Coup De Grace 2 on Big Cass, eye-checked. |

## 5. What still needs a git-authed machine (not done here)

1. Clone `mhvnsnt/Bannon`, checkout `muse/web-upgrade` (head `2ce41ce0` or later), branch `muse/land-all-bannon-docs-bricks` / `muse/append-2k26-bricks` — no `gh` auth in this sandbox, private repo not clonable here.
2. Apply `APPEND_FIX.patch` (check real `@@` line numbers first), copy the 16 pack bricks into `tools/bricks-2k26/`, run the three append scripts in order, grep-verify (every marker exactly 1 per engine file), run harness gates.
3. Add the same asset dirs to `scripts/bundle_apk_assets.cjs` by hand (no verified old text for a diff hunk).
4. Land the 135 mod clips (branch `muse/all-animations-mod-moves`), the 7 ring GLBs for PR #391, the 13 weapon GLBs, and the TNA batch — all VM git pushes, not text pushes.
5. Merge queue (Mars review, 0 reviews on any queue PR as of 2026-11-22 ~22:15 EST): #387 → #392 → #393 → #391 (after GLB push; close #389 as duplicate) → #394 → #388/#198/#386 (rebase first) → #148 → #130 → #147 (blocked on base PRs #142/#117).
6. Web-upgrade → main sync, redeploy the hosted build, fresh `phone_play` census + `report.json`, then re-score this table with the same method. No score-2 claim before that census.
7. Owner decisions still open (do not guess): weekly show names for the 10 brands without one; BANNON + SHINOBI six-sided (proposed; LUCHA six-sided is owner-confirmed canon); hex scale; cage fence 2.40 m vs 1.753 m; Chamber → OCTAGON or BUC; Face Club → SHINOBI or keep; WM split AWE vs HOLLYWOOD; JCW → NETFED, GM → PROVING, Nuketown → SANDLOT (proposals); 6 canon companies' names/palettes; Showcase canon subject; MyTAG/Ranked/Ringside Pass online-vs-local; ragdoll dial A vs B; escape system — pick exactly one; repo public vs self-hosted runner (CI down, Pages frozen at run #213, 2026-10-14).

## Sources

- `bannon-2k26-show-universe-island.md` (§1.2 scores, §3 in-hand files, §6 plan) — the 28-system inventory this doc wires.
- `bannon-missing-append-merge.md` §0 (§0 live grep: 5 bricks live on main @ `eb352e4`, modes/creation/TIER0 not appended) + §4.1 (VM run sheet) + §6 (hidden-assets push spec).
- `bannon-wired-append-a1.md` (§0 live re-baseline, §1 Item 1 append run sheet, §4 deploy-tree discrepancy, §5 census).
- `bannon-list4-mcd-tier0-done.md` §3.2 (BRICKS list + TIER0 header fix) and `bannon-2k26-percent-to-100.md` §3/§37 (135 clips; marker bug).
- `bannon-audit-lane-c-animations-audio-ui-island-story-mygm-universe.md` (UniverseData decoded on main; 135-clip verification; Tier 0 wiring gap).
- `bannon-fill-all-gaps-live.md` §40 (MatchCreator presence-bitmask finding; 135-clip landing checklist).
