# Bannon — match types, Money in the Bank, Hell in a Cell, Elimination Chamber

- Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357, 2026-11-22)
- Date: 2026-11-22
- Method: read-only GitHub + local verification of `~/workspace/bannon-mods/` archives. No code changed, no downloads, no purchases, no paywall bypass.
- Companions: `bannon-2k26-show-universe-island.md` (28 systems), `bannon-systems-physics-mechanics.md`, `bannon-2k26-mods-pull-in.md`, `bannon-ring-types-assignments.md`.
- Status labels: **IN 2K26 FILES** (in the extracted/decoded base, a CAK, or a mod archive in hand — extract/decode, do not rebuild) / **IN REPO** (already in `mhvnsnt/Bannon`, usually on an open PR, unmerged) / **BUILD ONLY** (genuinely not in any 2K26 file in hand — the only things to build from scratch) / **MISSING** (catalogued but not extracted/decoded yet).

## 0. Owner correction — read this first (2026-11-22)

> You don't have to build most of that stuff. Most of that stuff comes straight from the WWE 2K26 files.

Applied throughout this file. **Every item below carries an "in 2K26 files" vs "build only" verdict, and the work order is extract-first:**

1. **Decode what is already extracted** — the Tier 0 bf02 tables (already extracted on the VM, see §1.3) unlock the per-type rule *values* for all 33 match types, the Universe match tables, and the MITB cash-in values. Do not build any of those rules from scratch until the walker has read them.
2. **Extract the geometry already in hand on disk** — the Rev Free Pack `.cak` (Elimination Chamber 2026 arena), the HIAC 2009 `.cak`, and the TLC 2009 `.cak` in `~/workspace/bannon-mods/` hold the cage/chamber/cell geometry. CAK → YOBJ → GLB is an extraction lane, not a build.
3. **Merge what already exists** — the 33-type brick (PR #174, open) already registers every 2K26 match type. Merging beats re-building.
4. **Build only what is genuinely NOT in the 2K26 files** — §6 lists exactly five things. Everything else in this file is an extract/decode/merge job, and any plan that builds a 2K26 item from scratch before steps 1–3 is wrong.

A second consequence: where an earlier draft of this section said "build X", if X turns out to be in the files, this file says **IN 2K26 FILES — extract, do not build**, and the build step is struck through in favour of the extraction step.

## 1. The full 2K26 match-type list — exact, from the files

Source: `assets/matchtypes/wwe2k26-match-types.json` (22 KB, generated 2026-11-20, lane `bannon-2k26-everything/sweep`, in repo on main). Its own note: *"Derived from CAK catalogs (6 of 14 CAKs extracted: 00/01/02/03/50/52), the clip-link lane catalogs (PR #169), the UI catalog (PR #170), the CAW catalog, and the models index. No .jsfb binary was parsed here; values that live inside unextracted binaries are null with pending_file."* So this list is **type names + win conditions + evidence file paths**, grounded in HUD layout files and `MatchCreator/DisabledSettings/` files. Per-type rule *values* (DQ on/off, count-out, rope break, time limit per type) are NOT in this file — they live in `MatchCreatorTables.jsfb` (§1.3).

**33 match types, verbatim from the file:**

| # | id | Name | Win condition(s) | Evidence file(s) in the registry |
|---|---|---|---|---|
| 1 | `singles` | Singles | PinSubmission | `UI/Projects/ingame_HUD/2K18_1on1.jsfb` |
| 2 | `tag_2v2` | Tag Team | PinSubmission | `UI/Projects/ingame_HUD/2K18_2on2.jsfb` |
| 3 | `tag_3v3` | 6-Man Tag | PinSubmission | `UI/Projects/ingame_HUD/2K18_3on3.jsfb` |
| 4 | `tag_2v3` | Handicap Tag 2v3 | PinSubmission | `UI/Projects/ingame_HUD/2K18_2on3.jsfb` |
| 5 | `triple_threat` | Triple Threat | PinSubmission | `UI/Projects/ingame_HUD/2K18_3threat.jsfb` |
| 6 | `fatal_4way` | Fatal 4-Way | PinSubmission | `UI/Projects/ingame_HUD/2K18_4way.jsfb` |
| 7 | `multi_5man` | 5-Man | PinSubmission, OverTheTopRope | `UI/Projects/ingame_HUD/2K18_5man.jsfb` |
| 8 | `multi_6man` | 6-Man | PinSubmission, OverTheTopRope | `UI/Projects/ingame_HUD/2K18_6man.jsfb` |
| 9 | `multi_7man` | 7-Man | PinSubmission, OverTheTopRope | `UI/Projects/ingame_HUD/2K18_7man.jsfb` |
| 10 | `multi_8man` | 8-Man | PinSubmission, OverTheTopRope | `UI/Projects/ingame_HUD/2K18_8man.jsfb` |
| 11 | `royal_rumble` | Royal Rumble | OverTheTopRope | `2K18_royalrumble_count.jsfb`, `2K18_royalrumble_name.jsfb`, `2K18_royalrumble_PIP.jsfb`, `2k22_HUD/royal_rumble_meter.jsfb`, `RoyalRumbleMinigameTest.jsfb` |
| 12 | `elimination_chamber` | Elimination Chamber | PinSubmission | `2K18_chamber_count.jsfb`, `Props/2511_Elimination_Chamber`, `Props/6312_Elimination_Chamber2017` |
| 13 | `wargames` | WarGames | PinSubmission | `WarGames_count.jsfb`, `WarGames_Generic_Count.jsfb`, `UI/Projects/2K23_WarGames` |
| 14 | `mitb_ladder` | Money in the Bank / Ladder | GrabHangingObject | `2k22_HUD/Ladder_Minigame.jsfb`, `ingame_HUD/MITB_CashIn_Notification_Layout.jsfb` |
| 15 | `steel_cage` | Steel Cage | ClimbOutOfTheCage, ForceOutOfTheCage, PinSubmission | `cage_escape_meter.jsfb`, `cage_elimination_meter.jsfb`, `CageEscapeMinigameTest.jsfb`, `MatchCreator/DisabledSettings/EnvironmentSettings/SteelCageType.jsfb` |
| 16 | `hiac` | Hell in a Cell | PinSubmission | `MatchCreator/DisabledSettings/EnvironmentSettings/HIACType.jsfb` |
| 17 | `inferno` | Inferno | CatchOnFire | `inferno_meter.jsfb`, `Gameplay/MatchTypes/Inferno/PostProcess_Inferno.jsfb` |
| 18 | `ambulance` | Ambulance | TrapInObject | `2k22_HUD/ambulance_rules.jsfb` |
| 19 | `casket` | Casket | TrapInObject | `2k22_HUD/casket_rules.jsfb` |
| 20 | `last_man_standing` | Last Man Standing | LastManStanding, KO | `2k22_HUD/lastmanstanding_minigame.jsfb` |
| 21 | `i_quit` | I Quit | IQuit | `MatchCreator/DisabledSettings/WinConditions/IQuit.jsfb` |
| 22 | `iron_man` | Iron Man | Ironman | `2K18_ironman_time.jsfb` |
| 23 | `three_stages_of_hell` | 3 Stages of Hell | PinSubmission | `2k22_HUD/UI_3SoH_InBetweenMatchReport.jsfb` |
| 24 | `first_blood` | First Blood | FirstBlood | `MatchCreator/DisabledSettings/WinConditions/FirstBlood.jsfb` |
| 25 | `table` | Table | TableBreak | `MatchCreator/DisabledSettings/WinConditions/TableBreak.jsfb` |
| 26 | `finisher_match` | Finisher Match | FinisherMatch | `MatchCreator/DisabledSettings/WinConditions/FinisherMatch.jsfb` |
| 27 | `gauntlet` | Gauntlet | PinSubmission | `Gauntlet_Count.jsfb`, `Gauntlet_Name.jsfb`, `2k22_HUD/Gauntlet_Rules.jsfb` |
| 28 | `dumpster` | Dumpster | TrapInObject | `2k22_HUD/Dumpster_Rules.jsfb` |
| 29 | `underground` | Underground | KO | `2k22_HUD/Underground_Rules.jsfb`, `Gameplay/MatchTypes/Underground/PostProcess_Underground.jsfb`, `MatchCreator/DisabledSettings/EnvironmentSettings/UndergroundSpectators.jsfb` |
| 30 | `submission_match` | Submission | PinSubmission | `submission_meters.jsfb`, `SubmissionMinigameTest.jsfb`, `encroachment_submission_meters.jsfb` |
| 31 | `falls_count_anywhere` | Falls Count Anywhere | Falls, PinSubmission | `MatchCreator/DisabledSettings/WinConditions/Falls.jsfb`, `MatchCreator/DisabledSettings/RuleSettings/Falls.jsfb` |
| 32 | `battle_royal` | Battle Royal | OverTheTopRope | `MatchCreator/DisabledSettings/WinConditions/OverTheTopRope.jsfb` |
| 33 | `extreme_rules` | Extreme Rules | PinSubmission | `MatchCreator/DisabledSettings/RuleSettings/DQ.jsfb`, `MatchCreator/DisabledSettings/Weapons/Weapons.jsfb` |

**15 win conditions** (verbatim): `CatchOnFire`, `ClimbOutOfTheCage`, `Falls`, `FinisherMatch`, `FirstBlood`, `ForceOutOfTheCage`, `GrabHangingObject`, `IQuit`, `Ironman`, `KO`, `LastManStanding`, `OverTheTopRope`, `PinSubmission`, `TableBreak`, `TrapInObject`.

**16 rule settings** (option *names* in hand; per-type *values* are not — see §1.3): `BloodEnabled`, `DQ`, `Elimination`, `EntranceInterval`, `EntranceRunIn`, `Falls`, `MidMatchRunIn`, `PinMiniGame`, `PostMatchRunIn`, `RingCapacity`, `RingOut`, `RopeBreak`, `SubmissionMiniGame`, `TeamAdvantage`, `TimeLimit`, `VitalityRegen`.

**5 environment settings:** `DefaultFinisher`, `DefaultHealth`, `HIACType`, `SteelCageType`, `UndergroundSpectators`. Weapons setting: `MatchCreator/DisabledSettings/Weapons/Weapons.jsfb` (108 B).

**11 minigames:** pin, submission, ladder, cage_escape, royal_rumble, comeback, trading_blows, last_man_standing, quit_match, super_finisher, hotspot — each with its HUD `.jsfb` path in the registry (e.g. ladder → `UI/Projects/2k22_HUD/Ladder_Minigame.jsfb`; cage escape → `cage_escape_meter.jsfb` + `CageEscapeMinigameTest.jsfb`; Rumble → `royal_rumble_meter.jsfb` + `RoyalRumbleMinigameTest.jsfb`).

**9 online match-data files** (rule/lobby config, reusable offline): `UI/Screens/OnlineMenu/MatchData/OnlineMatchData.jsfb`, `OnlineMatchOptions.jsfb`, `OnlineMatchOptionValues.jsfb`, `FilterOnlineMatchOptions.jsfb`, `OnlineLobbyConfig.jsfb`, `OnlineRuleTypeToArenaData.jsfb`, `OnlineRuleTypeToLobbyConfig.jsfb`, `RuleTypeToDisabledOptions.jsfb`, `ControlledPartnersMatchTypes.jsfb`.

### 1.1 Universe match tables — in the files, values not yet decoded

- **IN 2K26 FILES (extracted, undecoded):** `Universe/DataTables/UniverseData.jsfb` — 238,456 B, bf02, Tier 0. This is the Universe system's missing core, including show/match-table data. It is *not* in the repo; it is in the already-extracted bf02 subset on the VM (`/data/2k/extracted/2k26-subsets/bakedfile02/`, per `bannon-2k26-show-universe-island.md` §5.1 — not re-verified from this environment, which has no VM access).
- **IN 2K26 FILES (catalogued, not extracted):** `CreateShow/` — 42 files + `ShowPresentation.jsfb`; `UI/Screens/CreateShow/CreateShow_Screens.jsfb`; `UI/Projects/CreateAShow/create_show_select_theme.jsfb`. The Create-A-Show **Match Table** (match types auto-generated + how often) is a *structure* in the editor; its frequency values live in these files / `UniverseData.jsfb`. **Do not invent frequencies.**
- **IN REPO (structure only):** `BANNON_CREATE_SHOW_2K26` mirrors all 9 Create-A-Show sections (incl. Match Table + Edit Championships and MITB) and `BANNON_2K26_MODES.html` carries the 167 Universe actions. Both on open PRs, unmerged.
- **Verdict:** Universe match tables = **IN 2K26 FILES — decode `UniverseData.jsfb` first**. Build only the Bannon-side wiring that consumes the decoded values (card generation from the decoded frequencies, sim boosts).

### 1.2 MyGM match tables — in the files, names of the 8 new types not yet in hand

- **IN 2K26 FILES (catalogued, 30 tables):** `assets/modes/wwe2k26-modes-registry.json` → `mygm.tables` (30 `.jsfb` paths): `GMModeRootTable.jsfb`, `GMMode/Booking/BookingAssetData.jsfb`, `GMMode/MatchVisualization.jsfb`, `GMMode/Params.jsfb`, `GMMode/BeltsData.jsfb`, `GMMode/Dramas/DramasModelData.jsfb` (358 KB), `GMMode/PowerCards/PowerCardModelData.jsfb` (70 KB), `GMMode/stars.jsfb` (59 KB, bf02 — Tier 0), `GMMode/DCGs/*`, plus Brands, Perks, ShakeUps, Scouting, Trades, HallOfFame, Logistics, Managers, CommissionerGoalData, AI/AIModelData, Wrestlers/*.
- Public 2K26 reporting (recorded in `bannon-2k26-show-universe-island.md` §2.3) says MyGM in 2K26 adds **10 new match rules, 8 new match types, 11 new PLEs, intergender matches, 5/6/8-way + multi-man tags**. **The names of those 8 new match types are NOT enumerated anywhere in the registry in hand** — they are inside the undecoded `GMMode/` tables (most plausibly `BookingAssetData.jsfb`, `Params.jsfb`, `MatchVisualization.jsfb`). **Do not guess them, and do not build "8 new MyGM types" from scratch** — decode those three tables and list them, then check them against the 33 above (they may overlap the 33, e.g. the 5/6/8-way entries already are `multi_5man`–`multi_8man`).
- **Verdict:** MyGM match types/rules = **IN 2K26 FILES (undecoded) — decode first**. Build only the MyGM booking UI that consumes them (Bannon has no MyGM system yet — that is a genuine build, §6, but its *match-type content* comes from the files).

### 1.3 MatchCreatorTables.jsfb — the single decode that unlocks per-type rules

- **IN 2K26 FILES (extracted on the VM, undecoded, NOT in the repo):** `bakedfile02/MatchCreator/MatchCreatorTables.jsfb` — **73,280 B**, Tier 0. Tool: the `.jsfb` walker from PR #197 (`tools/2k26-pull-tiers/jsfb-walk.js`) — the same walker that decoded 408 Island `.jsfb` files. Land as compact JSON next to `assets/data/godwithin/island/` (the Island pattern).
- Every entry in the §1 table carries the same `rules_pending` note in the registry: *"Per-type rule values (DQ, count-out, rope break, time limit, ...) live in bakedfile02/MatchCreator/MatchCreatorTables.jsfb (73,280 B) — catalogued, not extracted. Option NAMES are in hand (rule_settings below); VALUES are not."* The "catalogued, not extracted" wording is the registry's (2026-11-20); the show/universe/island plan (§5.1) records the file as fully extracted on the VM in the bf02 subset, waiting to be decoded. Either way: **no per-type value is in hand in the repo today, and no value has to be invented or built** — the file exists and the walker exists.
- **Verdict:** **IN 2K26 FILES — decode, do not build.** This one 73 KB decode replaces every "build the rule table" step for all 33 types.

## 2. Bannon's own built match types — and where they differ from 2K26

Bannon's *native* engine (before any 2K26 brick) has exactly **two** match-type entries, not 33:

| Bannon native | What it is | Source |
|---|---|---|
| `standard` | DQ / count-out on, rope break on — the default 1v1 ruleset | `BANNON_RULES.MATCH_TYPES` (~line 43049 in the engine, per `docs/ROAM_COMBAT_MIX.md`); `BANNON_2K26_SETTINGS.html` mirrors it |
| `hardcore` | Falls-count-anywhere variant: DQ / count-out / rope-break off | Same; an escalated brawl becomes a HARDCORE match because it started as a brawl (`docs/ROAM_COMBAT_MIX.md`) |

Other Bannon-native rules behaviour (engine, not 2K26): KO model — hp 0 does **not** finish a match by default (`koWin` opt-in); `BANNON_INTERFERENCE` consumes `MATCH_TYPES` for DQ (warn on 1st offence, DQ on 2nd, DQ-enforcing types only); `BANNON_WEAPONS` — 10 procedural entries (steel chair, barbwire bat, baseball bat, shovel, table, ladder, steel steps, announce desk, wood crate, cardboard box) with pickup/swing/stamina tax/break; `src/components/wwe2k/MatchCreator.tsx` lists chair / table / kendo / sledgehammer / bat as under-ring slots.

The 2K26 layer on top of that (all 33 types) is **IN REPO, not in the playable game**:

| File | What it does | Status |
|---|---|---|
| `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (9.4 KB) | Registers all 33 types + 15 win conditions + 16 rule settings + 5 env settings + 11 minigames; `applyToMatch(setup, typeId)` sets `matchType2k26` / `winConditions`; `openCreator()` menu panel listing all 33 with a Use button; extends `BANNON_RULES.MATCH_TYPES` (array or object shape) | Open PR #174 vs `muse/web-upgrade`, **unmerged**; brick is a standalone file, **not appended** to `BANNON_v150.html` — `tools/bricks-2k26/append_bricks.py` appends it for the landing agent |
| `assets/matchtypes/wwe2k26-match-types.json` (22 KB) | The §1 data the brick carries | In repo on main (see §1) |

**What the brick actually sets vs what it leaves pending** — `RULE_DEFAULTS` in the brick covers only 17 types, and only with values that follow directly from the type's own definition (no file read needed):

- `extreme_rules`: `{dq:false, weapons:true}` · `falls_count_anywhere`: `{countOut:false}` · `submission_match`: `{winBy:'submission'}` · `iron_man`: `{timed:true}` · `royal_rumble`: `{overTopRope:true, timedEntries:true}` · `battle_royal`: `{overTopRope:true}` · `last_man_standing`: `{pin:false, ko:true}` · `i_quit`: `{pin:false, quit:true}` · `inferno`: `{pin:false, catchOnFire:true}` · `ambulance` / `casket` / `dumpster`: `{pin:false, trapInObject:'…'}` · `mitb_ladder`: `{pin:false, grabHanging:true}` · `steel_cage`: `{pin:true, cageEscape:true}` · `first_blood`: `{pin:false, firstBlood:true}` · `table`: `{pin:false, tableBreak:true}` · `finisher_match`: `{pin:false, finisherOnly:true}` · `underground`: `{pin:false, ko:true, ropeBreak:false}`.
- Everything else gets `setup.rulesPending2k26 = 'Per-type rule values pending MatchCreatorTables.jsfb extraction'` — i.e. the brick *already knows* it must not invent values. That pending flag clears the moment §1.3 is decoded; it is not a build job.

**Where Bannon differs from 2K26 (the real gaps, not the list):**

1. **Live play is 1v1 only.** `BANNON_UNIVERSE.playMatch` → `MATCH_SETUP` + `startFight` plays match 1 live as singles. Tag / triple threat / fatal 4-way / 5–8-man / Rumble / Chamber / WarGames **exist as card types and simulate** (`simMatch`/`applyResult` — records, momentum, title changes land in the Universe) but do not play live. This is the single biggest Bannon-vs-2K26 difference, and it is a **BUILD ONLY** gap (§6.1) — no 2K26 file contains Bannon's live multi-man engine.
2. **Win-condition enforcement is partial.** Pin/submission, KO (opt-in), DQ, count-out, rope break exist in the engine. `GrabHangingObject` (ladder/MITB), `ClimbOutOfTheCage` / `ForceOutOfTheCage`, `TrapInObject` (ambulance/casket/dumpster), `TableBreak`, `FirstBlood`, `CatchOnFire`, `IQuit`, `Ironman` (timed scoring), `LastManStanding` (10-count), `OverTheTopRope` elimination are **names in the brick only** — no live win-check implements them yet. The *rules* for them are in the files (§1.3); the *live checks* are a **BUILD ONLY** job (§6.2) that consumes the decoded values.
3. **Minigames are names, not systems.** The brick lists 11 minigames; Bannon's engine has pin/submission meters of its own, but ladder / cage-escape / Rumble / comeback / trading-blows / LMS / quit / super-finisher / hotspot minigames have no Bannon implementation. Their HUD layouts are in the files (registry paths in §1); the Bannon-side minigame implementations are **BUILD ONLY** (§6.2), built to match the 2K26 layouts, not invented freely.
4. **No Bannon-original match type exists beyond standard/hardcore.** Nothing in the repo invents a 34th type. Do not invent one — if the owner wants a Bannon-only type (e.g. a book-grounded stipulation), that is an owner decision, not a gap to fill silently.

## 3. Money in the Bank — ladder, briefcase, cash-in

### 3.1 What is IN THE 2K26 FILES (extract/decode — do not build)

| Piece | File(s) | Status |
|---|---|---|
| Ladder match type | `mitb_ladder`, win `GrabHangingObject`; `UI/Projects/2k22_HUD/Ladder_Minigame.jsfb` | In repo registry (§1 #14); HUD file catalogued, not extracted |
| Briefcase designer (Create-A-MITB) | `MITB/MITB_PresetBriefcaseThumbnails.jsfb` (**112 B**), `MITB/MrMoneySettings.jsfb` (**84 B**), bf01; `UI/Screens/CAMITB/CAMITB_Screens.jsfb`; state machines `StateMachine/UI/CAMITB/26/MITBModeUIMachine.jsfb` + `StateMachine/UI/CAMITB/CAMITBThumbnailManager.jsfb`; 6 UI paths | Catalogued in `assets/creation/wwe2k26-creation-suite-extended.json` → `create_mitb` ("wired (editor shell)" in `docs/2K26-EVERYTHING-SWEEP.md` §3.2). The two data files are **tiny (112 B + 84 B)** — decode them first; they are almost certainly preset/thumbnail + Mr Money settings, not a rules engine. Values not in hand yet. |
| Cash-in notification + Universe briefcase UI | `UI/Projects/ingame_HUD/MITB_CashIn_Notification_Layout.jsfb`; `UI/Projects/2K22_UNIVERSE/universe_briefcase.jsfb` | Catalogued, not extracted |
| Cash-in story actions | Universe `UNI_Action_0146_Cash-In`, `UNI_Action_0147_Cash-In`, `UNI_Action_0148_Cash-In` (in the 167-action list, `assets/modes/wwe2k26-modes-registry.json`) | In repo; action *contents* inside unextracted `.jsfb` |
| Per-show MITB slots | Create-A-Show "Edit Championships and MITB": up to **8 championships** and **2 MITB briefcases** per show | Structure in repo (`BANNON_CREATE_SHOW_2K26`); values in `UniverseData.jsfb` (§1.1) |
| MITB in the Island | Money in the Bank Event Tower (Dominik Mysterio, Season 3) | Public-guide fact only; **no source file in hand** — do not treat as file-grounded |
| Championship registry MITB block | `assets/creation/wwe2k26-championship-registry.json` carries an MITB block alongside the 99 belts / 12 logo groups | In repo; belt display names still blocked on the encrypted `.sdb` |

### 3.2 What is IN BANNON already

| Piece | File / place | Status |
|---|---|---|
| Ladder as a weapon/prop | `BANNON_WEAPONS` ladder entry (procedural); ladder is a climbable prop in the weapon system | In engine; **no climb-to-grab win check** |
| MITB ladder rule default | Brick `RULE_DEFAULTS.mitb_ladder = {pin:false, grabHanging:true}` | PR #174 brick, unmerged |
| MITB entrance flavour | `src/components/wwe2k/EntranceEditor.tsx`: `mitb-briefcase` "Briefcase Held High" and `mitb-cashin` "Cash-In Sprint" entrance poses | In repo (React); flavour only — **no cash-in logic, no briefcase object, no holder state** |
| MITB in shows | `BANNON_CREATE_SHOW_2K26` "Edit Championships and MITB" section (up to 2 briefcases per show) | Open PR, unmerged; structure only |

### 3.3 What is MISSING — and which half is extract vs build

| Missing piece | Verdict | Step |
|---|---|---|
| Per-type ladder/MITB rule values (DQ? count-out? how many entrants? entry interval?) | **IN 2K26 FILES** | Decode `MatchCreatorTables.jsfb` (§1.3) + the two tiny MITB files (112 B + 84 B). Do not set these values by guessing. |
| Cash-in trigger/eligibility values (when can a holder cash in? on whom? which titles?) | **IN 2K26 FILES** (values) | Decode `UniverseData.jsfb` + `UNI_Action_0146–0148` contents. The 2K26 rule is "improved MITB cash-ins" in Universe (2K26 feature list) — read it, don't re-derive it. |
| Briefcase holder persistence in Bannon's Universe (who holds which case, expiry, vacated on loss) | **BUILD ONLY** | Bannon-original state in `BANNON_UNIVERSE` — 2K26 keeps this in save data, there is no portable file to pull. Build it *after* the decode above, using the decoded eligibility values. One field set: `holder`, `briefcaseId` (men's/women's), `wonShow`, `cashedIn`. |
| Cash-in flow in a live/simmed match (interrupt after a match, champion weakened state, title change on success, failed cash-in keeps the case or loses it per decoded rule) | **BUILD ONLY** (logic) / **IN 2K26 FILES** (rules) | Build the flow in `BANNON_UNIVERSE` (sim path first — sim already handles title changes via `applyResult`; live path waits on multi-man/live-match work). The notification layout comes from `MITB_CashIn_Notification_Layout.jsfb` — extract, don't redesign. |
| Ladder climb + grab-the-briefcase win check in a live match | **BUILD ONLY** | Live-engine mechanic: ladder placement, climb, `GrabHangingObject` win check, ladder minigame (match the `Ladder_Minigame.jsfb` layout). No 2K26 file contains Bannon's implementation. |
| Briefcase 3D object / MITB ladder-match arena dressing | **IN 2K26 FILES** (geometry) / **BUILD ONLY** (wiring) | Briefcase + ladder meshes live in the 2K26 prop/model files (unextracted CAKs); the Bannon-side prop + carry/held-high pose wiring is a build. Re-skin to Bannon canon (no WWE logos on the case). |

**MITB build step (ordered, extract-first):** (1) decode `MatchCreatorTables.jsfb` + `MITB_PresetBriefcaseThumbnails.jsfb` + `MrMoneySettings.jsfb` + `UniverseData.jsfb`; (2) merge PR #174 so `mitb_ladder` + `grabHanging` are live in the brick; (3) add holder state + cash-in flow to `BANNON_UNIVERSE` (sim first); (4) add the live ladder-climb/grab win check once multi-man live play exists (§6.1) — a MITB ladder match is a multi-man match, so it cannot play live before that.

## 4. Hell in a Cell — structure, geometry, rules

### 4.1 What is IN THE 2K26 FILES (extract/decode — do not build)

| Piece | File(s) | Status |
|---|---|---|
| HIAC match type + win | `hiac`, PinSubmission; env setting `HIACType` — `MatchCreator/DisabledSettings/EnvironmentSettings/HIACType.jsfb` | In repo registry (§1 #16). **Note the gap in the files themselves:** unlike Steel Cage, HIAC has **no HUD/minigame file** in the registry (no cage-escape meter, no cell-specific minigame) — its win is plain pin/submission inside the cell. Do not invent a HIAC minigame. |
| HIAC rule values (cell type variants — the `HIACType` setting implies more than one cell variant) | Inside `MatchCreatorTables.jsfb` (§1.3) | **IN 2K26 FILES, undecoded** — decode before deciding how many cell variants Bannon offers. |
| HIAC 2009 arena + cell geometry | `~/workspace/bannon-mods/hell-in-a-cell-2009.zip` — **VERIFIED, 72 MB** (this run: Zip archive, 2 files): `RedWolf_5_HIAC09.cak` **75,634,723 B** + `RedWolf_5_HIAC09.arenaprofile` 509 B (profile 905, `PPV`, `ATTITUDE ERA SCRATCH LOGO`, announcer MIKE ROME) | In hand on disk, **unextracted**. The `.cak` holds the 2009 cell/arena geometry; extract via the CAK lane (CAK Foundry / sourcing lane) → YOBJ → GLB, then re-skin to Bannon canon. Do **not** model a cell from scratch while this `.cak` sits unextracted. |
| Other HIAC mods (catalogue, not in hand) | PWM "Matches" (18 mods): `HIAC DEATHMATCH 2K24`, `CLASSIC STEEL CAGE MOD V2`, `Punjabi Prison 2K25` (bamboo cage, `.mcd` + `.mtls` + `.dds`) | Not pulled; Punjabi Prison is the closest thing to a second cage geometry if the 2009 `.cak` proves unusable. Do not buy or bypass a paywall for any of them. |

### 4.2 What is IN BANNON already

- **Nothing structural.** Repo code search for HIAC / Hell in a Cell returns only `assets/matchtypes/wwe2k26-match-types.json` and `tools/2k26-everything-sweep/build_payloads.py` — i.e. the registry entry and the sweep builder. No cell GLB, no cell collider, no cell arena JSON, no climb/fall logic, no HIAC arena preset.
- The brick registers the type name + win condition only (`hiac` has **no** `RULE_DEFAULTS` entry — correctly, since its values are in `MatchCreatorTables.jsfb`).

### 4.3 What is MISSING — extract vs build

| Missing piece | Verdict | Step |
|---|---|---|
| Cell dimensions, panel layout, door, roof (the geometry itself) | **IN 2K26 FILES / MOD IN HAND** | Extract `RedWolf_5_HIAC09.cak` → GLB. Cell height/diameter, mesh-panel size, roof construction are **inside that `.cak`** (and the 2K26 CAK props) — not published numbers, do not quote or model from memory. If the `.cak` extraction fails, fall back to Punjabi Prison (pull, free) or the 2K26 CAK props — still extraction, not a from-scratch model. |
| Cell type variants (`HIACType` values) | **IN 2K26 FILES** | Decode `MatchCreatorTables.jsfb` + `HIACType.jsfb`. |
| Cell as a Bannon arena prop: Rapier enclosure collider, climb-the-cell, fight-on-top, fall-through-roof, door interaction, pin-inside-cell win check | **BUILD ONLY** | Build the collider + climb/fall wiring on top of the extracted geometry, in the arena creator (structure, not a ring-kit GLB — same rule as the ring steps: arena part, freely placeable). This is the genuine HIAC build job, and it starts *after* the geometry lands. |
| Bannon-canon HIAC (no WWE branding) | **BUILD ONLY** (reskin) | Owner branding rule: re-skin the 2009 Attitude Era cell/arena to Bannon canon (OTTR books universe). The geometry is pulled; the branding is built. Proposed home: OCTAGON's "NO ESCAPE" identity fits a cell event, but that assignment is **not** owner-confirmed — do not assign HIAC to a brand without the owner. |

## 5. Elimination Chamber — structure, geometry, rules

### 5.1 What is IN THE 2K26 FILES (extract/decode — do not build)

| Piece | File(s) | Status |
|---|---|---|
| Chamber match type + win | `elimination_chamber`, PinSubmission; `UI/Projects/ingame_HUD/2K18_chamber_count.jsfb` (pod/entry countdown HUD) | In repo registry (§1 #12) |
| Chamber props (geometry source) | `Props/2511_Elimination_Chamber`, `Props/6312_Elimination_Chamber2017` | Catalogued in the registry; the prop `.mcd` + `.hkt` (Havok collision, reference for the Rapier collider) live in the unextracted CAKs. **Extract, do not remodel.** |
| Chamber 2026 arena | `ELIMINATION CHAMBER 2026_byRev.arenaprofile` (566 B, profile 183, `PPV`, `NORMAL`, announcer ALICIA TAYLOR) inside `~/workspace/bannon-mods/arenas-free-pack-1-rev.zip` (509 MB, verified) — `Rev_Free_Pack_2026.cak` **532,799,912 B** in the same archive; also 1 `.propmaps` (`Rev_0501_Amblance.propmaps`) | In hand on disk, **unextracted**. The `.arenaprofile` is already in the 37-profile registry (`assets/reference/wwe2k26/arenas/arenaprofiles-2k26.json`); the `.cak` holds the arena + chamber geometry. Extract via the CAK lane → YOBJ → GLB. |
| Chamber entry-interval rule | Rule setting `EntranceInterval` (in the 16, §1) — the timed pod-release interval | **IN 2K26 FILES**: value inside `MatchCreatorTables.jsfb` (§1.3). Do not pick an interval by feel. |
| Chamber 2022 arena (not in hand) | `NIGHT OF CHAMPIONS 2023 + ELIMINATION CHAMBER 2022` (TheRedWolf, Drive file `1QvhHmB2PlE4qPRvgNkHxP1nzbMJ1YXZl`, 197 dl) | Catalogued in the mods plan §2.3; pullable next from Drive (free file, same method as §2.1). Not in hand today. |
| OG Elimination Chamber mod | `~/workspace/bannon-mods/og-elimination-chamber-fixed.zip` — **1.7 KB HTML, Drive 404, confirmed dead** (verified this run: `Error 404 (Not Found)`, Google error page) | **DEAD — do not re-attempt.** Recorded in the mods plan §6 as dead in the 2026-11-19 hunt too. The Rev pack + Props 2511/6312 are the live sources instead. |
| Chamber all-arenas 2K22 (PWM catalogue) | PWM "Matches": `Elimination Chamber all arenas 2K22` | Not pulled, not in hand. Only if the Rev `.cak` + props prove insufficient. |

### 5.2 What is IN BANNON already

- Registry + brick entry only (`elimination_chamber`, PinSubmission, no `RULE_DEFAULTS` entry — correctly pending the decode).
- The Chamber 2026 `.arenaprofile` as a Bannon arena preset (via the 37-profile registry + `BANNON_CREATE_ARENA_2K26` brick) — profile data only, no chamber geometry wired.
- **No chamber GLB, no pod geometry, no pod doors, no timed-entry logic, no chamber collider in the repo.** Repo search confirms: Chamber appears only in the match-types registry + sweep builder.
- Owner-open decision (not a fact): the show/universe/island plan floated Chamber → OCTAGON as a variant, and the ring-types file notes OCTAGON's identity *is* the eight-sided shape. **Neither is owner-confirmed.** Do not present "Chamber belongs to OCTAGON" as canon.

### 5.3 What is MISSING — extract vs build

| Missing piece | Verdict | Step |
|---|---|---|
| Chamber structure geometry (enclosure, 4 pods, pod glass/doors, chamber floor) | **IN 2K26 FILES / MOD IN HAND** | Extract Props 2511 + 6312 from the CAKs and/or `Rev_Free_Pack_2026.cak` → GLB. The 2017 prop (6312) vs the base prop (2511) gives two chamber generations to compare — extract both, keep the one that matches the 2026 arena. |
| Pod entry timing, pod break-out rule, elimination order | **IN 2K26 FILES** | Decode `MatchCreatorTables.jsfb` (`EntranceInterval` value) + `2K18_chamber_count.jsfb` (HUD/countdown). |
| Chamber as a Bannon arena structure: Rapier enclosure collider, pod doors that open on the interval, pod break-out, 6-man live play inside the enclosure | **BUILD ONLY** | Build the collider + pod state machine + timed-entry wiring on the extracted geometry. This is the genuine Chamber build job. It **depends on §6.1 (live multi-man)** — a Chamber match is a 6-man match, and Bannon plays only 1v1 live today. Sim path first (Chamber sims through `simMatch` with pin/submission eliminations), live path after multi-man lands. |
| Bannon-canon Chamber (no WWE branding) | **BUILD ONLY** (reskin) | Re-skin the Rev 2026 arena to Bannon canon, same pipeline as the branded-rings rebrand (97/340 images done, rate-limited — see `bannon-branded-rings-rebrand.md`). |

### 5.4 TLC — the adjacent file in hand (for the ladder/MITB context)

`~/workspace/bannon-mods/tlc-2009-ses.zip` — **VERIFIED, 121 MB, RAR5** (this run): `TLC2009_SEs.cak` **148,970,023 B** + `TLC 2009_888.arenaprofile` 550 B (profile 888, `PPV`, `LARGE VENUE`, `ATTITUDE ERA SCRATCH LOGO`) + `TLC2009.propsprofile` 2,726 B. The `.propsprofile` already lists placed props with coordinates (e.g. `PROP,4,…15010`, `PROP,11,…15001` — table/ladder/chair-class props), i.e. **placement data is in hand before any extraction**. TLC itself is a `mitb_ladder`-adjacent structure (tables + ladders + chairs as the win path is `GrabHangingObject` for the ladder variant; the TLC match in 2K26 is a ladder-match variant, not a separate type in the 33). Verdict: **IN 2K26 FILES / MOD IN HAND — extract the `.cak`, reuse the `.propsprofile` placements**; build only the live ladder-climb/grab check (§3.3) and the table-break win check (already a named win condition, `TableBreak`).

## 6. BUILD ONLY — the complete list of things genuinely NOT in the 2K26 files

Nothing else in this file belongs here. If an item is not on this list, its source is a file in hand (§§1, 3–5) and the job is extract/decode/merge.

| # | Build-only item | Why it is not in the files | Build step |
|---|---|---|---|
| 6.1 | **Live multi-man match engine** (tag, triple threat, fatal 4-way, 5–8-man, Rumble timed entries, Chamber pods, WarGames two-ring) | 2K26's files hold match *definitions, HUD layouts and rule values* — not Bannon's engine code. Bannon plays 1v1 live only. | Extend `startFight`/`MATCH_SETUP` past 1v1: N fighters, tag/hot-tag, timed entries (`EntranceInterval` from the decode), over-the-top-rope elimination, pod state. Sim first for each type (already sims), live second, proved on phone. This unblocks live Chamber, Rumble, MITB ladder and WarGames alike. |
| 6.2 | **Live win-condition checks** for `GrabHangingObject`, `ClimbOutOfTheCage` / `ForceOutOfTheCage`, `TrapInObject`, `TableBreak`, `FirstBlood`, `CatchOnFire`, `IQuit`, `Ironman` scoring, `LastManStanding` 10-count, `OverTheTopRope` elimination | The *names and rule values* are in the files; a Bannon live check implementing each one is not. | One check per win condition, wired to `applyToMatch`'s `winConditions`, using the decoded per-type values from §1.3. Ladder minigame / cage-escape / Rumble meters follow the 2K26 HUD layouts in the registry — match them, don't redesign. |
| 6.3 | **Cage / cell / chamber colliders + interaction wiring** (Rapier enclosure, climb, fight-on-top, fall-through, pod doors, ladder climb) | Geometry is in the `.cak`/props (§§4–5); the Bannon-side collider and interaction code is not. | Build on the extracted GLBs: Rapier collider from the `.hkt` reference shapes, climb/fall/pod-door state machines. Arena-part placement (freely moveable, per the steps precedent) — not a ring-kit GLB. |
| 6.4 | **MITB cash-in state + flow in `BANNON_UNIVERSE`** (holder, briefcase slots, trigger, title change) | 2K26 keeps holder state in save data; no portable holder file exists to pull. The *rules* are in the files (§3.1); the *state* is Bannon's to build. | Add holder state + cash-in flow (sim first, live after §6.1), using decoded eligibility values. |
| 6.5 | **Bannon-canon reskins + Bannon-only presentation** (no WWE/AAA/IMPACT branding on any ring, case, cell or chamber; Bannon show/brand dressing; Bannon-original rules like hardcore escalation / KO opt-in) | Branding and canon are Bannon's by definition — no 2K26 file contains them. | Existing reskin pipeline (`src/data/arena_reskin.ts`, `ReskinPlan` + `LogoSwap`); extend to the cell/chamber/case. Owner branding rule stands: no WWE branding stays on a ring in Bannon. |
| — | *Explicitly NOT build-only:* the 33 type list, all per-type rule values, Universe/MyGM match tables, MITB briefcase settings, HIACType/SteelCageType variants, chamber/HIAC/TLC geometry, ladder/cage/Rumble HUD layouts | All in the files or in hand on disk (see §§1, 3–5) | Extract/decode/merge per the steps given there. **Do not build these from scratch.** |

## 7. Re-prioritised work order (extract-first)

1. **Decode Tier 0** (cheapest unlock in the program, ~1.1 MB total): `MatchCreatorTables.jsfb` (73,280 B) + `UniverseData.jsfb` (238,456 B) + `GMMode/stars.jsfb` (59 KB) with `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197). Land as compact JSON next to `assets/data/godwithin/island/`. This clears the `rulesPending2k26` flag on all 33 types, names the 8 MyGM types (or confirms they overlap the 33), and supplies Universe match-table frequencies + MITB cash-in values.
2. **Decode the tiny MITB files:** `MITB/MITB_PresetBriefcaseThumbnails.jsfb` (112 B) + `MITB/MrMoneySettings.jsfb` (84 B), bf01 — same walker, minutes of work.
3. **Extract the three `.cak` files already on disk:** `Rev_Free_Pack_2026.cak` (532,799,912 B — Chamber 2026 arena), `RedWolf_5_HIAC09.cak` (75,634,723 B — HIAC 2009 cell/arena), `TLC2009_SEs.cak` (148,970,023 B — TLC 2009). CAK extraction → YOBJ → GLB, then Bannon arena JSON + re-skin. Do **not** commit raw `.cak` files to the repo — extract on the VM, commit converted GLB + JSON only (mods-plan rule). Props 2511/6312 come out of the same CAK lane.
4. **Merge PR #174** (the 33-type brick + registries). Merging what already exists is worth more than any new extraction; after steps 1–2 the brick's pending flag clears with a data update, not a rebuild.
5. **Build only §6, in order:** 6.1 live multi-man → 6.2 win checks (ladder-grab and cage-escape first, they serve MITB + Steel Cage + Chamber) → 6.3 colliders on the extracted geometry → 6.4 MITB cash-in state/flow → 6.5 reskins as each structure lands.
6. **Do not re-attempt** the OG Elimination Chamber mod (Drive 404, dead twice) or buy/bypass a paywall for any cage/chamber mod — the Rev pack + props + HIAC/TLC `.cak` files already in hand cover the geometry. PWM catalogue items (`HIAC DEATHMATCH 2K24`, `CLASSIC STEEL CAGE MOD V2`, `Punjabi Prison 2K25`, `Elimination Chamber all arenas 2K22`) are fallbacks only if step 3 fails, and only via their free public routes.

## 8. Gaps / owner decisions (do not guess)

1. MyGM's 8 new match types — names inside undecoded `GMMode/` tables; list them after step 7.1, do not guess.
2. Chamber → OCTAGON assignment — proposed only, not owner-confirmed. Same for HIAC → any brand.
3. `HIACType` variants — how many cell variants 2K26 defines; read from the §1.3 decode, do not assume one cell.
4. Per-type values for all 33 — one decode away (§1.3); any number quoted before that decode is invented.
5. The Island MITB Event Tower — public-guide fact only, no source file; do not wire it as file-grounded content.
6. Bannon-original match types beyond standard/hardcore — none identified; owner call if wanted.

## Sources

- `assets/matchtypes/wwe2k26-match-types.json` (repo, main) — the 33 types, 15 win conditions, 16 rule settings, 5 env settings, 11 minigames, 9 online files. Read in full this run.
- `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (repo, main) — the 33-type brick, `RULE_DEFAULTS` (17 types), `applyToMatch`, creator panel. Read in full this run.
- `assets/modes/wwe2k26-modes-registry.json` (repo, main) — Universe 167 actions (incl. `UNI_Action_0146–0148` Cash-In), MyGM 30 tables. Read (Universe + MyGM sections) this run.
- `assets/creation/wwe2k26-creation-suite-extended.json` (repo, main) — `create_mitb`: `MITB/` 2 files, `CAMITB_Screens.jsfb`, 2 state machines. Read (MITB section) this run.
- `assets/creation/wwe2k26-championship-registry.json` (repo, main) — 99 belts + MITB block (partial read this run; belt display names blocked on encrypted `.sdb`).
- Repo code search (`repo:mhvnsnt/Bannon`): HIAC/Chamber appear only in the match-types registry + `tools/2k26-everything-sweep/build_payloads.py`; MITB in Bannon appears only as entrance poses (`src/components/wwe2k/EntranceEditor.tsx`: `mitb-briefcase`, `mitb-cashin`) + the registry/brick; `BANNON_RULES.MATCH_TYPES` native standard/hardcore per `docs/ROAM_COMBAT_MIX.md`.
- `bannon-2k26-show-universe-island.md` §§1.2, 2.2–2.3, 3.1–3.2, 5.1 — Tier 0 file list + sizes + VM extraction state; Create-A-Show 9 sections; MyGM "8 new match types / 10 new rules" (public reporting, names not in hand).
- `bannon-2k26-mods-pull-in.md` §§0, 2.1, 6, 9 — Rev Free Pack, HIAC 2009, TLC 2009, OG Chamber dead, PWM Matches catalogue.
- Local verification this run (`~/workspace/bannon-mods/`): `hell-in-a-cell-2009.zip` Zip, 2 files, `RedWolf_5_HIAC09.cak` 75,634,723 B + `.arenaprofile` 509 B; `tlc-2009-ses.zip` RAR5, 3 files, `TLC2009_SEs.cak` 148,970,023 B + `.arenaprofile` 550 B + `.propsprofile` 2,726 B (PROP rows read); `arenas-free-pack-1-rev.zip` 509 MB, 22 files, `ELIMINATION CHAMBER 2026_byRev.arenaprofile` 566 B + `Rev_Free_Pack_2026.cak` 532,799,912 B (profile text read); `og-elimination-chamber-fixed.zip` 1.7 KB HTML, Google `Error 404 (Not Found)` — dead, do not re-attempt.
- Caveat: the VM bf02 extraction state (`/data/2k/extracted/2k26-subsets/bakedfile02/`) is taken from `bannon-2k26-show-universe-island.md` §5.1 and was **not** re-verified from this environment (no VM access here). If the VM path has moved, step 7.1 starts by re-listing bf02.
