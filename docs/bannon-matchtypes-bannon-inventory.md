# Bannon — Match Types Inventory (every type laid out anywhere, not yet fully built)

- Date: 2026-11-22. Repo: `mhvnsnt/Bannon` (private), head `eb352e4` (PR #357 era; PR #174 closed/merged 2026-11-21).
- Method: read-only GitHub (`assets/matchtypes/wwe2k26-match-types.json`, `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html`, `docs/2K26-EVERYTHING-SWEEP.md`, `docs/ROAM_COMBAT_MIX.md`, `docs/bannonengine2_integration.md`, code search) + local workspace lanes `bannon-weapons-cages-matchtypes-menus.md` (+ `…-part-matchtypes.md`), `bannon-2k26-show-universe-island.md`, `bannon-2k26-mods-pull-in.md`, `bannon-ottr-promotions-arenas.md`, `bannon-systems-physics-mechanics.md`, `bannon-study-unreleased-games.md`, `bannon-2k26-to-100-percent.md`.
- Owner direction, 2026-11-22: add **even more** match types — all the other match types laid out for this game throughout all the files that haven't been fully built or completed yet. This file does that: §1 is the 33 2K26 types, §2 is Bannon's own native types, §3 is every *additional* named type/variant found anywhere else (mods catalogue, OTTR books, Island/MyGM/MyFACTION/Tournament, other-games study), §4 is formats/events that are not single match types, §5 is the win-condition / minigame layer that gates all of them.
- **Do not invent:** a type listed as "implied only" is only implied in the source named; MyGM's 8 new types are counted as 8 *unnamed* entries — their names are inside undecoded `GMMode/` tables and are not guessed here. No "Street Fight" type was found in any file searched — see §6.
- Status labels used throughout:
  - **LIVE** — plays live in the engine the owner plays (`BANNON_v150.html` / `startFight`).
  - **SIM-ONLY** — exists as a card type and resolves through `simMatch`/`applyResult` (records, momentum, title changes), does not play live.
  - **DEFINITION-ONLY** — name + win condition (+ at most a definition-derived default) registered in the JSON registry and/or the `BANNON_2K26_MATCHTYPES` brick; per-type rule *values* missing; brick file merged but **not appended** to the playable engine (see §0).
  - **PARTIAL (native law only)** — a real rule exists in the C++ native layer (`native/include/…`) as reference law, not wired into the JS live match.
  - **NOT STARTED** — named in a catalogue / book / study doc only; no Bannon definition, no brick entry, no geometry wired.
  - **UNKNOWN (unnamed)** — known to exist, name not in hand.

## 0. The status that applies to almost everything — read first

- **PR #174 is closed/merged** (`bannon-2k26-to-100-percent.md` §0.1: "#174 … closed | True, 2026-11-21T18:24:59Z"; all five merge-gap PRs #169/#170/#174/#178/#188 merged). The 33-type brick therefore exists as a file on the branch (`tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html`, 9.4 KB, verified readable this run) — **but the append is the gap**: "bricks land as files under `tools/bricks-2k26/`; engine append is a follow-up via `append_bricks.py`. Until the append runs, the deploy-tree check passes, and `phone_play` proves it on the hosted build, the owner plays a build without these bricks" (`bannon-2k26-to-100-percent.md` §0.1). So every 2K26 type below is **DEFINITION-ONLY, merged-as-file, not live** — except Singles, which is live through Bannon's native `standard`.
- **Live play is 1v1 only.** `BANNON_UNIVERSE.playMatch` → `MATCH_SETUP` + `startFight` plays match 1 live as singles. Tag / triple threat / fatal 4-way / 5–8-man / Rumble / Chamber / WarGames exist as card types and simulate, but do not play live (`bannon-weapons-cages-matchtypes-menus-part-matchtypes.md` §2).
- **Per-type rule values for ALL 33 are missing in the repo.** They live in `bakedfile02/MatchCreator/MatchCreatorTables.jsfb` (73,280 B, Tier 0, extracted on the VM, undecoded). The brick sets only definition-derived defaults for 17 types (`RULE_DEFAULTS`, see §1) and marks everything else `rulesPending2k26`. No value is invented here.
- **The single shared blocker for §1:** decode `MatchCreatorTables.jsfb` (walker `tools/2k26-pull-tiers/jsfb-walk.js`, PR #197) → land compact JSON → run `append_bricks.py` + deploy-tree check + `phone_play` → build live multi-man engine → build one live win check per win condition (§5). That sequence completes the 33; nothing in §1 needs a from-scratch rebuild of its *definition*.

## Counts by status (summary)

| Bucket | Count |
|---|---|
| §1 — 2K26 types, total | **33** |
| §1 — LIVE (Singles, via native `standard`) | **1** |
| §1 — DEFINITION-ONLY + SIM-ONLY (not live, rule values pending) | **32** |
| §1 — of the 32, with a definition-derived `RULE_DEFAULTS` entry in the brick | **17** |
| §1 — of the 32, with no default at all (`rulesPending2k26` only) | **15** |
| §2 — Bannon native types | **2** (`standard`, `hardcore`) — `standard` ≈ Singles; `hardcore` ≈ a Falls-Count-Anywhere variant |
| §3 — Additional named types/variants found outside the 33 | **22 named** + **8 unnamed MyGM types** = **30** (A1–A4 = 4, B1–B8 = 8, C1 + C10–C14 = 6 named + 8 unnamed, D1–D4 = 4) |
| §3 — of those 30, NOT STARTED (no Bannon definition) | **30** (all of them; C14 Intergender is a rule toggle, not a type, but is still not started) |
| §4 — Formats / book events (not single match types) | **6** (Tournament + 5 OTTR book events) — all NOT STARTED as playable formats |
| **Total distinct type entries inventoried (§1 + §2 + §3)** | **65** (33 + 2 + 30; overlaps flagged per row, e.g. `standard`≈Singles, Dumpster-mod ≈ Dumpster in §1, WECCL Ladder ≈ MITB Ladder) |
| **Total not fully built/completed** | **63 of 65** (everything except `standard`/Singles and `hardcore`) |
| §5 — Win conditions (15) with a live JS win check | **~4 partial** (Pin/Submission, KO opt-in, DQ, count-out, rope break exist; the other 11 are names only — see §5) |
| §5 — Minigames (11) implemented in Bannon | **2 partial** (pin/submission meters of Bannon's own); 9 names only |

---

## 1. The 33 WWE 2K26 match types (exact, from the files)

Source for every row: `assets/matchtypes/wwe2k26-match-types.json` (22 KB, generated 2026-11-20, `bannon-2k26-everything/sweep`; "Derived from CAK catalogs (6 of 14 CAKs extracted: 00/01/02/03/50/52), the clip-link lane catalogs (PR #169), the UI catalog (PR #170), the CAW catalog, and the models index. No .jsfb binary was parsed here"), carried by `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (PR #174, merged-as-file, not appended). Win conditions verbatim from the JSON. "Default" = the brick's `RULE_DEFAULTS` entry, if any — the only per-type values in hand anywhere.

| # | id / Name | Win condition(s) | Evidence file(s) in registry | Brick default | Status | What is missing to complete it |
|---|---|---|---|---|---|---|
| 1 | `singles` — Singles | PinSubmission | `UI/Projects/ingame_HUD/2K18_1on1.jsfb` | — (native `standard` covers it) | **LIVE** (via native `standard`: DQ/count-out on, rope break on) | 2K26 per-type rule values (decode `MatchCreatorTables.jsfb`); otherwise complete as a live type |
| 2 | `tag_2v2` — Tag Team | PinSubmission | `UI/Projects/ingame_HUD/2K18_2on2.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live multi-man engine (tag/hot-tag, partner AI, tag rope); per-type rule values |
| 3 | `tag_3v3` — 6-Man Tag | PinSubmission | `UI/Projects/ingame_HUD/2K18_3on3.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live multi-man engine (3v3 tags); per-type rule values |
| 4 | `tag_2v3` — Handicap Tag 2v3 | PinSubmission | `UI/Projects/ingame_HUD/2K18_2on3.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live multi-man engine (uneven teams); per-type rule values |
| 5 | `triple_threat` — Triple Threat | PinSubmission | `UI/Projects/ingame_HUD/2K18_3threat.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live 3-way engine (no tags, first pin wins); per-type rule values |
| 6 | `fatal_4way` — Fatal 4-Way | PinSubmission | `UI/Projects/ingame_HUD/2K18_4way.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live 4-way engine; per-type rule values |
| 7 | `multi_5man` — 5-Man | PinSubmission, OverTheTopRope | `UI/Projects/ingame_HUD/2K18_5man.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live 5-man engine + OverTheTopRope elimination check; per-type rule values |
| 8 | `multi_6man` — 6-Man | PinSubmission, OverTheTopRope | `UI/Projects/ingame_HUD/2K18_6man.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live 6-man engine + OverTheTopRope check; per-type rule values |
| 9 | `multi_7man` — 7-Man | PinSubmission, OverTheTopRope | `UI/Projects/ingame_HUD/2K18_7man.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live 7-man engine + OverTheTopRope check; per-type rule values |
| 10 | `multi_8man` — 8-Man | PinSubmission, OverTheTopRope | `UI/Projects/ingame_HUD/2K18_8man.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Live 8-man engine + OverTheTopRope check; per-type rule values |
| 11 | `royal_rumble` — Royal Rumble | OverTheTopRope | `2K18_royalrumble_count.jsfb`, `2K18_royalrumble_name.jsfb`, `2K18_royalrumble_PIP.jsfb`, `2k22_HUD/royal_rumble_meter.jsfb`, `RoyalRumbleMinigameTest.jsfb` | `{overTopRope:true, timedEntries:true}` | DEFINITION-ONLY + SIM-ONLY | Live timed-entry engine (`EntranceInterval` value from decode), OverTheTopRope elimination, Rumble meter/minigame; per-type rule values |
| 12 | `elimination_chamber` — Elimination Chamber | PinSubmission | `2K18_chamber_count.jsfb`, Props `2511_Elimination_Chamber`, `6312_Elimination_Chamber2017` | none | DEFINITION-ONLY + SIM-ONLY | Chamber geometry extraction (Rev Free Pack `.cak` 532,799,912 B in hand, unextracted; Props 2511/6312 in unextracted CAKs) → GLB; pod doors + timed-entry state machine + Rapier enclosure collider; live 6-man engine; per-type rule values. OG Chamber mod is dead (Drive 404) — do not re-attempt. Chamber→OCTAGON brand assignment is proposed only, not owner-confirmed |
| 13 | `wargames` — WarGames | PinSubmission | `WarGames_count.jsfb`, `WarGames_Generic_Count.jsfb`, `UI/Projects/2K23_WarGames` | none | DEFINITION-ONLY + SIM-ONLY | Two-ring arena + cage geometry (check bakedfiles first; WCW WarGames 2000 mod is catalogue-only, §3); live multi-man engine with timed team entries; per-type rule values. OTTR Book 4 variant is 50-person / two rings / one cage (§4) |
| 14 | `mitb_ladder` — Money in the Bank / Ladder | GrabHangingObject | `2k22_HUD/Ladder_Minigame.jsfb`, `ingame_HUD/MITB_CashIn_Notification_Layout.jsfb` | `{pin:false, grabHanging:true}` | DEFINITION-ONLY + SIM-ONLY | Live ladder-climb + `GrabHangingObject` win check + ladder minigame (match `Ladder_Minigame.jsfb` layout); briefcase geometry (bf01/02/03, 2.3 GB, unextracted); holder persistence + cash-in flow in `BANNON_UNIVERSE` (BUILD ONLY — 2K26 keeps holder state in save data); decode tiny `MITB_PresetBriefcaseThumbnails.jsfb` (112 B) + `MITB_MrMoneySettings.jsfb` (84 B); `UNI_Action_0146–0148` Cash-In contents. Entrance poses `mitb-briefcase` / `mitb-cashin` exist as flavour only |
| 15 | `steel_cage` — Steel Cage | ClimbOutOfTheCage, ForceOutOfTheCage, PinSubmission | `cage_escape_meter.jsfb`, `cage_elimination_meter.jsfb`, `CageEscapeMinigameTest.jsfb`, `MatchCreator/DisabledSettings/EnvironmentSettings/SteelCageType.jsfb` | `{pin:true, cageEscape:true}` | DEFINITION-ONLY + SIM-ONLY | Stock cage geometry extraction from bakedfiles (no separate file in hand); Rapier enclosure + climb/fight-on-top/fall-through wiring; cage-escape minigame + `ClimbOutOfTheCage`/`ForceOutOfTheCage` win checks; `SteelCageType` variant values from decode. Fallback catalogue mod Classic Steel Cage V2 (§3) only if extraction fails |
| 16 | `hiac` — Hell in a Cell | PinSubmission | `MatchCreator/DisabledSettings/EnvironmentSettings/HIACType.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Cell geometry extraction: `~/workspace/bannon-mods/hell-in-a-cell-2009.zip` → `RedWolf_5_HIAC09.cak` 75,634,723 B + `.arenaprofile` 509 B, in hand, unextracted → GLB; Rapier enclosure + climb/fight-on-top/fall-through-roof/door wiring; `HIACType` variant values from decode (do not assume one cell). No HIAC HUD/minigame file exists in the registry — win is plain pin/submission inside the cell, do not invent one. Brand assignment (OCTAGON proposed) not owner-confirmed |
| 17 | `inferno` — Inferno | CatchOnFire | `inferno_meter.jsfb`, `Gameplay/MatchTypes/Inferno/PostProcess_Inferno.jsfb` | `{pin:false, catchOnFire:true}` | DEFINITION-ONLY + SIM-ONLY | Fire ring dressing + `inferno_meter` + `CatchOnFire` win check (fill meter → throw opponent through fire via minigame); per-type rule values. New in 2K26 |
| 18 | `ambulance` — Ambulance | TrapInObject | `2k22_HUD/ambulance_rules.jsfb` | `{pin:false, trapInObject:'ambulance'}` | DEFINITION-ONLY + SIM-ONLY | Ambulance prop/geometry (in unextracted CAKs) + `TrapInObject` win check + `ambulance_rules.jsfb` decode; per-type rule values |
| 19 | `casket` — Casket | TrapInObject | `2k22_HUD/casket_rules.jsfb` | `{pin:false, trapInObject:'casket'}` | DEFINITION-ONLY + SIM-ONLY | Casket prop: barbed-wire casket mesh in hand via Golden Modders pack (prop 9299, 3,898,008 B — convert `.mcd`→GLB, do not rebuild); `TrapInObject` win check; per-type rule values. Darby Allin Casket mod is a catalogue-only variant (§3) |
| 20 | `last_man_standing` — Last Man Standing | LastManStanding, KO | `2k22_HUD/lastmanstanding_minigame.jsfb` | `{pin:false, ko:true}` | DEFINITION-ONLY + SIM-ONLY | Live 10-count + LMS minigame + KO win check (engine KO is opt-in `koWin`; hp 0 does not finish by default); per-type rule values |
| 21 | `i_quit` — I Quit | IQuit | `MatchCreator/DisabledSettings/WinConditions/IQuit.jsfb` | `{pin:false, quit:true}` | DEFINITION-ONLY + SIM-ONLY | `IQuit` win check + quit minigame (`quit_match`); per-type rule values. New in 2K26. Performance Center drill `PC_IQuit` is the training counterpart, contents missing |
| 22 | `iron_man` — Iron Man | Ironman | `UI/Projects/ingame_HUD/2K18_ironman_time.jsfb` | `{timed:true}` | DEFINITION-ONLY + SIM-ONLY (native law partial, see below) | Timed scoring + fall-reset live check. **PARTIAL (native law only):** `IronManRulesetDirector` / `ironManFallReset()` is real in `native/include/bannon_universe.h` per `docs/bannonengine2_integration.md` (HP resets, 35% stamina wear compounding +5%/fall, 10% floor; verified by `test_universe`) — not wired into the JS live match |
| 23 | `three_stages_of_hell` — 3 Stages of Hell | PinSubmission | `2k22_HUD/UI_3SoH_InBetweenMatchReport.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Multi-fall/stage sequencing + in-between match report UI; per-stage stipulations are per-type values from the decode (do not assume the 3 stages); per-type rule values. New in 2K26 (per BrutalGamer rollout note) |
| 24 | `first_blood` — First Blood | FirstBlood | `MatchCreator/DisabledSettings/WinConditions/FirstBlood.jsfb` | `{pin:false, firstBlood:true}` | DEFINITION-ONLY + SIM-ONLY (native attribution partial) | Live `FirstBlood` win check. **PARTIAL:** blood attribution already exists live via `__spawnBlood` (`docs/bannonengine2_integration.md` — the zip's `FirstBloodRuleset` velocity threshold was vetoed as inferior); the win check that ends the match on first blood is still missing |
| 25 | `table` — Table | TableBreak | `MatchCreator/DisabledSettings/WinConditions/TableBreak.jsfb` | `{pin:false, tableBreak:true}` | DEFINITION-ONLY + SIM-ONLY | Live `TableBreak` win check + table-break physics (table prop 0005 in hand via mods; `tableImpact()` shatter is real in native law, see §1-TLC note); stackable tables are a 2K26 addition; per-type rule values |
| 26 | `finisher_match` — Finisher Match | FinisherMatch | `MatchCreator/DisabledSettings/WinConditions/FinisherMatch.jsfb` | `{pin:false, finisherOnly:true}` | DEFINITION-ONLY + SIM-ONLY | Live `FinisherMatch` win check (win only by finisher; pin/submission otherwise disabled); per-type rule values |
| 27 | `gauntlet` — Gauntlet | PinSubmission | `Gauntlet_Count.jsfb`, `Gauntlet_Name.jsfb`, `2k22_HUD/Gauntlet_Rules.jsfb` | none | DEFINITION-ONLY + SIM-ONLY | Sequential-entrant engine (fresh entrant per fall, `Gauntlet_Rules.jsfb` decode); per-type rule values. Showcase Gauntlet is a separate variant (§3) |
| 28 | `dumpster` — Dumpster | TrapInObject | `2k22_HUD/Dumpster_Rules.jsfb` | `{pin:false, trapInObject:'dumpster'}` | DEFINITION-ONLY + SIM-ONLY | Dumpster prop/geometry + `TrapInObject` win check; per-type rule values. New in 2K26. Dumpster Match 2K25/2K24 mods are catalogue-only (§3) |
| 29 | `underground` — Underground | KO | `2k22_HUD/Underground_Rules.jsfb`, `Gameplay/MatchTypes/Underground/PostProcess_Underground.jsfb`, `MatchCreator/DisabledSettings/EnvironmentSettings/UndergroundSpectators.jsfb` | `{pin:false, ko:true, ropeBreak:false}` | DEFINITION-ONLY + SIM-ONLY | No-ropes arena + KO win check + `UndergroundSpectators` value from decode; per-type rule values. BUC "UNDERGROUND" branding is Bannon canon, not the 2K26 Underground ruleset — do not conflate |
| 30 | `submission_match` — Submission | PinSubmission | `submission_meters.jsfb`, `SubmissionMinigameTest.jsfb`, `encroachment_submission_meters.jsfb` | `{winBy:'submission'}` | DEFINITION-ONLY + SIM-ONLY | Live submission-only win enforcement (pin disabled) + submission meters/minigame (Bannon has its own submission meters; `submissionStep()` native law exists — wire it instead of the flat sub-minigame branch per `docs/bannonengine2_integration.md`); per-type rule values |
| 31 | `falls_count_anywhere` — Falls Count Anywhere | Falls, PinSubmission | `MatchCreator/DisabledSettings/WinConditions/Falls.jsfb`, `MatchCreator/DisabledSettings/RuleSettings/Falls.jsfb` | `{countOut:false}` | DEFINITION-ONLY + SIM-ONLY (native `hardcore` is the live cousin, §2) | Live Falls win check outside the ring + count-out off; per-type rule values. Note: native `hardcore` already plays this way live, but it is not this 2K26 type wired through `applyToMatch` |
| 32 | `battle_royal` — Battle Royal | OverTheTopRope | `MatchCreator/DisabledSettings/WinConditions/OverTheTopRope.jsfb` | `{overTopRope:true}` | DEFINITION-ONLY + SIM-ONLY | Live multi-man engine + OverTheTopRope elimination (all entrants start in ring, unlike Rumble timed entries); per-type rule values |
| 33 | `extreme_rules` — Extreme Rules | PinSubmission | `MatchCreator/DisabledSettings/RuleSettings/DQ.jsfb`, `MatchCreator/DisabledSettings/Weapons/Weapons.jsfb` | `{dq:false, weapons:true}` | DEFINITION-ONLY + SIM-ONLY (native `hardcore` is the live cousin, §2) | Live DQ-off + weapons-on enforcement through `applyToMatch` (native `hardcore` already does this live, but not as this type); per-type rule values |

Shared per-type missing piece for all 33: `MatchCreatorTables.jsfb` decode (§0). Shared live missing pieces: live multi-man engine (§5) and one live win check per win condition (§5).

### 1A. Rule / environment settings that shape the 33 (names in hand, values missing)

- **16 rule settings** (names only, from `MatchCreator/DisabledSettings/`): `BloodEnabled`, `DQ`, `Elimination`, `EntranceInterval`, `EntranceRunIn`, `Falls`, `MidMatchRunIn`, `PinMiniGame`, `PostMatchRunIn`, `RingCapacity`, `RingOut`, `RopeBreak`, `SubmissionMiniGame`, `TeamAdvantage`, `TimeLimit`, `VitalityRegen`. Values in `MatchCreatorTables.jsfb` — **not started** (decode pending).
- **5 environment settings** (names only): `DefaultFinisher`, `DefaultHealth`, `HIACType`, `SteelCageType`, `UndergroundSpectators`. `HIACType` / `SteelCageType` imply **cell/cage variants whose count and names are unknown until the decode** — do not assume one cell / one cage.
- **9 online match-data files** (rule/lobby config, reusable offline): `OnlineMatchData.jsfb`, `OnlineMatchOptions.jsfb`, `OnlineMatchOptionValues.jsfb`, `FilterOnlineMatchOptions.jsfb`, `OnlineLobbyConfig.jsfb`, `OnlineRuleTypeToArenaData.jsfb`, `OnlineRuleTypeToLobbyConfig.jsfb`, `RuleTypeToDisabledOptions.jsfb`, `ControlledPartnersMatchTypes.jsfb` — catalogued, not extracted.

---

## 2. Bannon's own native match types (2)

Source: `docs/ROAM_COMBAT_MIX.md` ("`BANNON_RULES.MATCH_TYPES` (~43049): standard (dq/countout) vs hardcore (falls-count-anywhere)"); mirrored in `tools/bricks-2k26/BANNON_2K26_SETTINGS.html` (hardcore toggle WIRED, "MATCH_TYPES.standard mirrors hardcore").

| # | Name | What it is | Status | What is missing |
|---|---|---|---|---|
| N1 | `standard` | Default 1v1 ruleset: DQ / count-out on, rope break on | **LIVE** | Nothing to complete as a live type; its 2K26 counterpart is Singles (§1 #1) |
| N2 | `hardcore` | Falls-count-anywhere variant: DQ / count-out / rope-break off. An escalated brawl becomes a HARDCORE match because it started as a brawl | **LIVE** | Nothing to complete as a live type; not yet exposed as the 2K26 `falls_count_anywhere` / `extreme_rules` types through `applyToMatch` (wiring, not a new build). KO model note: hp 0 does NOT finish a match by default (`koWin` opt-in) |

No Bannon-original match type exists beyond these two — nothing in the repo invents a 34th type (`bannon-weapons-cages-matchtypes-menus-part-matchtypes.md` §2). A Bannon-only type (e.g. a book-grounded stipulation) would be an owner decision, not a gap filled silently.

---

## 3. Additional match types / variants found outside the 33 (all NOT STARTED)

Every row below was found in a named file. "Implied only" means the source names or clearly implies the stipulation but gives no rules, roster size, or win condition — it is listed so it is not lost, not as a defined type.

### 3A. TLC / ladder / scaffold family

| # | Name | Source file | Status | What is missing |
|---|---|---|---|---|
| A1 | **TLC (Tables, Ladders & Chairs)** — ladder-match variant, not a separate type in the 33 | `bannon-weapons-cages-matchtypes-menus-part-matchtypes.md` §5.4; `~/workspace/bannon-mods/tlc-2009-ses.zip` (121 MB, RAR5, verified: `TLC2009_SEs.cak` 148,970,023 B + `TLC 2009_888.arenaprofile` 550 B + `TLC2009.propsprofile` 2,726 B, placement rows already readable) | NOT STARTED as a named type | Extract `.cak` → GLB; reuse `.propsprofile` placements; live ladder-climb/grab check (§1 #14) + `TableBreak` check (§1 #25). **PARTIAL (native law only):** `TLC_LadderSpatialPhysics` in `app/src/main/cpp/rulesets/` was a cout-narrative stub in the audited zip; the real laws landed are `tableImpact()` (shatter = poise bomb + localised spine damage) and `canBindLadderClimb()` (distance+facing+stamina gate) in native headers, verified by `test_universe` (`docs/bannonengine2_integration.md`) — not wired to JS live play; "TLC props when the table/ladder meshes land" is still in the wiring queue |
| A2 | **TLC Scaffold Match** (OTTR Book 2, atop the Tower of Babel, Bannon vs "The Executioner" Cain Elias) | `bannon-ottr-promotions-arenas.md` §Book 2 ("TLC Scaffold Match atop the Tower vs 'The Executioner' (Cain Elias)"); `docs/verify-program/lanes/bookchar-numbers/char_context.txt` ("the new AWE champion Bannon faces in the finale TLC Scaffold Match atop the Tower of Babel") | NOT STARTED (book-canon only) | No rules, no geometry, no build. Needs owner call: is this a playable Bannon type or a book-only set piece? Scaffold geometry is A3 |
| A3 | **Scaffold Match** (climbing stipulation) | OTTR Book 4 Ch. 47 blueprint, via `Off The Top Rope Book 4_ Core Unlocked (1).txt` in repo ("The Challenge: The Vandal proposes a match that requires climbing (Ladder, Scaffold, or Cage)"); Ultra Violence study: "Six table scaffoldings — structures to climb / dive from / put people through" (`bannon-study-unreleased-games.md` §3B–3C) | IMPLIED ONLY / NOT STARTED | No Bannon definition. Build-only if owner wants it: tall stable climbable platform arena part with breakable top (distinct from a table weapon), climb + dive tiers, fall-damage curve. Do not conflate with A2 (A2 is the specific Tower of Babel bout) |
| A4 | **Ladder Match (2–6 person, Wrestling Empire / WECCL)** — exhibition + GM + career | `bannon-systems-physics-mechanics.md` §3D (Steam Workshop collection, port-the-rule list); Bannon status: open PR #140 (W3b Wrestling Empire match engine, decompile + wiring, stacked on #120) | NOT STARTED (study/port only) | Port the *rule* as a toggle (ladder match, 2–6 person) into Bannon's match engine, one PR per rule, proved on phone. Overlaps §1 #14 (`mitb_ladder`) — the WECCL variant is not MITB-specific and is not briefcase-gated |

### 3B. Cage / chamber / prison variants (mod catalogue — not pulled)

Source for all rows in this table: `bannon-2k26-mods-pull-in.md` §6, "Matches 18 mods (PWM)" (2026-11-22 catalogue). None is in hand; none is in the repo.

| # | Name | Source | Status | What is missing |
|---|---|---|---|---|
| B1 | **Punjabi Prison** | PWM catalogue: "Punjabi Prison 2K25 (bamboo cage, `.mcd` + `.mtls` + `.dds`)" | NOT STARTED | Pull via Mega (free public route) or build from HIAC/hex geometry; bamboo-cage geometry + escape/climb rules; per-type values do not exist in the 33 (not a 2K26 type) — rules would need owner/study grounding, not the `MatchCreatorTables` decode |
| B2 | **Ultimate X** (TNA) | PWM catalogue: "Ultimate X 2K24 (TNA Ultimate X — the six-sided-adjacent match type)" | NOT STARTED | Pull the mod; X-structure geometry (cables above the ring, grab-the-X win) + `GrabHangingObject`-adjacent win check; six-sided ring is the stand-in in hand. TNA geometry source in hand is the PS2 archive (`bannon-tna-impact-ps2/…/tna-impact-ps2.rar`, 3.5 GB, PR #382 DRAFT, not decoded) |
| B3 | **HIAC Deathmatch** (2K24 mod) | PWM catalogue: "HIAC DEATHMATCH 2K24" | NOT STARTED | Pull the mod; deathmatch rules inside the cell (weapons/blood inside HIAC). Distinct from §1 #16 (plain pin/submission HIAC) — the deathmatch rule set is the mod's, not 2K26's |
| B4 | **Classic Steel Cage MOD V2** | PWM catalogue | NOT STARTED | Pull only as fallback if stock steel-cage extraction (§1 #15) fails; same live checks as §1 #15 |
| B5 | **WCW WarGames 2000** | PWM catalogue | NOT STARTED | Pull only as a WarGames variant reference; same live checks as §1 #13 (two-ring + timed entries). Distinct only in presentation/era |
| B6 | **Elimination Chamber all arenas** (2K22) | PWM catalogue | NOT STARTED | Pull only if Rev Pack + Props 2511/6312 (§1 #12) prove insufficient |
| B7 | **Darby Allin Casket Match** | PWM catalogue | NOT STARTED | Variant of §1 #19 Casket (presentation/moveset flavour); same `TrapInObject` check |
| B8 | **Dumpster Match 2K25 / 2K24** (mods) | PWM catalogue | NOT STARTED as mods | The *type* is already §1 #28; the mods are only alternative dumpster geometry — pull only if the 2K26 dumpster prop extraction fails |

### 3C. Showcase / MyGM / Island / MyFACTION / Tournament

| # | Name | Source file | Status | What is missing |
|---|---|---|---|---|
| C1 | **Showcase Gauntlet** (Showcase: Punked custom mode) | `bannon-2k26-show-universe-island.md` §2.5 ("plus a custom **Showcase Gauntlet** mode"); 89 Showcase files (56 distinct), `ShowcaseMaster` + `ShowcaseModeConfig`, values missing | NOT STARTED | ShowcaseMaster/Config decode; gauntlet sequencing inside a Showcase (distinct from §1 #27 Gauntlet — this one is Punk-rivalry-framed, and Bannon's Showcase subject is owner-open: "Bannon showcase uses Bannon canon characters/story; owner picks the canon subject") |
| C2–C9 | **MyGM's 8 new match types — UNNAMED (8 entries)** | `bannon-2k26-show-universe-island.md` §2.3 + `bannon-creator-freedom.md` §MyGM: "10 new match rules, 8 new match types, 11 new PLEs, intergender matches, 5/6/8-way + multi-man tags" (public 2K26 reporting); names inside undecoded `GMMode/` tables (`BookingAssetData.jsfb`, `Params.jsfb`, `MatchVisualization.jsfb` most plausible) | UNKNOWN (unnamed) / NOT STARTED | Decode the three `GMMode/` tables (Tier 0-adjacent; `GMMode/stars.jsfb` 59 KB is Tier 0), list the 8 names, then check overlap with the 33 (they may overlap, e.g. 5/6/8-way already are `multi_5man`–`multi_8man`). **Do not guess them and do not build "8 new MyGM types" from scratch** |
| C10 | **Scrapyard Brawl** (Island environment/match) | `bannon-2k26-show-universe-island.md` §2.7: "all three fight for control of **The Scrapyard** (new arena, collision animations + weapon upgrades)"; "Scrapyard Brawl environment" | IMPLIED ONLY / NOT STARTED | Public-guide fact only; **no source file in hand**. No rules in hand. Island fold-in (`BANNON_GODWITHIN_ISLAND`, PR #196 merged-as-file) has the Scrapyard as a zone, not as a playable match type |
| C11 | **MITB Event Tower** (Island, Dominik Mysterio, Season 3) | `bannon-2k26-show-universe-island.md` §2.7 | IMPLIED ONLY / NOT STARTED | Public-guide fact only; no source file. Do not wire as file-grounded content. Tower format is §4-adjacent (TowerMode has NO SOURCE in any extracted subset) |
| C12 | **MyTAG** (Island co-op 2v2 PvP — long-term tag team with a friend) | `bannon-2k26-show-universe-island.md` §2.7 ("**MyTAG** (long-term tag team with a friend, co-op 2v2 PvP)") + §5.4 / `bannon-2k26-100-percent-execution.md` §Phase 3 ("MyTAG → local co-op tag") | NOT STARTED | 2K26 version is live-service (online). Bannon equivalent is offline by design: local co-op tag. Needs live tag engine (§1 #2) first, then the long-term team persistence (shared record, team identity) |
| C13 | **Quick Swap** (MyFACTION fast-paced team mode, new in 2K26) | `bannon-2k26-show-universe-island.md` §2.6 ("Quick Swap (fast-paced team mode, new in 2K26)"); `bannon-2k26-100-percent-execution.md` ("Quick Swap as a Bannon team mode. No server replication.") | NOT STARTED | Card values in unextracted MyF files; Bannon equivalent is a team mode on top of `BANNON_CARDS` (offline). Needs live tag/multi-man engine first |
| C14 | **Intergender matches** (MyGM feature) | `bannon-2k26-show-universe-island.md` §2.3; `bannon-deep-study-all-systems.md` §MyGM | NOT STARTED (rule, not a type) | Not a match type — a roster/eligibility toggle on existing types. No Bannon implementation; needs the MyGM decode (C2–C9) for its rule values |

### 3D. Other-games study (design reference only — study, do not copy code/assets)

| # | Name | Source file | Status | What is missing |
|---|---|---|---|---|
| D1 | **Tornado Tag** | `bannon-systems-physics-mechanics.md` §2 (CPW/UPW study: "1v1, triple-threat, tag, tornado-tag at launch; up to 10 in the ring at once") | NOT STARTED (study only) | No Bannon definition (all-in-ring tag, no hot-tag). Needs live multi-man engine + tag rules with no tags; owner call whether this is a wanted type or study-only |
| D2 | **Deathmatch (generic — UV/CPW deathmatch logistics)** | `bannon-study-unreleased-games.md` §3 (Ultra Violence: "the whole game is organised around the deathmatch: weapons, surfaces, structures, blood"; 1v1 focus, per-side ropes barbed wire / no ropes / light tubes, layered ring destruction mat → boards → barbed-wire netting, six table scaffoldings, crowd-thrown weapons); `bannon-systems-physics-mechanics.md` §0A/§3 | IMPLIED ONLY / NOT STARTED as a named type | No named "Deathmatch" type in Bannon. Covered in part by `hardcore` (§2), Extreme Rules (§1 #33), and the weapons system (light tubes, thumbtacks, barbed-wire props in hand). The UV-specific systems are build-only if owner wants them: per-side ring config, layered ring destruction, crowd-thrown weapons. Bannon PR #118 already owns Create-A-Weapon / light tubes / tables / dive tiers — build on it, do not re-do it |
| D3 | **Time Bomb** (Wrestling Empire WECCL mod — explosions, new match preset) | `bannon-systems-physics-mechanics.md` §3D (Steam Workshop port-the-rule list) | NOT STARTED (study/port only) | Port the rule as a toggle (timed explosion preset) via PR #140 lane. No Bannon definition; no 2K26 equivalent in the 33 |
| D4 | **Handicap (singles handicap — implied only)** | OTTR Book 4 scene title "The Handicap Execution" (`Off The Top Rope Book 4_ Core Unlocked (1).txt`, repo code search); UV cut "tags/handicaps/fatal-4-ways" to ship 1v1 (`bannon-study-unreleased-games.md` §3B) | IMPLIED ONLY / NOT STARTED | No defined singles-handicap type anywhere in Bannon files. Only Handicap *Tag* 2v3 is defined (§1 #4). Do not present "The Handicap Execution" as a match type — it is a book scene title |

---

## 4. Formats / events (not single match types — listed so they are not mistaken for types)

| # | Name | Source file | Status | What is missing |
|---|---|---|---|---|
| F1 | **Tournament (knockout / round-robin brackets)** | `bannon-2k26-show-universe-island.md` §2.6 (Tournament: 16 files + `TournamentFlow_Screens` + `TournamentMatchOptions/Values`); `bannon-deep-study-all-systems.md` ("Tournaments — knockout/round-robin brackets on the show system"); `bannon-study-unreleased-games.md` (CPW: "knockout / round-robin tournaments, fully customisable match types") | NOT STARTED (structure wired, flow/values missing) | `TournamentFlow_Screens` + MatchOptions/Values decode; bracket logic on top of the show system; uses existing match types per round, it is not itself a match type |
| F2 | **War Games 50-person Tournament Turmoil** (OTTR Book 4 finale, Tower roof, two rings + one cage) | `bannon-ottr-promotions-arenas.md` §§Book 4/Book 5 ("The 50-person 'War Games' Tournament Turmoil on the Tower roof is fought across two rings inside one cage (Warden Jack Slade's stipulation)") | NOT STARTED (book-canon only) | 50-person scale is beyond any engine in hand (live play is 1v1; Rumble timed entries are the closest live mechanic, unbuilt). Sim path would need a 50-entrant sim; live path is a multi-man-engine-plus-scale job. Owner call on scale |
| F3 | **THE CRASH — winner-take-all War Games for the Admin Keys** (OTTR Book 5) | `bannon-ottr-promotions-arenas.md` §Book 5 ("THE CRASH — winner-take-all War Games for the Admin Keys (Finxsse beats Zero Point in a ladder match; Iida beats Saito…)") | NOT STARTED (book-canon only) | A WarGames card (§1 #13) with a winner-take-all stakes wrapper; the ladder match inside it is §1 #14 / A4, not a separate type |
| F4 | **Ascension Tournament — environmental gauntlet; 1h45m crane match** (OTTR Book 2; Zero Point dies impaled on rebar) | `bannon-ottr-promotions-arenas.md` §Book 2 | NOT STARTED (book-canon only) | Environmental-gauntlet format + crane-match staging; no rules in hand; implied only |
| F5 | **Tower of Babel seven-stage Tournament** (OTTR Book 2; Fatal 4-Way vs Atlas, El Toro, Rey Fuego) | `bannon-ottr-promotions-arenas.md` §Book 2 | NOT STARTED (book-canon only) | Seven-stage bracket; the Fatal 4-Way inside it is §1 #6 |
| F6 | **King of the Pit tournament** (OTTR Book 5, Cooling Tower; Finals: Triple X vs Finxsse) | `bannon-ottr-promotions-arenas.md` §Book 5 | NOT STARTED (book-canon only) | Tournament bracket (F1) at The Pit (steel cable ropes); no match-type content beyond the bracket |

---

## 5. The shared live layer — win conditions and minigames (what gates every type above)

Without this layer, no type in §1/§3 is "fully built" even after its geometry lands.

### 5A. 15 win conditions (verbatim from `assets/matchtypes/wwe2k26-match-types.json`)

| Win condition | Live in Bannon? | Missing |
|---|---|---|
| `PinSubmission` | **Yes (partial)** — pin/submission exist in the engine; submission via Bannon's own meters, `submissionStep()` native law not yet wired in place of the flat sub-minigame branch | Wire `submissionStep()`; per-type values from decode |
| `OverTheTopRope` | **No** — name in brick only | Elimination check + ring-out detection in live multi-man |
| `GrabHangingObject` | **No** — name in brick only; ladder is a procedural weapon prop with no climb-to-grab check | Ladder climb + grab check + ladder minigame |
| `ClimbOutOfTheCage` / `ForceOutOfTheCage` | **No** — names in brick only | Cage-escape minigame + climb/force-out checks on extracted cage geometry |
| `TrapInObject` | **No** — name in brick only | Ambulance/casket/dumpster trap check per object |
| `TableBreak` | **No** (as a win check) — `tableImpact()` shatter physics is native law only | `TableBreak` win check wired to `tableImpact()` |
| `FirstBlood` | **No** (as a win check) — blood attribution live via `__spawnBlood` | `FirstBlood` win check |
| `CatchOnFire` | **No** — name in brick only | Inferno meter + throw-through-fire check |
| `IQuit` | **No** — name in brick only | Quit minigame + `IQuit` check |
| `Ironman` | **No** (live) — `ironManFallReset()` native law only | Timed scoring + fall-reset wiring |
| `LastManStanding` | **No** — name in brick only | 10-count + LMS minigame |
| `KO` | **Partial** — engine KO is opt-in (`koWin`); hp 0 does not finish by default | Per-type KO enforcement (Underground §1 #29, LMS §1 #20) |
| `Falls` | **No** (as a 2K26 win condition) — native `hardcore` plays falls-count-anywhere live, not through this win condition | `Falls` check through `applyToMatch` |
| `FinisherMatch` | **No** — name in brick only | Finisher-only win check |

### 5B. 11 minigames (names in the brick; HUD layouts in the files; mechanics pending)

`pin`, `submission`, `ladder`, `cage_escape`, `royal_rumble`, `comeback`, `trading_blows`, `last_man_standing`, `quit_match`, `super_finisher`, `hotspot` — source `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (`DATA.minigames`) + registry paths (e.g. ladder → `UI/Projects/2k22_HUD/Ladder_Minigame.jsfb`; cage escape → `cage_escape_meter.jsfb` + `CageEscapeMinigameTest.jsfb`; Rumble → `royal_rumble_meter.jsfb` + `RoyalRumbleMinigameTest.jsfb`). **Bannon has pin/submission meters of its own; the other 9 have no Bannon implementation.** Build them to match the 2K26 HUD layouts, do not redesign. Owner-open decision (from `bannon-2k26-100-percent-execution.md`): escape system — pick exactly one (button-mash vs timed-press vs reversal meter) — that choice gates the minigame implementations.

### 5C. The three build-only jobs that complete everything (from `bannon-weapons-cages-matchtypes-menus-part-matchtypes.md` §6)

1. **Live multi-man match engine** — tag, triple threat, fatal 4-way, 5–8-man, Rumble timed entries, Chamber pods, WarGames two-ring. Unblocks live Chamber, Rumble, MITB ladder, WarGames, MyTAG, Quick Swap, Tornado Tag.
2. **Live win-condition checks** — one per §5A row, using decoded per-type values. Ladder-grab and cage-escape first (they serve MITB + Steel Cage + Chamber).
3. **Cage / cell / chamber colliders + interaction wiring** — Rapier enclosure, climb, fight-on-top, fall-through, pod doors, ladder climb — built on extracted geometry, as arena parts (freely placeable, per the ring-steps precedent), not ring-kit GLBs.
4. **MITB cash-in state + flow in `BANNON_UNIVERSE`** (holder, briefcase slots, trigger, title change) — sim first, live after (1).
5. **Bannon-canon reskins + Bannon-only presentation** — no WWE/AAA/IMPACT branding on any ring, case, cell or chamber (owner branding rule; rebrand pipeline `src/data/arena_reskin.ts`, 97/340 images done, rate-limited 2026-11-22).

---

## 6. Searched for and NOT found (so they are not silently added later)

- **Street Fight** — no file in the repo or the workspace lanes names a Street Fight match type. (Hardcore / Extreme Rules cover the same ground; do not add Street Fight without a source.)
- **Royal Rumble variants** (e.g. Greatest Royal Rumble scale, women's/men's splits) — no variant named in any file searched.
- **Chamber / HIAC variant names** — only the env-setting names `HIACType` / `SteelCageType`; variant names/values await the `MatchCreatorTables.jsfb` decode.
- **MyGM 8 new type names** — see §3 C2–C9; explicitly not guessed.
- **Bannon-original types beyond `standard`/`hardcore`** — none found; owner call if wanted.

## 7. Ordered completion path (extract-first, per owner correction 2026-11-22)

1. Decode Tier 0: `MatchCreatorTables.jsfb` (73,280 B) + `UniverseData.jsfb` (238,456 B) + `GMMode/stars.jsfb` (59 KB) with `tools/2k26-pull-tiers/jsfb-walk.js` (PR #197) — clears `rulesPending2k26` on all 33, names the 8 MyGM types, supplies Universe match-table frequencies + MITB cash-in values. Decode the tiny MITB files (112 B + 84 B) in the same pass.
2. Extract the three `.cak` files already on disk: Rev Free Pack (Chamber, 532,799,912 B) → HIAC 2009 (75,634,723 B) → TLC 2009 (148,970,023 B); Props 2511/6312 from the same lane. Do not commit raw `.cak`s.
3. Run the append (`tools/bricks-2k26/append_bricks.py`) + deploy-tree check in BOTH lists + fresh `phone_play` census — this is what moves the 33 from DEFINITION-ONLY to in the playable build.
4. Build §5C in order: live multi-man → win checks (ladder-grab, cage-escape first) → colliders on extracted geometry → MITB cash-in state/flow → reskins as each structure lands.
5. Pull-or-build §3 in order: TLC named type (A1, geometry in hand) → Ultimate X / Punjabi Prison mods (Mega pull) → Showcase Gauntlet decode → MyTAG / Quick Swap (after live tag) → Tornado Tag / Time Bomb / Deathmatch systems (owner call on each — study-only until the owner says build).
6. Do NOT do: remodel any stock 2K26 weapon/cage; re-attempt the dead OG Chamber zip (Drive 404, twice); bypass the ChucketCharls64 six-sided Patreon ($5/mo — owner call) or any paywall; buy anything unasked; copy Def Jam / AKI / Tekken / VPW2-decomp code or assets.

## Sources

- `assets/matchtypes/wwe2k26-match-types.json` (repo, main) — the 33 types, 15 win conditions, 16 rule settings, 5 env settings, 11 minigames, 9 online files. Read in full this run.
- `tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html` (repo) — 33-type brick, `RULE_DEFAULTS` (17 types), `applyToMatch`, creator panel. Read in full this run.
- `docs/2K26-EVERYTHING-SWEEP.md` (repo) — "Match types | 33 … | WIRED", "NEW in 2K26 | Inferno, 3 Stages of Hell, I Quit, Dumpster", win conditions / rule settings / env settings / minigames tables (via code search this run).
- `docs/ROAM_COMBAT_MIX.md` (repo, via code search) — native `standard` vs `hardcore`, KO model, `BANNON_INTERFERENCE`.
- `docs/bannonengine2_integration.md` (repo, read this run) — `tableImpact()` / `canBindLadderClimb()` / `ironManFallReset()` real native laws; `FirstBloodRuleset` vetoed; TLC props wiring queue.
- `tools/2k26-everything-sweep/extracts/extract_matchcreator.txt` (repo, via code search) — `MatchCreator/DisabledSettings/WinConditions/*` 28 B files.
- `bannon-weapons-cages-matchtypes-menus.md` + `bannon-weapons-cages-matchtypes-menus-part-matchtypes.md` (workspace, 2026-11-22) — the 33-table, MITB/HIAC/Chamber/TLC detail, §6 build-only list.
- `bannon-2k26-show-universe-island.md` (workspace, 2026-11-22) — MyGM 8 types / 10 rules, Showcase Gauntlet, Island Triple Threat/Fatal 4-Way/MyTAG/Scrapyard/MITB Event Tower, Quick Swap, Tournament, PR #174 merge status.
- `bannon-2k26-to-100-percent.md` (workspace, 2026-11-22) — PR #174 closed/merged 2026-11-21T18:24:59Z; append gap ("owner plays a build without these bricks"); 7 show/mode PRs merged.
- `bannon-2k26-mods-pull-in.md` (workspace, 2026-11-22) §6 — Matches 18 mods (PWM): Punjabi Prison, Ultimate X, Dumpster, Darby Allin Casket, Classic Steel Cage V2, WCW WarGames 2000, HIAC Deathmatch, Chamber all arenas.
- `bannon-ottr-promotions-arenas.md` (workspace) — War Games 50-person / two rings / one cage (Book 4); TLC Scaffold Match (Book 2); Ascension Tournament crane match; Tower of Babel seven-stage; THE CRASH; King of the Pit.
- `bannon-systems-physics-mechanics.md` (workspace) — CPW/UPW tornado-tag / up to 10 in ring; Wrestling Empire WECCL Ladder Match 2–6 / Time Bomb / Hell in a Cell; PR #140.
- `bannon-study-unreleased-games.md` (workspace) — Ultra Violence six scaffoldings / 1v1-only scope / deathmatch logistics; CPW multi-participant / customisable match types.
- Repo code search this run: `TLC` (52 hits — `app/src/main/cpp/rulesets/TLC_LadderSpatialPhysics.*` stubs + `docs/bannonengine2_integration.md`); `tornado handicap scaffold` (OTTR Book 4 "Handicap Execution" + Scaffold blueprint; `char_context.txt` TLC Scaffold Match); `Scrapyard MyTAG QuickSwap` (0 hits — those names live only in the workspace lanes, not the repo).
- Caveat: VM bf02 extraction state (`/data/2k/extracted/2k26-subsets/bakedfile02/`) is taken from the workspace lanes and was not re-verified from this environment (no VM access). PR #174's merged state is per `bannon-2k26-to-100-percent.md` §0.1 (live re-check 2026-11-22 ~13:40 ET) and the brick file reading successfully from the repo this run; the *append* gap is the same source's finding, not re-probed here.
