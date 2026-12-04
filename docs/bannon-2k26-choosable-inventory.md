# Bannon — WWE 2K26 choosable inventory (2026-11-22 evening / 2026-11-23)

- Repo: mhvnsnt/Bannon (private). Main head eb352e4 (PR #357, 2026-11-22 16:45 UTC).
  Web-upgrade head 39413de (PR #391, 2026-11-22 22:23 UTC). Main = web-upgrade is FALSE.
- Live build checked: http://132.145.194.139/bannon/BANNON_v150.html — HTTP 200,
  5,614,597 B, sha256 cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c,
  deployed build is main @ eb352e4, not a side build.
- Sources reused, NOT re-run: bannon-2k26-percent-to-100.md (fresh audit 2026-11-22),
  bannon-show-mode-systems-100.md (28-system audit + wiring + play harness, 2026-11-23),
  bannon-career-gm-universe-100.md (Career/GM/Universe inventory + wiring bricks, 2026-11-23).
  Tier 0 and Sdb decodes were NOT re-run — they are done (see §6).

## Scoring rule (same as the source lanes)

- Score 2 = values decoded + wired into the playable build + playability proof.
  Decoding alone never scores 2. A brick merely existing as a file never scores 2.
- Score 1 = structure inventoried + registry and/or brick exists. Values may be decoded
  in the repo but not wired — still 1.
- Score 0 = no structure in Bannon and/or no source in hand.
- CHOOSABLE = the 2K26 content is pickable right now in the live hosted build through
  a picker / creator / mode select / live match path, not merely present as a file,
  registry, or inert brick. "File-only" means it sits in the repo or workspace and
  cannot be selected in-game. "Sim-only" means only the simulation/resolution path runs.
- PLAY verdicts are from the headless Node vm harness in bannon-show-mode-play/
  (85 checks: 62 PLAY / 7 SIM-ONLY / 16 BLOCKED). Headless PLAY is NOT phone proof —
  no fresh phone_play census exists.

## Headline counts

- Score 2: 1 of 28 — String DBs only.
- Score 1: 16 of 28.
- Score 0: 11 of 28.
- Structure (score >= 1): 17/28, ~61%.
- Play harness: PLAY 6 of 28, SIM-ONLY 6 of 28, BLOCKED 16 of 28.
- CHOOSABLE in-game (2K26 content pickable now): 3 of 28 fully or partly
  (#1 Create-A-Show editor + RUN/SIM SHOW, #2 Universe per-show/sim, #18 Championships
  registry/sim). All other 25 are file-only, sim-only, or missing entirely.
- Correction vs bannon-2k26-percent-to-100.md: that file says 13/28 at >=1 and 0 at 2.
  Its own rows miscount — the corrected count (audit lane recount + career lane
  confirmation) is 17/28 at >=1 and 1 at 2 (Sdb). Do not quote 13/28 or 0/28 again.

## 1. Per-system inventory — all 28

| # | System | Score | Choosable in-game? | Exact path(s) | Decoded vs missing | VM / CAK only? | Blocker |
|---|---|---|---|---|---|---|---|
| 1 | Create-A-Show (9 sections) | 1 | YES — editor live, RUN SHOW plays match 1 live, SIM SHOW resolves; but 0 of 7 weekly shows shipped | Repo brick tools/wwe2k26/bricks/BANNON_CREATE_SHOW_2K26.html (live, 10 hits in BANNON_v150.html); React ShowCreator.tsx PR #170 merged (6 sections, second creator, unmerged with brick); tools/wwe2k26/showprofile_parser.py; workspace bannon-show-mode-wiring/BANNON_SHOW_MODE_WIRING.html (draft, not live) | Decoded: none (no 2K .showprofile format exists — Bannon 19-field format is Bannon-defined). Editor mirrors all 9 sections (Show Details, General Manager, Participants, Number of Matches, Match Table, Edit Championships and MITB, Edit Divisions, Edit Power Rankings, Day). Missing: CreateShow/ 42 files + ShowPresentation.jsfb + CreateShow screens — catalogued, not extracted | VM extraction (check bf02 first — catalogued-empty — else bf01/bf03 subset pull, disk-gated) | 0 of 7 weekly shows shipped as proven RUN/SIM shows; two creators unmerged; 2K source files unextracted |
| 2 | Universe (167 actions) | 1 | YES — per-show live via RUN SHOW + full-week sim (38/38 matches, advanceWeek 1→2); values NOT wired, so 2K26 Universe data itself is not selectable | Repo assets/modes/wwe2k26-universe-data.json (216,041 chars, 29 named shows, blob acb23bbb…); assets/modes/wwe2k26-modes-registry.json (16.5 KB); brick tools/bricks-2k26/BANNON_2K26_MODES.html (live); workspace bannon-universe-gm-rosters-shows/BANNON_UNIVERSE.html (draft, not live) | Decoded: 29 named shows, all real strings. Missing: UNI_Action names — only 5 of 167 named (Disrespect, Ambush, Attack, Brawl, Reversal); 162 unnamed. Subtitle_Universe.jsfb 118 KB missing. Tier 0 JSON 404s live | VM: Subtitle_Universe.jsfb is bf01, unextracted | Tier 0 brick in none of the three append scripts; values not wired into BANNON_UNIVERSE; subtitle file missing |
| 3 | Universe Wizard | 0 | NO — nothing exists | None in repo or workspace (workspace draft BANNON_UNIVERSE.html contains a Bannon-original wizard sketch only, not live) | Missing: whole system — pick weeklies + PLEs, assign superstars + champions, choose start month | N/A — Bannon-original build, no 2K code exists to pull | Build after UniverseData is wired |
| 4 | WWE Draft | 0 | NO — no draft/trade function anywhere | None. Closest: BANNON_UNIVERSE.sign() free-agent re-signing (proven PROVING → BUC) — a signing, not a Draft | Missing: draft rules/timeslot, max-8-per-playthrough rule, draft pool | N/A — Bannon-original build | Build after UniverseData is wired |
| 5 | Watch Show mode | 0 | NO — no Watch Show code | None in live build. Workspace draft bannon-universe-sim.js has watchShow SIM-ONLY (not merged, not live) | Missing: whole system — watch an entire show as pure sim | N/A — Bannon-original build on simMatch/applyResult | Build on the sim; no live path needed |
| 6 | Promos (11 files) | 1 | NO — SIM-ONLY in harness; no promo picker/play in live build | Structure in tools/bricks-2k26/BANNON_2K26_MODES.html (live) | Decoded: structure only (11 files inventoried: Self, Callout, SelfPromoInterrupt, IssueOpenChallenge, AcceptOpenChallenge, PostMatchInterview, PostMatchInterviewInterrupt + Talk screens). Missing: Subtitle_Promo.jsfb 329 KB (biggest subtitle file); Self-Promo / Call-Out / Interrupt types not built | VM: Subtitle_Promo.jsfb bf01, unextracted | Subtitle extraction + build the three promo types |
| 7 | MyGM (30 tables) | 1 | NO — BLOCKED in harness; no season-sim function, no GM picker in-game | Repo assets/modes/wwe2k26-mygm-stars.json (479 stars + 63 phrases, 45,863 chars, blob 5db15911…, live-served 200); registry assets/modes/wwe2k26-modes-registry.json; brick tools/bricks-2k26/BANNON_2K26_MODES.html (live); workspace bannon-universe-gm-rosters-shows/BANNON_GM_MODE.html + bannon-gm-season-engine.js (drafts, not live) | Decoded: 479 stars (counts only — 0 of 479 star NAMES in hand, hash join open) + 63 star phrases. Missing: Dramas table (GhostWriter/MyGM/Dramas/MyGMDramasTable.jsfb, 358,372 B), PowerCards 70 KB (0 cards wired), Perks, SuperstarPerkLibrary, ShakeUps, Scouting, Trades, HallOfFame, Logistics, Managers, CommissionerGoalData, DCGs beyond star phrases, AI/AIModelData, BeltsData, Params, RootTable — 28 of 30 tables have no decoded values; 10 of 30 table names not even in hand | VM: all missing GMMode tables are unextracted .jsfb (bf01/bf02) | No Bannon GM system built; no budget/currency values anywhere (brick refuses to invent one); 50-week season engine missing; only 2 named GMs in all 17 book TXTs (Cody Callahan = UNLOCKED, Hall Nighter = Island) — GMs for 8 of 9 weeklies are an owner call |
| 8 | MyRISE / Career Mode (2,451 files) | 1 | NO — SIM-ONLY in harness; structure wired, no chapter playable; BANNON_CAREER is an engine target only | Structure in tools/bricks-2k26/BANNON_2K26_MODES.html (live) + registry assets/modes/wwe2k26-modes-registry.json; workspace bannon-career-mode.js + bannon-universe-gm-rosters-shows/BANNON_CAREER_MODE.html (drafts, not live) | Decoded: file counts only (2,451 CurrentYear files + CareerChapters + CareerPivotalChoiceOverride M/F + Prototype 26 + PreviousYear 24). Missing: ALL chapter contents (unextracted .jsfb); Subtitle_Career.jsfb 19 KB; the 2 division-based storylines exist only as a structural mapping; no pick-any-character career path built; no heel/babyface decision engine | VM: chapter .jsfb + Subtitle_Career.jsfb bf01, unextracted, disk-gated | Chapter decode (VM, disk-gated) + build CareerMaster/CareerModeConfig + CAR chapter files; live play is 1v1-only so multi-man career matches are sim-first |
| 9 | Showcase → Story Mode (89 files) | 1 | NO — BLOCKED; modes-hub entry still says Showcase, not Story Mode; no chapter, objectives engine, or StoryMaster exists | Path registry only in tools/bricks-2k26/BANNON_2K26_MODES.html (live); Features/Showcase/ does NOT exist in repo on main or web-upgrade; workspace bannon-story-mode.md (plan) + bannon-missing-txt-showcase.md (TXT grep) | Decoded: path registry only (89 files / 56 distinct) — NO .jsfb binary parsed. Bannon content base verified: 18 .txt books, 36,653 lines, 136 matches claimed (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0) — CONFLICT OPEN: play lane documented a floor of 27 named / ≥34 playable; re-grep of ~/workspace/bannon-ottr-txt/ owed before quoting either number. Missing: ShowcaseMaster / ShowcaseModeConfig VALUES; Subtitle_Showcase.jsfb 17 KB; StoryMaster, StoryModeConfig, STY chapter files, objectives engine; CUTSCENES.json does not exist; assets/story/ absent on main | VM: Subtitle_Showcase.jsfb bf01. No source anywhere: 2K22–25 Showcase files are zero anywhere (repo, workspace, mods) — acquisition needs owning the games on Steam + Aurora/jsfb extraction | Owner decision: Story Mode canon subject; build StoryMaster + STY_Bx_yyy chapter files as data; rename hub entry; prove Book 1 chapter 1 live |
| 10 | MyFACTION (757 UI paths) | 1 | NO — BLOCKED; BANNON_CARDS is display-only ({news, dialogue, moment, close}), no collection/pack play | Structure in tools/bricks-2k26/BANNON_2K26_MODES.html (live) | Decoded: structure only (757 UI paths). Missing: card values in unextracted MyF files; no collection/pack play | VM: MyF card values unextracted | Extract MyF values + build offline collection/pack play |
| 11 | Tournament (16 files) | 1 | NO — SIM-ONLY; bracket sims fully (8-man, 3 rounds, 7 matches, winner ATLAS_VANCE in harness) but no live bracket play | Structure in tools/bricks-2k26/BANNON_2K26_MODES.html (live) | Decoded: structure only (16 files + flow screens catalogued). Missing: flow/values | VM: TournamentFlow values unextracted | Wire flow values + live bracket play |
| 12 | Island / Orion (808 files) | 1 | NO — brick live but loads inert (BANNON_GODWITHIN_ISLAND_ENABLED = false); NO Island menu entry, NO Island mode select; Island is PART of God Within, not a separate mode | Repo assets/data/godwithin/island.json + assets/data/godwithin/island/ (637 KB compact tables); assets/data/godwithin/island-files.txt (896 paths incl. dupes); brick BANNON_GODWITHIN_ISLAND v1.0.0 live on main (11–13 hits); workspace bannon-godwithin-island.js (God Within shell draft, not live) | Decoded: 408 .jsfb (12 bf02 + 396 bf03, 1.7 MB); registries 12/12; OrionRewards 861 rows (type 8 = 113/113 CAS-part join, type 11 = 17/17 weapon-prop join, type 10 = 5/6 superstar rewards = charIds 1465–1469, all named: Bobby Newton 1465, Marshall Thompson 1466, Odette Beaumont 1467, Dahlia Hex 1468, Delilah Hex 1469); quests 24 rows + QuestMessages 34 rows (speakers 34/34); 251 DCS scene files; dialogue words available via Sdb (ENG_Orion 6,679 strings × 6 languages = 40,074). Missing — NO SOURCE in any extracted subset: Story_*.jsfb ×16, QuestStoryLines.jsfb, Orion/Ranks/*, Orion/Prestige/*, *XPDataTable.jsfb, Orion/TowerMode/*, Orion/Events/*, Orion/Badges/*, Orion/Boosts/*, Orion/ModsAndStips/*, Subtitle_Orion.jsfb (not found anywhere). Stand-ins in brick: towers/factions are Bannon assignments; zones resolve 5 exact / 25 via fallback onto LIFE's 6 places; quest objectives are Bannon stand-ins; zone count discrepancy 30 vs 31 labels flagged, not reconciled | VM/CAK: NO SOURCE files need further CAK extraction, disk-gated; Subtitle_Orion.jsfb not found in bf01–bf03 or whole VM tree | Append/enable inside God Within only (God Within foundation PR #186 open); pull NO SOURCE files; DCS→Sdb dialogue join never run; offline equivalents needed for MyTAG / Seasonal Ranked / Ringside Pass (live-service parts, not replicable as servers) |
| 13 | Performance Center (13 drills) | 1 | NO for the 2K26 drills — PLAY verdict is for Bannon's 4 training minigames, which are NOT the 13 drills | List in tools/bricks-2k26/BANNON_2K26_MODES.html (live); maps onto BANNON_WARM | Decoded: list only (13 drills, 26 files: OUNCE_SJC_Tutorial, PC_BigSlams, PC_Final, PC_FreePlay, PC_Grabs, PC_HighFlying, PC_IQuit, PC_Running, PC_SpecialTechs, PC_Strikes, PC_TechWrestling, PC_ThirdPerson, PC_Weapons + Master + DrillsList). Missing: drill contents, all 13 | VM: drill contents unextracted | Extract drill contents; wire the 13 into BANNON_WARM |
| 14 | GhostWriter (22 files) | 0 | NO — missing entirely | Documented table structure only; referenced in assets/modes/wwe2k26-modes-registry.json | Decoded: nothing. Missing: ALL 22 files (~500 KB, bf01) — CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs, StorySystemAnimations, Talk DataTables, MoveSlotPresets | VM: bf01 extraction, cheapest missing pull (~500 KB) | Extract + decode first; fallback is a Bannon equivalent on the documented structure |
| 15 | Cutscene engine (12,728 files) | 1 | NO — BLOCKED; refs only, no playback | Refs in tools/bricks-2k26/BANNON_2K26_MODES.html (live) | Decoded: refs only (CutsceneAssembly 3,610 files + CdefDatabase + CsaDatabase + Lights 246 + Sequences 19 + ListData 35). Missing: assembly contents (largest remaining pull in scope); no RTR playback path | VM: assembly extraction, disk-gated | Extract assembly; wire player into Story Mode RTR cutscenes |
| 16 | Highlight Reel (189 files) | 1 | NO — BLOCKED; no replay player (results screen is a #winnerMenu shell) | Refs in tools/bricks-2k26/BANNON_2K26_MODES.html (live) | Decoded: refs only (189 files catalogued). Missing: reel contents; no replay player | VM: reel contents unextracted | Extract contents + build replay player |
| 17 | Jukebox / music | 1 | NO for 2K26 tracks — BANNON_JUKEBOX engine exists and lookup/assignment is proven in harness, but no 2K26 track list exists to pick from and no audio output was verified headless | Engine BANNON_JUKEBOX in live build; 19 UI paths catalogued; audio 75 entries / 35,637,111 B on web-upgrade only | Decoded: engine + lookup only. Missing: MusicList.jsfb 64 KB — no 2K26 track list | VM: MusicList.jsfb bf01, unextracted | Decode MusicList.jsfb; wire track list into jukebox; verify audio output |
| 18 | Championships + MITB (99 belts) | 1 | YES — registry live, setChampion/champion work in sim; belt preview is a procedural placeholder, no MITB cash-in flow | Repo assets/creation/wwe2k26-championship-registry.json (20 KB, 99 belts, 12 logo groups); brick tools/bricks-2k26/BANNON_2K26_CHAMPIONSHIPS.html (12.1 KB, live, 4 hits); CAC editor with canvas belt preview (procedural stand-in, labeled) | Decoded: registry (99 belts, 12 logo groups); belt display names now available via Sdb (hash join open). Bannon side: 12 championships named in the books. Missing: belt-name hash join (hash function unknown); belt art/geometry 2.3 GB in bf01/02/03 not extracted; no MITB cash-in flow (up to 8 championships per show, 2 MITB briefcases in 2K26) | VM/CAK: belt geometry 2.3 GB extraction (bf01/02/03) | Solve belt-name hash join; extract belt geometry; build MITB cash-in flow |
| 19 | Match types (33) + rules | 1 | NO for 32 of 33 live — live play is 1v1 only; other 32 types are sim-only | Repo assets/matchtypes/wwe2k26-match-creator-tables.json (156 configs, blob 5218a65f…); registry assets/matchtypes/wwe2k26-match-types.json (22 KB: 33 types, 15 win conditions, 16 rule settings); brick tools/bricks-2k26/BANNON_2K26_MATCHTYPES.html (9.4 KB, live, 4 hits); workspace bannon-matchtypes-bannon-inventory.md | Decoded: rule VALUES — 156 configs (definitions 3 groups, definition_groups_f4 17, f5_hashes 16). Missing: config→match-type mapping needs GameTypeData.jsfb (bf01, not extracted); definition hashes are NOT FNV-1a-32 of known names (0/36 tested); values not wired (Tier 0 brick not appended; live applyToMatch flags rulesPending2k26) | VM: GameTypeData.jsfb bf01, unextracted | Wire Tier 0 values into applyToMatch; extract GameTypeData; prove each type live, not just sim |
| 20 | Stables / tag teams | 1 | NO for the 2K26 teams — Bannon-original formTeam/seedTeams work, 2K26 values do not | Repo assets/creation/wwe2k26-tier0-teams.json (9,329 chars, 40 teams, blob 1fc851b9…) | Decoded: 40 teams (counts only — 0 of 40 team NAMES in hand, hash join open). Missing: StableAnnounceStrings; team-name hash join (hash function unknown; Sdb strings now available to join against); values not wired into any team/stable system; Tier 0 JSON 404s live | VM: none — decode done; join is a code problem, not extraction | Append Tier 0 brick; solve team-name hash join against decoded Sdb; wire 40 teams into Universe/divisions + tag-team play |
| 21 | MyStats | 0 | NO — catalogued only | Catalogued only; no Bannon structure | Decoded: nothing. Missing: MyStats_Database.db 139 KB, not extracted | VM: bf01 extraction | Extract + decode the DB |
| 22 | Director (camera) | 0 | NO — catalogued only | Catalogued only; no Bannon structure | Decoded: nothing. Missing: director2_wwe.iff 1.78 MB, not extracted | VM: extraction | Extract + decode the .iff |
| 23 | Post effects / palettes | 0 | NO — catalogued only (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter) | Catalogued only; no Bannon structure | Decoded: nothing. Missing: all, bf01 | VM: bf01 extraction | Extract (VM) |
| 24 | Hide / culling | 0 | NO — catalogued only | Catalogued only; no Bannon structure | Decoded: nothing. Missing: HideCtrlData 6.8 MB, not extracted | VM: extraction | Extract + decode |
| 25 | Tutorials / FTUE | 0 | NO — catalogued only | Catalogued only; no Bannon structure | Decoded: nothing. Missing: TutorialModes.jsfb + FTUE subtitles | VM: extraction | Extract + decode |
| 26 | Community Creations (27 files) | 0 | NO — upload/download is live-service, not replicable offline by design; offline equivalent not built | Category data catalogued (27 files); no Bannon structure | Decoded: category data only. Missing: offline category pull; local .json export/import not built | N/A — live-service by design | Pull category data offline; build local export/import |
| 27 | Online (94 files) | 0 | NO — live-service, not replicable offline by design; config tables not pulled | 94 files catalogued; 9 online match-data files identified as reusable | Decoded: nothing pulled. Missing: rule/lobby config tables | N/A — live-service by design | Pull config tables offline only |
| 28 | String DBs (12 + 6 Orion) | 2 | NO picker — lookup service, not a picker; LIVE-WIRED YES (the only score 2). ENG verified string-level from the live host | Repo assets/data/wwe2k26-sdb/ — 12 .strings.json + _manifest.json (6,564 B, blob 10b3a66b…); brick tools/bricks-2k26/BANNON_SDB2K26.html (SHA 5d0b4852…, appended and live, 8–9 hits); decoders on main tools/2k26-pull-tiers/sdb-container-2k26.js, sdb-2k26.js, decode-sdb.js; report docs/2K26-SDB-DECODED.md | Decoded: 714,104 strings (674,030 main + 40,074 Orion); ENG 8,548,195 B / 112,310 keys, SHA-256 49b46193… live-verified; ARA/FRA/GER/ITA/SPA 112,344 keys each; 6 Orion DBs × 6,679 strings; StarPhrases join 63/63. Remaining gaps are joins in OTHER systems, not Sdb: numbered move names ("Spear 16", "F-5 1") NOT in Sdb (only 49/8,516 moveset display names appear as exact Sdb strings); team/belt-name hash joins open | None — decode done, PR #227 merged 2026-11-21 | Do NOT re-run. Verify append on web-upgrade checkout (one lane contradicted the live-hit count there); wire strings into belts/UI/Island dialogue |

## 2. All modes — mode-select inventory

Live mode hub: BANNON_2K26_MODES in BANNON_v150.html (4 hits). What a player can
actually select today vs what only exists as a file:

- Selectable now: Create-A-Show editor + RUN SHOW / SIM SHOW (per-show live, week sim);
  Universe sim/week; Bannon training minigames (4, not the 13 2K26 drills);
  Jukebox engine (no 2K26 tracks); Championships registry/sim.
- Present but NOT selectable: Island brick (live, inert, ENABLED=false — God Within only,
  no Island menu entry); Tier 0 brick (not appended at all — 0 hits live);
  modes bricks ×4 (merged, not appended); creation brick (merged, not appended).
- Not built at all: Universe Wizard, WWE Draft, Watch Show, MyGM season engine,
  Story Mode chapters/objectives, MyFACTION play, Tournament live play, MyStats,
  Director, post effects, Hide/culling, Tutorials, Community Creations offline,
  Online offline.
- Hub label wrong: modes-hub entry still says Showcase, not Story Mode.
- God Within foundation (PR #186) is open — the God Within mode shell in
  workspace bannon-godwithin-island.js is a draft, not live.

## 3. All creation — creator-by-creator

| Creator | Score / status | Choosable? | Exact path | Decoded vs missing | Blocker |
|---|---|---|---|---|---|
| Create-A-Wrestler (CAS) | 1 (structure) | NO for 2K26 CAS — only parsed screen is CAS_Screens.jsfb (159,872 B, CasS, 332 strings); no CAS picker wired to 2K26 data | Repo: CAS screen parse only (no brick path in hand); char registry assets/data/wwe2k26-charid-names.json (32 KB, 255 charIds, 225 named, 40 with model) | 255 charIds named on main; 936-charId audit waves 1+2 merged to web-upgrade only (2k26-model-audit-w1.json 1,171,788 B, w2.json 1,471,777 B); 936 vs 937 discrepancy (1 id) unresolved; #385 "247 slots unmasked" is a name-join table, NOT an Sdb decode | CAS values/screens mostly unparsed (82/83 screens unparsed); model audit needs web-upgrade→main sync |
| Create-An-Arena | 1 (structure) | NO — 0 arenas live; brick live but no arena is playable | Brick BANNON_CREATE_ARENA_2K26 live (13 hits); BANNON_ARENA_2K live (33 hits); workspace bannon-created-arenas-shows-wiring.md; no ring size/shape picker in ArenaCustomizer.tsx | 37 .arenaprofile profiles IN HAND as data only (byRev 7, ERAS 24, WM42 4, JCW 1, GM 1; 35/37 map onto 2K19 GLB sets, 2 procedural); 88 PropsSets decoded, web-upgrade only (wwe2k26-arena-propsets.json, 1,066,622 B, SHA d7ddd2ca…), not on main; ring kit 17 GLBs live (PR #351) — the ONLY live 2K26 geometry; 2K19 shells 34 GLBs / 71 MB in workspace, not in repo | Append brick #188 (merged, not appended); steps default merged PR #369 but BANNON_RING_2K on main places NO steps at all; stage-side mapping unresolved (−Z vs −X); arena geometry beyond ring kit NOT IN HAND |
| Create-A-Show | 1 | YES (see §1 #1) | See §1 #1 | See §1 #1 | See §1 #1 |
| Create-A-Moveset | 1 (structure) | NO — moveset layouts landed on web-upgrade only, not wired to a picker | PR #384 merged 2026-11-22 20:51 UTC (28 bf01 moveset-layout files, 3,961,082 additions) — landed paths UNVERIFIED (guessed path does not exist on either branch; file-list call hit GitHub 429) | 932 verified moves; CharMoveSetDataTable outputs (14,999 records, 8,167 IDs) live ONLY in VM workdir ~/workspace/bannon-2k26-movesets/out/; CharProfileTable.jsfb deliberately not re-decoded | Re-verify #384 landed paths after 429 clears; wire layouts into a moveset picker |
| Create-A-Finisher | 1 (structure) | NO — no finisher clip exists to pick | Tag finishers 31 decoded in assets/data/wwe2k26-tier23-tables.json | 31 tag finishers decoded. NO Swanton / RKO / ladder-launched finisher clip exists in any in-hand source; dive gap (poseDive procedural, Frog Splash data-only), submission gap (no poseHold/poseSub) | Needs clip decodes + paired-move (J_Opponent) work; gates #130/#148/#147 |
| Create-An-Entrance | 1 (values decoded, not wired) | NO — 631 sets decoded, none selectable | Repo assets/creation/wwe2k26-tier0-entrance-assignments.json (408,878 chars; entrance_sets 631, victory 606, hash_registry 2,080, motion_table_f7 304, tron 302; blob 738199d8…) | Decoded, not wired (Tier 0 brick not appended). Entrance-name joins open (hashes) | Append Tier 0 brick; solve name joins; wire into entrance picker |
| Create-A-Championship | 1 | YES — registry/sim (see §1 #18) | See §1 #18 | See §1 #18 | Belt-name hash join; belt art/geometry 2.3 GB |
| MITB (briefcase / cash-in) | 1 (part of #18) | NO — no MITB cash-in flow exists | Registry covers 2 MITB briefcases structurally; no cash-in code path | No cash-in logic, no briefcase art/geometry | Build cash-in flow after belt geometry lands |

## 4. All match types — 33 types

- Registry: assets/matchtypes/wwe2k26-match-types.json (22 KB: 33 types, 15 win
  conditions, 16 rule settings); values: assets/matchtypes/wwe2k26-match-creator-tables.json
  (156 configs, blob 5218a65f…); brick BANNON_2K26_MATCHTYPES.html live (4 hits).
- Choosable live: 1v1 ONLY. The other 32 types are sim-only. applyToMatch on a known
  type flags rulesPending2k26 = "Per-type rule values pending MatchCreatorTables.jsfb
  extraction"; unknown type returns null (refuse behaviour verified in harness).
- Decoded: 156 rule configs. Missing: config→type mapping (GameTypeData.jsfb, bf01,
  VM-only, unextracted); definition hashes not FNV-1a-32 (0/36 tested).
- Bannon-expanded match inventory (workspace bannon-matchtypes-bannon-inventory.md)
  is a workspace record, not a live picker.
- Blocker: Tier 0 append + GameTypeData extraction + live multi-man engine
  (multi-man chapters are sim-first until it lands).

## 5. Clips / animations

| Bank | Count | Path | Choosable / live? | Blocker |
|---|---|---|---|---|
| 2K26 AnimIT landed | 97 clips, 26 motions, 71,130,093 B (PR #231) | Repo AnimIT bank (PR #231); census animit-coverage.json (web-upgrade only): 11,372 rows, 5,277 decoded/parsed, 5,890 bank-not-extracted, 97 landed | NO — only 1 clip live in a match: chop 4662 (138f, 73 tracks, PR #353, "Reach — Chop"); stance is frame 0 of that chop | Gates: PR #130 (move-execution seam, stacked on #117), #148 (J_Hips root motion, 138 PARTIAL→FULL), #147 (side-by-side viewer, Bannon side only 0.43s Gore fragment); PR #352 150 baked clips merged 2026-11-22 19:51 UTC into web-upgrade — data half only, engine half blocked on #130 |
| Mod-pack clips | 135 unique clips, 137 rows, 135 passed / 0 failed, 213 MB | Workspace only bannon-modded-move-packs/decoded/raw/ (135 clip JSONs + manifest, verification-report.json 23:58 UTC) | NO — workspace-only, 0 playable, not landed in repo | Repo landing (branch muse/all-animations-mod-moves → web-upgrade, CHECKPOINT first) |
| 2K19 | 973 clips in Bannon format + 279 YANM | Repo/engine bank | NO — blocked on #148 + #147 | Root-motion + viewer gates |
| VPW2 | 14,118 moves / 6,291 clips as moveset JSON | Moveset JSONs | NO — blocked on PR #128 (now MERGED to main per mod-pack lane); NPY→Bannon conversion + retarget are the next unlocks | Conversion + retarget |
| Tekken | 383 clips, all PARTIAL | Tekken clip bank | NO — no clip mapped to a named Bannon library move; receiver pairing owed | Mapping + pairing |
| KoC2 | 0 decoded | — | NO | MVS bitstream crack is the longest pole, do last |
| Paired moves (J_Opponent) | Not live | — | NO | Dive gap (poseDive procedural, Frog Splash data-only); submission gap (no poseHold/poseSub) |
| 2K26 undecoded | 4,779+ undecoded (old census) / 5,890 bank-not-extracted (new census) of 11,372 rows | animit-coverage.json (web-upgrade only) | NO | VM decode run; idle/walk/run loops first; clip-name search on the 11,372-row maps never run |

## 6. Models / characters

- 2K26 charIds: 936-charId audit waves 1+2 merged to web-upgrade (#358 18:53 UTC,
  #385 21:10 UTC; files 2k26-model-audit-w1.json 1,171,788 B, w2.json 1,471,777 B).
  Wave-2 commit: 504 of 937 charIds named — 936 vs 937 discrepancy (1 id) unresolved.
- Name registry on main: assets/data/wwe2k26-charid-names.json (32 KB): 255 charIds,
  225 named, 40 with model.
- Stock GLBs in repo assets/models/2k26/ (99 wrestler dirs; e.g. iyo_sky 103,798 tris,
  alexa_bliss_2019 90,967, jey_uso 79,478, cm_punk 77,044; range 30,084–103,798).
  Zero character GLBs on local disk. Only Cody/Punk/AJ/Flair re-converted to
  16 skin influences; twist-helper driver undriven.
- 80 stock GLB texturing: CATALOGUED ONLY; PRs #359–#367 never re-verified — do not
  quote their states.
- Choosable: NO — no 2K26 character picker is wired to these models in the live build.
  Blocker: web-upgrade→main sync + texturing + rig wiring + phone proof.
- Bannon rosters (books): 86 book-named people total; 0 of 17 brands fully named
  (best JPCW, 16 named); 13 people on two-plus rosters across eras; era snapshot
  is an owner call. Workspace: bannon-universe-gm-rosters-shows/rosters-from-books.md
  (454 lines), BANNON_ROSTERS.html (draft, not live).

## 7. Arenas / rings / props

- Arenas: 37 .arenaprofile profiles IN HAND as data only (local copy verified, 56/58
  fields each); 0 live. 88 PropsSets decoded (web-upgrade only). Ring kit 17 GLBs
  (~30 MB, PR #351) is the only live 2K26 geometry; placed ring 121,076 tris
  (re-measured); decimation owed (rope 4,064→400/span, barricade 48,448→8,000,
  ring ≤40k). Kit dir in NEITHER deploy list at eb352e4 despite handoff claim.
- Missing arenas: 13 missing, 0 arena JSONs exist (Dynasty's Labyrinth first; spec
  exists, no dynasty_labyrinth.json). 4-vs-7 gatekeeper problem unresolved.
- Six/eight-sided rings: IN HAND in workspace, NOT in repo, NOT wired —
  sixsided_aaa/impact/bannon 864 tris each; eightsided_ring 1,140 tris;
  eightsided_cage 660 tris (fence 2.40 m vs spec 1.753 m — owner call);
  faceclub_ring 1,224 tris + faceclub_arena 7,719 tris (85% textured);
  shinobi_island_arena 2,853,124 B + ring 1,668,060 B (reskin DONE, eye-checked);
  tna_sixsided_ring.glb 1,066,044 B, 17 meshes, 1,482 tris — DECODED from TNA PS2
  (PHM/VIF); tna_sixsided_ring_lucha.glb 1,117,360 B (LUCHA rebrand DONE).
  Wiring drafts only (bannon-rings-6-8/wiring/). PRs #391 (keeper) vs #389
  (duplicate, stale base — one must close). 7 ring GLBs (~1.2 MB) NOT in either PR
  — VM git push owed. No ring size/shape picker in ArenaCustomizer.tsx.
  Owner-confirmed: only LUCHA six-sided.
- Props: 819-prop registry (823 .mcd entries / 809 with mesh, 422.96 MB .mcd;
  2,221 .dds, 738 .hkt, 278 .jsfb; 800/819 "hidden" provisional, 19 creator-known;
  12 props no .mcd). 13 weapon GLBs IN HAND in workspace (bannon-weapons-glb/glb/,
  27 MB), untextured/undecimated, not in repo, not wired. 806 props NOT IN HAND.
  0 .mcd files in workspace — conversion VM-only via tools/mcd2glb/mcd.py.
  PR #395 (registry wiring) OPEN (branch muse/hidden-props-registry-wired,
  commit 13f4a8e, 6 files, +762,731 B) — not re-verified live.
  Top props: 6058_Arena_Seats 45.59 MB, 6312_Elimination_Chamber2017 12.38 MB,
  HIAC 2065/2066/2067, 2080_Wargames_Cage, 2754_Goldberg_Backstage 7.70 MB.
  Hidden arenas (geometry NOT IN HAND): HIAC 905, TLC 888 + .propsprofile
  45 placements, WM20 slot unknown, Colosseum blank slot, WM30 no profile;
  + slotless JCW Lunacy, GM Construct. 103/222 part slots empty.
- Choosable: NO — no prop picker, no arena picker, no ring-shape picker is live.
  Blocker: merge #395 + VM .mcd→GLB batch (806) + push GLBs + BOTH deploy lists;
  VM SSH / git auth.

## 8. Images / branding

- On disk: 137 PNGs in brand dirs (309 MB total; 189 PNGs incl. resized/ 26 keepers
  + superseded-wrong-aspect/ 26). Workspace bannon-branding/ (INDEX.md + per-brand dirs).
- Per brand (of 20 surfaces each): BUC/BANNON/JPCW/LEGACY/OCTAGON/RISING 8/20;
  AWE/HOLLYWOOD/IRONDOJO/LUCHA/MAPLE/NWC/SHINOBI 4/20; SANDLOT/NETFED/PROVING 20/20
  (3 brands complete); STICKUP 1/20 (logo missing).
- 71 at wrong size (re-make set), 66 at target px (INDEX header says 62 — 4-file
  discrepancy, needs per-surface audit). 203 surfaces missing.
- Measurements: apron canvas 1024x256 (not 1024x128); 26 of the 97 keep, 71 re-make
  (older count — superseded by the 137-on-disk count above); announce-table
  real-world size still unknown.
- Choosable: NO — none wired into the game (reskin target list covers 6 arenas,
  not 17 brands). Blocker: resume in batches of 4 once HTTP 429 clears
  (STICKUP first), at target sizes, PIL-verify.
- Shows: 7 weekly shows defined (Book 5 verbatim: MONDAY NIGHT NWC, WEDNESDAY NIGHT
  SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT CORE
  UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE) — 0 shipped (no .showprofile
  + arena + reskin proven by RUN SHOW + SIM SHOW). 72/72 show images/logos made
  (7 weeklies × 3 + 17 brands × 3, PIL-verified, eye-checked) in
  bannon-universe-gm-rosters-shows/images/ — workspace only, not live.
  Other 10 brands' weekly show names: in the books per owner direction — search
  book/TXT files, do not ask owner.

## 9. Strings

- Decoded: 714,104 strings (674,030 main + 40,074 Orion), PR #227, merged
  2026-11-21. Repo assets/data/wwe2k26-sdb/ (12 .strings.json + _manifest.json).
  ENG 8,548,195 B / 112,310 keys, SHA-256 49b46193… live-verified; other 11
  languages verified by manifest size + SHA only, not recomputed (ENG only
  downloaded live). Brick BANNON_SDB2K26 appended and live (8–9 hits).
- Choosable: NO picker — lookup service, live-wired. It is the only score 2.
- Remaining gaps are joins in other systems: numbered move names absent
  ("Spear 16", "F-5 1"); team/belt-name hash joins open (hash function unknown);
  DCS line-ID→Sdb join never run (Island dialogue).
- Do NOT re-run the Sdb decode.

## 10. Decodes DONE — do not re-run (Tier 0 + Sdb)

- Tier 0 bf02, 2026-11-20, on main — all 8 files → 6 compact JSONs + brick:
  assets/creation/wwe2k26-tier0-teams.json (40 teams, SHA 1fc851b9…),
  assets/creation/wwe2k26-tier0-entrance-assignments.json (631 entrance sets, 606
  victory, 2,080 hash registry, 304 motion rows, 302 trons, SHA 738199d8…),
  assets/matchtypes/wwe2k26-match-creator-tables.json (156 configs, blob 5218a65f…),
  assets/modes/wwe2k26-universe-data.json (29 named shows, blob acb23bbb…, 216,319 B),
  assets/modes/wwe2k26-mygm-stars.json (479 stars, 63 phrases, blob 5db15911…),
  assets/data/wwe2k26-tier23-tables.json (31 tag finishers, 74 gameplay-group sections),
  brick tools/bricks-2k26/BANNON_2K26_TIER0.html (146,239 chars, blob b3912ad9…).
  Raw .jsfb inputs NOT in repo — VM-only at /data/2k/extracted/2k26-subsets/bakedfile02/
  on the Oracle VM. CharProfileTable.jsfb deliberately not re-decoded (14,999 records
  live only in VM workdir ~/workspace/bannon-2k26-movesets/out/).
- Sdb, 2026-11-21, PR #227 — see §9.
- Island/Orion, 408 .jsfb → 637 KB compact tables — see §1 #12.
- What is NOT decoded and NOT in hand: 7 unknown CAKs (bf51/56/57/60/61/80/100,
  95.94 GB stored, 87.6% of all CAK bytes) + 15th Steam CAK (~12 GB); 8 arena .caks
  (1,391,560,722 B total) FDIR-locked, Aurora only (Aurora dir
  bannon-sdks/modding-tools/aurora-cak-foundry/ EMPTY; GitHub release URL HTTP 404;
  no Windows host; Wine absent); ERAS resume COMPLETE 1,588,452,459 B, sha256 b7117bcf…,
  unrar t all OK — 24 .arenaprofiles + .sharesdb extracted, no standalone ERAS.cak
  file in workspace.
- VM disk was 100% / 3.6 MB free on 2026-11-20 — re-check before any extraction.

## 11. Append / wiring status (the single biggest gap)

- Live on main (verified by full download + grep): 5 append_bricks.py bricks +
  Create-Show, Create-Arena, Shows, GodWithin Island, Sdb.
- NOT appended: Tier 0 brick (in none of the three append scripts),
  the four modes bricks, BANNON_2K26_CREATION, BANNON_RING_NSIDED,
  BANNON_HIDDEN_ASSETS.
- Append marker bug (confirmed by grep): append_bricks.py builds markers from
  filenames (underscore) but bricks use spaces — running it unpatched would
  double-append the 5 live bricks. Second bug: old CREATION marker is a prefix of
  the already-appended CREATION_EXT header, so the CREATION brick would be skipped
  forever. Workspace fixes ready (not merged, not live):
  bannon-show-mode-wiring/ (patched append_bricks.py, append_bricks_creation.py,
  append_bricks_modes.py, new append_bricks_showmode.py, BANNON_SHOW_MODE_WIRING.html
  42,566 B, BANNON_HIDDEN_ASSETS.html, test_show_mode_wiring.cjs 119/119,
  test_append_simulation.py 15/15, RUN_SHEET.md) and
  bannon-universe-gm-rosters-shows/ (BANNON_UNIVERSE.html 79 KB, BANNON_GM_MODE.html
  78 KB, BANNON_ROSTERS.html 75 KB, test_bricks.cjs 50 passed) and
  bannon-universe-sim.js / bannon-gm-season-engine.js / bannon-career-mode.js /
  bannon-godwithin-island.js (test-wiring-bricks.cjs 116 passed, 0 failed).
- Tier 0 JSONs 404 live (assets/creation/wwe2k26-tier0-teams.json,
  assets/modes/wwe2k26-universe-data.json,
  assets/matchtypes/wwe2k26-match-creator-tables.json); exception:
  assets/modes/wwe2k26-mygm-stars.json served 200, 45,868 B.
  Tier 0 JSON dirs are in NEITHER deploy list (build_deploy_tree.py WHOLE_DIRS /
  SMALL_DIRS nor scripts/bundle_apk_assets.cjs).
- Blocker for all of it: no local Bannon checkout / no gh auth in this sandbox —
  a VM/git-authed lane must execute bannon-show-mode-wiring/RUN_SHEET.md
  (checkout web-upgrade → CHECKPOINT → branch → apply patches → --check →
  run 4 scripts in order → grep verify → harness gates → PR vs web-upgrade →
  main sync → redeploy → fresh phone_play census).
- Open PRs (~27, zero reviews on every queue PR): #387 desk fix (closest to
  mergeable), #392 gap-5 rebrands, #393 Audio v5, #395 hidden-props registry,
  #394, #388/#198/#386 (dirty = conflicts, VM rebase), #130/#148/#147 (animation
  gates), #382 TNA draft, plus older #116/#118/#120/#121/#123/#140/#144/#166/
  #229/#237/#241/#270/#272/#359. Merged into web-upgrade (not main) since eb352e4:
  #352, #356, #358, #369, #371 (broken on arrival, field-name mismatch), #372,
  #374, #375, #376, #384 (landed paths unverified, 429), #385, #390, #391.
  #389 rings duplicate — close one of #389/#391.

## 12. Critical path (in order)

1. Fix append marker bug + add Tier 0 brick to the append list (patches ready in
   bannon-show-mode-wiring/).
2. Run the append (modes ×4, creation ×1, Tier 0 ×1, new show/mode bricks) on a
   muse/web-upgrade checkout; grep-verify; deploy-tree check in BOTH lists.
3. Sync web-upgrade → main, redeploy, fresh phone_play census.
4. Wire Tier 0 values into Universe, match types, stables, MyGM and prove each
   with a live match/week — moves systems 2, 7, 19, 20 from 1 to 2.
5. Build the Bannon-original missing systems (Wizard, Draft, Watch Show, MyGM
   season engine, Story Mode chapters, MyFACTION offline play, Tournament live play).
6. Extract the genuinely missing files (VM, disk-gated — cheapest first: GhostWriter
   22 files ~500 KB, the four subtitle files, GameTypeData, MusicList, MyStats).
7. Land the 135 decoded mod-pack clips; merge queue; Aurora + Windows host for the
   8 arena .caks; 7 unknown CAKs one at a time; remaining clip decodes; 806 props.
8. Re-score with this same method after each phase. 100% = every one of the 28
   systems scores 2 (values decoded + wired + playable in the hosted build) for
   systems replicable offline; live-service-only systems score as "Bannon offline
   equivalent shipped"; every promotion has a show (.showprofile + arena + reskin)
   that RUNs and SIMs on the hosted build.

## Sources

- bannon-2k26-percent-to-100.md (fresh audit 2026-11-22 evening; note §0/§4 counts
  corrected here per the recount — 13/28 → 17/28, 0 at 2 → 1 at 2)
- bannon-show-mode-systems-100.md (28-system audit + wiring + play harness, 2026-11-23)
- bannon-career-gm-universe-100.md (Career/GM/Universe inventory + wiring bricks, 2026-11-23)
- bannon-show-mode-audit-28.md, bannon-show-mode-wiring.md + bannon-show-mode-wiring/,
  bannon-show-mode-play.md + bannon-show-mode-play/, bannon-missing-tier0-sdb.md,
  bannon-universe-gm-rosters-shows/ (BANNON_SHOWS_WIRING.json, rosters-from-books.md)
