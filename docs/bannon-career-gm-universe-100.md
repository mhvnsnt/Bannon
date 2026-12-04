# Bannon — Career / GM / Universe to 100%

Date: 2026-11-23 (inventory lane, 2026-11-22 evening).
Repo: mhvnsnt/Bannon (private). Main head eb352e4 (PR #357); muse/web-upgrade head 2ce41ce0 (PR #390).
Owner order: inventory EVERY WWE 2K26 file/system for GM Mode, Universe Mode, and MyCareer/MyRISE in hand vs missing, for Bannon.

Definitions (do NOT conflate):
- **Story Mode** = Showcase renamed, OTTR books, 136 matches. Its own system, not Universe, not MyGM, not MyRISE.
- **God Within mode** = its own mode; Island is PART of God Within (Island brick loads inert, ENABLED=false).
- **Career Mode** = renamed WWE 2K26 MyCareer/MyRISE, pick ANY character MDickie style, plays like 2K26 first, then re-skinned to OTTR.

Scoring rule (same as bannon-show-mode-systems-100.md): 2 = values decoded + wired into the playable build + playability proof. 1 = structure inventoried + registry and/or brick exists (values may be decoded in repo but not wired — still 1). 0 = no structure in Bannon and/or no source in hand. Decoding alone never scores 2.

Sources read first for this inventory: bannon-show-mode-systems-100.md (28-system audit, 2026-11-23), bannon-universe-gm-rosters-shows.md + bannon-universe-gm-rosters-shows/BANNON_SHOWS_WIRING.json (rosters/GM lane, 2026-11-23), bannon-story-mode.md, bannon-2k26-show-universe-island.md (§1.2 28-system table, 2026-11-22), bannon-show-mode-audit-28.md, bannon-missing-tier0-sdb.md (Tier 0 + Sdb verification, 2026-11-22). Tier 0 and Sdb decodes were NOT re-run — they are done.

## 1. INVENTORY

### 1.0 Headline counts

28-system baseline (bannon-show-mode-systems-100.md §1–§2, confirmed by bannon-show-mode-audit-28.md):
- Score 2: **1 of 28** — String DBs only.
- Score 1: **16 of 28**.
- Score 0: **11 of 28**.
- Structure (score >= 1): **17/28, ~61%**.

Per-mode inventory counts (this lane's grouping of the 28):

| Mode group | Systems | Score 2 | Score 1 | Score 0 |
|---|---|---|---|---|
| GM Mode (§1.1) | 1 (MyGM) | 0 | 1 | 0 |
| Universe Mode (§1.2) | 9 | 0 | 6 | 3 |
| MyCareer / MyRISE (§1.3) | 2 (+4 shared/supporting) | 0 | 2 (+2 shared at 1) | 0 (+2 shared at 0) |
| Story Mode / Showcase (§1.4) | 1 (+2 supporting) | 0 | 1 (+1 supporting at 1) | 0 (+1 supporting at 0) |
| God Within / Island (§1.5) | 1 | 0 | 1 | 0 |
| Shared infrastructure (§1.6) | 4 (Sdb, Championships, Match types, Stables — counted once in Universe above where they belong; Sdb is the only 2) | 1 | 3 | 0 |
| Out of scope for this inventory (rest of the 28) | 8 (MyFACTION, Tournament, Jukebox, MyStats, Director, Post effects, Hide/culling, Tutorials, Community Creations, Online — see §1.7) | 0 | 3 | 5 |

Note on double-counting: Championships (#18), Match types (#19) and Stables (#20) are listed under Universe Mode because Universe is their primary consumer; they also feed GM/Career. Sdb (#28) is shared infrastructure and is the single score 2. The per-mode rows above sum to 28 only when the shared/supporting systems are counted once — see §1.7 for the full 28 reconciliation.

### 1.1 GM Mode

#### 1.1.1 MyGM — score 1 (values partly decoded, not wired; NO season-sim function exists)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | 44 files, **30 distinct tables**. 50-week default season, 10 new match rules, 8 new match types, 11 new PLEs, intergender matches, 5/6/8-way + multi-man tags, Power Cards for PvP (toggleable), 3 new playable GMs, custom championships online, roster ~20–35 per brand. |
| Tables named (20 of 30) | Brands, Booking, Dramas, PowerCards, Perks, SuperstarPerkLibrary, ShakeUps, Scouting, Trades, HallOfFame, Logistics, Managers, CommissionerGoalData, DCGs, stars, AI, AIModelData, BeltsData, Params, RootTable. Source: `bannon-universe-gm-rosters-shows/BANNON_SHOWS_WIRING.json` `mygm.tablesNamed` (20) / `tablesTotal` 30 / `tablesUnnamedCount` 10. |
| Tables unnamed (10 of 30) | NOT in hand — do not invent. Read them from the repo registry, not from this file. |
| Decoded IN HAND (repo, main) | `assets/modes/wwe2k26-mygm-stars.json` — **479 stars + 63 star phrases**, 45,863 chars, blob `5db15911…`, live-served 200, byte-identical to repo. Source file `GMMode/stars.jsfb` (59 KB, bf02, Tier 0) + `GMMode/DCGs/` (Tier 0). Decoded 2026-11-20, lane `bannon-2k26-boltin/pull-tiers`, report `docs/2K26-PULL-TIERS.md`. |
| Decoded IN HAND, names NOT in hand | Star NAMES: 0 of 479 in hand (counts decoded, names are hashes/IDs — the name join against Sdb is open). DCG phrases beyond the 63 star phrases: not decoded in hand. |
| Missing — still needs extraction (VM, walker) | `GMMode/Dramas/` table — `GhostWriter/MyGM/Dramas/MyGMDramasTable.jsfb`, **358,372 B**, values inside unextracted `.jsfb`. PowerCards 70 KB (values; 0 cards wired). Perks + SuperstarPerkLibrary, ShakeUps, Scouting, Trades, HallOfFame, Logistics, Managers, CommissionerGoalData, DCGs (beyond star phrases), AI/AIModelData, BeltsData, Params, RootTable — all values inside unextracted `.jsfb`, still missing. |
| Missing — no function anywhere | **Zero season-sim function.** No Bannon GM system built. No budget/currency values exist in any source in hand — the workspace GM brick REFUSES to invent a budget (null until decoded or owner-set). No 50-week season engine, no Power Card play, no Trades/Scouting/ShakeUps logic. |
| Structure in hand | Registry `assets/modes/wwe2k26-modes-registry.json` (16.5 KB, MyGM 30 tables); modes brick `tools/bricks-2k26/BANNON_2K26_MODES.html` (13.3 KB) — live on main. |
| Workspace draft (NOT merged, NOT live) | `bannon-universe-gm-rosters-shows/BANNON_GM_MODE.html` (78 KB, `window.BANNON_GM_MODE`): MyGM 30-table structure, 50-week season, confirmed GMs + managers, budget (refuses), draft, season start (refuses with blockers). Regenerated from `BANNON_SHOWS_WIRING.json` by `build_bricks.py`. Tests: `node test_bricks.cjs` 50 passed / 0 failed across all three bricks. |
| Bannon GM facts (books, NOT 2K) | Named GMs in all 17 book TXTs: **only 2 people** — Cody "Corduroy Kid" Callahan (GM of UNLOCKED / The Core; the ONLY weekly with a named GM) and Hall Nighter (GM of the Island's booking, no weekly show). 8 of 9 weeklies have NO named GM. 7 Show Runners / Managers + Executive Liaisons are a DIFFERENT job in the books' own words — Manager ≠ GM. Full tables with file+line citations: `bannon-universe-gm-rosters-shows/rosters-from-books.md` (454 lines). Owner calls owed: GMs for 8 of 9 weeklies; era snapshot for rosters (Bk3 / Bk4 / Bk5-Act-I / Bk5-post-Crash / Bk5-pt2) — sim/season cannot run until one is picked; 13 people are on two-plus rosters across eras. |
| Bannon rename | General Manager → Promoter (`docs/2k26-boltin-modes/RENAMES.md`). |
| What moves it to 2 | (1) Decode Dramas + remaining GMMode tables (VM, walker). (2) Append Tier 0 brick (see §1.6.4). (3) Wire the 30 tables into a Bannon GM system (50-week season, Power Cards toggleable, GMs as Bannon Promoters). (4) Prove a season week books, plays, and advances. |

### 1.2 Universe Mode

#### 1.2.1 Create-A-Show (9 sections) — score 1

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | Shows are made INSIDE Universe, not in the Creation Suite. 9 sections: Show Details, General Manager, Participants, Number of Matches, Match Table, Edit Championships and MITB, Edit Divisions, Edit Power Rankings, Day. Source files: `CreateShow/` **42 files** + `ShowPresentation.jsfb`. |
| In hand | Brick `tools/wwe2k26/bricks/BANNON_CREATE_SHOW_2K26.html` — live on main (10 hits); editor mirrors all 9 sections; `.showprofile` Bannon-defined, 19 fields (`tools/wwe2k26/showprofile_parser.py`, `test_show_logic.cjs` 48 checks); RUN SHOW plays match 1 live through the real fight engine; SIM SHOW resolves through the Universe sim. React `ShowCreator.tsx` (6 sections, PR #170 merged) is a SECOND, unmerged creator — the two creators are not merged. |
| Missing — still needs extraction | `CreateShow/` 42 files + `ShowPresentation.jsfb` + `UI/Screens/CreateShow/CreateShow_Screens.jsfb` (13,104 B) + `UI/Projects/CreateAShow/create_show_select_theme.jsfb` — catalogued, NOT extracted. Check bf02 first (its `CreateShow/` dir was catalogued-empty); else bf01/bf03 subset pull, disk-gated. |
| Missing — nothing to extract | No `.showprofile` format exists in 2K (custom shows live in save data) — Bannon's format is Bannon-defined. |
| Missing — not shipped | 0 of 7 weekly shows shipped as proven RUN/SIM shows. 10 brands still lack a weekly name (AWE, BANNON, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING). |
| Bannon shows in hand (books) | 9 weeklies verified in the books (7 Book-5 verbatim + UNLOCKED Wed/The Core + CIPHER Fri/JPCW). Full table in bannon-universe-gm-rosters-shows.md §2. 72/72 show images/logos made (7 weeklies × 3 + 17 brands × 3, PIL-verified, eye-checked) in `bannon-universe-gm-rosters-shows/images/`. |

#### 1.2.2 Universe (167 story actions) — score 1 (decoded in repo, NOT wired)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | 558 Universe files; **167 distinct UNI_Action story actions**; 4 screens + draft/show-presentation/edit-superstar. `Universe/DataTables/UniverseData.jsfb` (238,456 B, bf02, Tier 0). |
| Decoded IN HAND (repo, main) | `assets/modes/wwe2k26-universe-data.json` — 216,041 chars, **29 shows, all named as real strings** (Custom PLE, NXT New Year's Evil, SNME 38, Royal Rumble…), 24 top-level sections keys + 13 nested (source had 36 sections; f21 appears in both — presentation split, not a gap). Blob `acb23bbb…`, identical on main and web-upgrade. Report `docs/2K26-PULL-TIERS.md`. |
| Names in hand — RECONCILIATION NOTE | The Tier 0 re-count says all 29 show names are real strings in the JSON. The rosters lane (`BANNON_SHOWS_WIRING.json` counts: `wweUniverseShowsNamed` 4, `wweUniverseShowsUnnamed` 25) carried only 4 names into its own registry — that is a lane-carry gap, NOT a decode gap. Do not quote "25 show names missing" as a decode fact; read the 29 names from `assets/modes/wwe2k26-universe-data.json`. |
| UNI_Action names in hand | **Only 5 of 167 named**: Disrespect, Ambush, Attack, Brawl, Reversal. **162 unnamed** — NOT in hand; read `assets/modes/wwe2k26-modes-registry.json`, do not invent. |
| Missing — still needs extraction (VM, bf01) | `Subtitle_Universe.jsfb` **118 KB** (bf01) — story text for the 167 actions. |
| Missing — not wired | Tier 0 brick is in none of the three append scripts; `assets/modes/wwe2k26-universe-data.json` 404s live. Values not wired into `BANNON_UNIVERSE` (rivalries, divisions, power rankings as data). No full-Universe-week play proof. |
| Structure in hand | Registry `assets/modes/wwe2k26-modes-registry.json` (16.5 KB); modes brick live; `BANNON_UNIVERSE` engine (rivalries, `applyResult` title changes, `playMatch`, sim `simMatch`/`applyResult`, records/momentum/titles). Play harness: full Universe week (7 shows + 1 PLE, THE CRASH) 38/38 matches resolved, advanceWeek 1 → 2 — SIM-ONLY as a week; live play is per-show via RUN SHOW. |
| Workspace draft (NOT merged, NOT live) | `bannon-universe-gm-rosters-shows/BANNON_UNIVERSE.html` (79 KB, `window.BANNON_UNIVERSE`): weekly shows, 19-field show profiles, booking, rivalries via UNI_Action, draft (max 8), sim (refuses while roster is TBD). Rivalry accepts only the 5 named UNI_Actions and refuses others citing the 162 unnamed. |

#### 1.2.3 Universe Wizard — score 0

| Item | Status |
|---|---|
| Score | **0** |
| In hand | NOTHING. Universe module has venues capacity/gate only. |
| Missing — whole system | Pick weekly shows + PLEs, assign superstars + champions, choose start month. No 2K code for it exists in the files — Bannon-original build on the 2K26 structure, AFTER UniverseData is wired. |
| What moves it to 2 | Build Bannon-original; prove by running the wizard end-to-end and starting a Universe from its output. |

#### 1.2.4 WWE Draft — score 0

| Item | Status |
|---|---|
| Score | **0** |
| In hand | NOTHING. **No draft/trade function anywhere** in Bannon. |
| Missing — whole system | Trade superstars between show rosters over an entire week; create, edit, or remove drafts; **max 8 drafted per playthrough**; draft rules/timeslot customisable or removable. Bannon-original build on the 2K26 structure, after UniverseData is wired. |
| Closest available (NOT a Draft) | `BANNON_UNIVERSE.sign()` free-agent re-signing (proven PROVING → BUC) — a signing, not a Draft. Workspace draft brick `BANNON_UNIVERSE.html` enforces max 8 then refuses the 9th (test-verified), but no live draft exists. |
| What moves it to 2 | Prove a draft moves a superstar between shows and rosters update everywhere. |

#### 1.2.5 Watch Show mode — score 0

| Item | Status |
|---|---|
| Score | **0** |
| In hand | NOTHING. No Watch Show code. |
| Missing — whole system | Watch an entire show as a pure sim experience. Bannon-original build on the sim (`simMatch`/`applyResult`). |
| What moves it to 2 | Prove a full show watches through to results. |

#### 1.2.6 Promos (11 files) — score 1

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | 11 files: Self, Callout, SelfPromoInterrupt, IssueOpenChallenge, AcceptOpenChallenge, PostMatchInterview, PostMatchInterviewInterrupt + Talk screens (`Features/MyCAREER/Promo/`). New in 2K26: Self-Promos (turn hero/heel, switch division, set challenges, leave a show); Call-Out/Interrupt (challenger picks match type or title, champion picks a show for title matches). |
| In hand | Structure wired in modes brick (live). |
| Missing — still needs extraction (VM, bf01) | `Subtitle_Promo.jsfb` **329 KB** — the biggest subtitle file, still missing. Self-Promo / Call-Out / Interrupt types not built as systems. |
| What moves it to 2 | Extract + decode Subtitle_Promo; build Self-Promo + Call-Out/Interrupt types; prove a promo plays with real subtitle text and its effect lands in Universe. |

#### 1.2.7 Match types (33) + rules — score 1 (decoded in repo, NOT wired)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | 33 match types, 15 win conditions, 16 rule settings, 5 env settings, 11 minigames. |
| Decoded IN HAND (repo, main) | `assets/matchtypes/wwe2k26-match-creator-tables.json` — **156 configs**, definitions 3 groups, definition_groups_f4 17, f5_hashes 16. Blob `5218a65f…`. Source `MatchCreator/MatchCreatorTables.jsfb` (73,280 B, bf02, Tier 0). Registry `assets/matchtypes/wwe2k26-match-types.json` (22 KB); brick `BANNON_2K26_MATCHTYPES.html` (9.4 KB) live. |
| Missing — still needs extraction (VM, bf01) | Config→type mapping needs `GameTypeData.jsfb` (bf01, not extracted). Definition hashes are NOT FNV-1a-32 of known names (0/36 tested). |
| Missing — not wired | Values not wired (Tier 0 brick not appended). Live play is 1v1 only; other 32 types sim-only. |
| What moves it to 2 | Wire Tier 0 values; extract GameTypeData; prove each type plays live, not just sims. |

#### 1.2.8 Stables / tag teams — score 1 (decoded in repo, NOT wired)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | `Stable/TeamsTable.jsfb` (14,608 B, bf02, Tier 0). |
| Decoded IN HAND (repo, main) | `assets/creation/wwe2k26-tier0-teams.json` — 9,329 chars, **40 teams**, `_meta.generated 2026-11-20`. Blob `1fc851b9…`. |
| Names in hand | **0 of 40 team names** — counts decoded, names are hashes; team-name hash join open (hash function unknown; Sdb strings now available to join against). `StableAnnounceStrings` still missing. |
| Missing — not wired | Values not wired into any team/stable system; Tier 0 brick not appended; JSON 404s live. Bannon-original `formTeam`/`seedTeams` work, 2K26 values do not. |
| What moves it to 2 | Append Tier 0 brick; solve the team-name hash join against decoded Sdb; wire the 40 teams into Universe/divisions + tag-team play; prove a tag team defends/plays as a team. |

#### 1.2.9 Championships + MITB (99 belts) — score 1

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | 99 belts, 12 logo groups; up to 8 championships per show, 2 MITB briefcases; improved MITB cash-ins in 2K26. |
| In hand | Registry `assets/creation/wwe2k26-championship-registry.json` (20 KB): 99 belts, 12 logo groups; brick `BANNON_2K26_CHAMPIONSHIPS.html` (12.1 KB) live; `setChampion`/`champion`; CAC editor with canvas belt preview (procedural stand-in, labeled); `renderBelt3D` placeholder. Bannon championships: 12 named in the books (full JPCW 7-title table Bk3:66–72 with in-book revision; AWE World Heavyweight lineage; Unified Title; Level 99 title unnamed; Mayan Title Belt explicitly "not a title… it is a Key"). |
| Missing — join open | Belt names available via Sdb but hash join open. |
| Missing — still needs extraction | Belt art/geometry **2.3 GB** in bf01/02/03, not extracted. No MITB cash-in flow. Belt 3D is a procedural placeholder. |
| What moves it to 2 | Solve belt-name hash join; extract belt art/geometry; build MITB cash-in flow; prove a title changes hands live with real belt art. |

### 1.3 MyCareer / MyRISE (Career Mode)

Career Mode = renamed WWE 2K26 MyCareer/MyRISE. Pick ANY character, MDickie style. Plays like 2K26 first, then re-skinned to OTTR. It is NOT Story Mode (books) and NOT God Within.

#### 1.3.1 MyRISE — score 1 (structure only; chapter contents missing)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | **2,451 CurrentYear files** + CareerChapters + CareerPivotalChoiceOverride (M/F) + Prototype 26 + PreviousYear 24 + CareerHUB/InGame screens. 2K26: **2 new division-based storylines** where heel/babyface decisions impact the MyPLAYER "like never before" as part of their comeback story; keep playing after the main stories, more unlockables/achievements. |
| In hand | Structure wired in modes brick (live); maps onto `BANNON_CAREER` + `BANNON_STORY` Acts. File counts inventoried, not decoded. |
| Missing — still needs extraction (VM, disk-gated) | Chapter contents inside unextracted `.jsfb` — ALL of them. No MyRISE career path playable. The 2 division-based storylines exist only as a structural mapping; no chapter values, no pivotal-choice values. |
| Missing — still needs extraction (VM, bf01) | `Subtitle_Career.jsfb` **19 KB** (bf01). |
| Missing — Bannon side | No pick-any-character career path built; no heel/babyface decision engine wired to 2K26 chapters; no "keep playing after the main stories" loop. `BANNON_CAREER` exists as an engine target only. |
| What moves it to 2 | Extract + decode chapter contents (VM, disk-gated); map onto `BANNON_CAREER` + `BANNON_STORY` Acts as the 2 division-based storylines (heel/babyface decisions); prove a career chapter plays start to finish with its pivotal choice. Note: do NOT count book matches as MyRISE values — Story Mode (§1.4) is a separate system. |

#### 1.3.2 Performance Center (13 drills) — score 1 (career training; list only)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | **13 drills** (26 files): OUNCE_SJC_Tutorial, PC_BigSlams, PC_Final, PC_FreePlay, PC_Grabs, PC_HighFlying, PC_IQuit, PC_Running, PC_SpecialTechs, PC_Strikes, PC_TechWrestling, PC_ThirdPerson, PC_Weapons + Master + DrillsList. |
| In hand | List wired in modes brick (live); maps onto `BANNON_WARM`/training. The 4 Bannon training minigames that play are NOT the 13 2K26 drills. |
| Missing — still needs extraction | Drill contents missing (all 13). |
| What moves it to 2 | Extract drill contents; wire the 13 drills into `BANNON_WARM`; prove each drill plays as the 2K26 drill. |

#### 1.3.3 Career-supporting systems (shared — scored in their own sections)

| System | Score | Career relevance | Status |
|---|---|---|---|
| Promos (§1.2.6) | 1 | Career promos live in `Features/MyCAREER/Promo/` | Subtitle_Promo 329 KB missing |
| Cutscene engine (§1.4.2) | 1 | Career RTR cutscenes | Assembly contents missing |
| GhostWriter (§1.4.3) | 0 | Career story authoring | All 22 files missing |
| MyStats (§1.7) | 0 | Career stats/records | `MyStats_Database.db` 139 KB missing |

### 1.4 Story Mode (Showcase renamed)

Story Mode = Showcase renamed, OTTR books, 136 matches. NOT Universe, NOT MyGM, NOT MyRISE.

#### 1.4.1 Showcase → Story Mode — score 1 (Bannon content base verified; 2K values missing)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | 2K26 "Punked": **89 files (56 distinct)**: `PNK000/PNK010/PNK020…` (one file per chapter/match) + `ShowcaseMaster` + `ShowcaseModeConfig`. Per-chapter structure: intro cutscene / documentary footage → match with objectives → post-match cutscene → unlock → next chapter. Plus Fantasy Warfare (dream matches vs Legends) and custom Showcase Gauntlet. |
| In hand — 2K side | Path registry ONLY. Modes brick lists Showcase (89 files / 56 distinct), brick live. **Correction:** "89 files in hand" is overstated — no `.jsfb` binary parsed; `Features/Showcase/` does not exist in the repo on main or web-upgrade. |
| Missing — 2K side, still needs extraction/decode | `ShowcaseMaster` / `ShowcaseModeConfig` VALUES missing. `Subtitle_Showcase.jsfb` **17 KB** (bf01) missing. |
| Missing — 2K side, NO source anywhere | **2K22–25 Showcase files: zero anywhere** (repo, workspace, mods). Owner direction is to pull ALL Showcase modes exactly then reskin; only 2K26's registry exists. Acquisition path: own the games on Steam + Aurora/jsfb extraction; no public ShowcaseMaster parser exists (`docs/2k26-boltin-modes/COMMUNITY_SOURCES.md`). Or record the rebuild-schema decision if acquisition is deferred. |
| In hand — Bannon content base (verified) | Books FOUND in repo root on main and grepped: **18 `.txt`, 36,653 canonical lines, 136 verified matches** (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0 matches / 1 boss encounter). Exceeds all five WWE Showcases combined (88 slots) by 48. Chapter schema `STY_Bx_yyy` allows it. Source: `bannon-missing-txt-showcase.md`. CONFLICT NOTE (bannon-show-mode-systems-100.md §7): the play lane could not find "136" in the story-mode records and documented a floor of 27 named entries / ≥34 playable matches — re-grep `~/workspace/bannon-ottr-txt/` and count directly before quoting 136 or 34 again. Story Mode stays score 1 / BLOCKED either way. |
| Missing — Bannon side | No `StoryMaster`, no `StoryModeConfig`, no chapter files (`STY_B1_000…`), no subtitles (`Subtitle_Story.jsfb`), no objectives engine. Modes-hub entry still says Showcase, not Story Mode. `CUTSCENES.json` does not exist on main or web-upgrade; `assets/story/` absent on main. Live play is 1v1 only — multi-man chapters sim-only until live multi-man lands. |
| Bannon mapping (one-for-one) | `PNKxxx` → `STY_Bx_yyy` chapter files; `ShowcaseMaster` → `StoryMaster` (chapter list, order, unlock chain, book/chapter source file+line); `ShowcaseModeConfig` → `StoryModeConfig`; documentary footage → book text (cleaned) + in-engine cutscenes; Fantasy Warfare → book dream matches ONLY where named (none named in summaries — GAP); Showcase Gauntlet → Labyrinth Gauntlet (Book 4) + Tower of Babel 7-stage (Book 2) + THE CRASH / King of the Pit brackets. Full plan: `bannon-story-mode.md`. |
| Owner questions open (do NOT invent) | Life in Limbo Match rules; Tag Match of Isolation rules; Zero Point's death (Bk2 crane match) vs his later appearances; 4-vs-7 gatekeepers (Bk4); Tower identity (Bk2 vs Bk4); War Games team split / win condition at 50; Book 7 existence; preface files before Book 1. |
| What moves it to 2 | Build `StoryMaster` + `StoryModeConfig` + `STY_B1_000…` chapter files as data (one per book match, objectives from the TXT, pick-a-character variants); rename the modes-hub entry Showcase → Story Mode; prove Book 1 chapter 1 live (objectives pass, RTR cutscene plays, unlock lands). Score per book — 136 chapters is a multi-book program. |

#### 1.4.2 Cutscene engine (12,728 files) — score 1 (refs only; Story/Career RTR dependency)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | CutsceneAssembly 3,610 files + CdefDatabase + CsaDatabase + Lights 246 + Sequences 19 + ListData 35 (Cutscene/ total 12,728 files). |
| In hand | Refs wired in modes brick (live). Adjacent (not 2K values): VO/music picks landed (Kokoro-82M, Qwen3-TTS, Gemini Flash TTS; ACE-Step 1.5, Stable Audio) for Bannon-original cutscenes. |
| Missing | Assembly contents missing. Story Mode RTR cutscenes have no engine path yet. Largest remaining pull in this scope. |
| What moves it to 2 | Extract assembly contents (VM, disk-gated); wire the assembly player into Story Mode RTR cutscenes; prove one book cutscene plays in-engine. |

#### 1.4.3 GhostWriter story system (22 files) — score 0 (highest-value missing piece for God Within story work)

| Item | Status |
|---|---|
| Score | **0** |
| 2K26 source | 22 files — CameraPresets, CameraZooms, Cameras, Costumes, GlobalFlagOption, HubPresets, Locations, MatchIDs, StorySystemAnimations; Talk DataTables; MoveSlotPresets. ~500 KB, bf01. |
| In hand | Documented table structure ONLY. Referenced in `assets/modes/wwe2k26-modes-registry.json`. |
| Missing | **All 22 files missing entirely.** |
| What moves it to 2 | Extract + decode the 22 files first (small, VM); only if extraction fails, build the Bannon equivalent on the documented table structure; prove a GhostWriter-driven story beat plays in God Within. |

### 1.5 God Within / Island

God Within is its own mode; the Island is PART of God Within, not a separate mode (owner rule, 2026-11-20; `docs/ISLAND_FOLDIN_MAP.md`). No Island menu entry, no Island mode select.

#### 1.5.1 The Island / Orion (808 files) — score 1 (registries + rewards decoded; quest/rank/tower values missing)

| Item | Status |
|---|---|
| Score | **1** |
| 2K26 source | **808 files** — Worlds 127, Quests 21, Challenges 4, Events 3, Ranks 3, TowerMode 3, Matches 2, Rewards 2, SuperstarRegistry 2, CASPartsRegistry 4, Props 19, GameObjects 7, StateMachine 8, UI 178, Features/Orion 396; 12 Orion screens; `*_Orion.sdb` per language. Full path list: `assets/data/godwithin/island-files.txt` (896 paths incl. dupes). 2K26 Island: 3 factions (Tradition/Cody, Shadows/Rhea, Anarchy/Punk), 3 Chapters, quest-givers are WWE Superstars, Chapter 1 final quest Island Wrestler's Court (1,500 rep in all Orders), prestige Recruit → Disruptor → Blueprint → Legend, Towers small/medium/large, MyTAG, Seasonal Ranked Play (Bronze 4 → Platinum 1), Ringside Pass. |
| Decoded IN HAND (repo, main) | `assets/data/godwithin/island.json` + `assets/data/godwithin/island/` (**637 KB** compact tables) from **408 `.jsfb` decoded** (12 from bf02 + 396 from bf03, 1.7 MB; branch `muse/island-jsfb-content`). Registries **12/12 done**. `OrionRewards.jsfb` — **861 rows** (type 8 = 113/113 CAS-part join, type 11 = 17/17 weapon-prop join, type 10 = 5/6 superstar rewards = charIds 1465–1469, the five Chapter 1 quest-reward unlocks, all named: Bobby Newton 1465, Marshall Thompson 1466, Odette Beaumont 1467, Dahlia Hex 1468, Delilah Hex 1469). Quests 24 rows + QuestMessages 34 rows (speakers verified 34/34, incl. CM Punk 312, Rhea Ripley 816, Cody Rhodes 1025, Liv Morgan 734). 251 DCS scene files; faction assignment corrected by DCS speakers. |
| Dialogue IN HAND (via Sdb, §1.6.1) | Island dialogue words NOW available: `ENG_Orion.strings.json` 557,876 B, 6,679 strings × 6 languages = 40,074. Sdb decode unblocks Island dialogue words — do NOT re-crack. |
| In hand — Bannon side | Brick `BANNON_GODWITHIN_ISLAND` v1.0.0 — **live on main** (13 hits): 30 walkable zones, 16 quests, harness BFS 127/127 pass. Island brick loads inert, ENABLED=false (per task definition — God Within owns it). |
| Missing — NO SOURCE in any extracted subset | Quest `Story_*.jsfb` (**16**) — quest names come from the public guide, name→Story_-id mapping NOT established by any decoded file. `QuestStoryLines.jsfb`, `Orion/Ranks/*`, `Orion/Prestige/*`, `*XPDataTable.jsfb`, `Orion/TowerMode/*`, `Orion/Events/*`, `Orion/Badges/*`, `Orion/Boosts/*`, `Orion/ModsAndStips/*` — all NO SOURCE. `Subtitle_Orion.jsfb` not found anywhere (searched local bf02-full, bf01–bf03, whole VM tree). |
| Missing — stand-ins in the brick | Towers/factions in the brick are Bannon-assignment stand-ins (5-node towers, numeric faction assignment). Zones resolve 5 exact / 25 via fallback onto LIFE's 6 places; quest objectives are Bannon stand-ins. |
| Missing — live-service parts need offline equivalents, not server replication | MyTAG → local co-op tag (engine follow-up); Seasonal Ranked Play → local seasons + leaderboards in localStorage; Ringside Pass → offline reward track; shops → `LIFE.buy` / `LIFE.stock` (already the fold-in mapping). |
| What moves it to 2 | Wire Orion strings into Island quest dialogue; pull the NO SOURCE files (further CAK extraction, disk-gated); replace stand-ins with real values where files earn them; build offline equivalents for MyTAG / Ranked / Ringside Pass; prove walk the full 30-zone path (BFS 127/127 stays green) + complete a Chapter 1 questline per faction + earn a reward unlock through play. |

### 1.6 Shared infrastructure (feeds GM, Universe, Career, Story, God Within)

#### 1.6.1 String DBs (Sdb, 12 + 6 Orion) — score 2 (the ONLY score 2)

| Item | Status |
|---|---|
| Score | **2** |
| Decoded IN HAND (repo, main) | `assets/data/wwe2k26-sdb/` — 12 `.strings.json` + `_manifest.json` (6,564 B, blob `10b3a66b…`): ENG 8,548,195 B / 112,310 keys, ARA/FRA/GER/ITA/SPA 112,344 each, 6 Orion DBs × 6,679 strings. **Total 714,104 strings** (674,030 main + 40,074 Orion), re-summed. PR #227, merged 2026-11-21T18:33:34Z into web-upgrade. Decoder: AuroraForge NT100 2.2.25 `sdb-container-2k26.js` (outer ChaCha20 + RotateCryptV9_9) + `sdb-2k26.js` inner codec; decoders on main: `tools/2k26-pull-tiers/sdb-container-2k26.js` (`712102b9…`), `sdb-2k26.js` (`714aac38…`), driver `decode-sdb.js` (`0ea239f1…`). Report `docs/2K26-SDB-DECODED.md`. |
| Wired + live | Brick `tools/bricks-2k26/BANNON_SDB2K26.html` (SHA `5d0b4852…`) — **appended and live** (9 hits in live build; lazy `ensure()`, embedded 63-row StarPhrases fallback). ENG verified string-level from the live host (112,310 keys, SHA-256 exactly the manifest value; "Spear"/"Suplex"/"Sharpshooter" present). |
| Remaining gaps (joins in OTHER systems, not Sdb itself) | Numbered move names ("Spear 16", "F-5 1") NOT in Sdb (only 49/8,516 moveset display names appear as exact SDB strings; verified absent from live ENG). Team/belt-name hash joins open (hash function unknown). Other 11 `.strings.json` contents verified by manifest size + SHA only, not recomputed (ENG only downloaded live). |
| Do NOT | Do NOT re-run the Sdb decode. |

#### 1.6.2 Entrance assignments (Tier 0, shared) — decoded, not wired

| Item | Status |
|---|---|
| Decoded IN HAND (repo, main) | `assets/creation/wwe2k26-tier0-entrance-assignments.json` — 408,878 chars; entrance_sets **631**, victory **606**, hash_registry **2,080**, motion_table_f7 **304**, tron **302**, f4 76, f5 9, f6 88. Blob `738199d8…`. Sources: `Entrances/EntranceListData.jsfb` (375,016 B) + `Entrances/SuperStarTronSetup.jsfb` (19,092 B) + `Entrances/VictoryListData.jsfb` (30,736 B), bf02 Tier 0. |
| Missing | Not wired (Tier 0 brick not appended). Entrance name joins open (hashes). |

#### 1.6.3 Tier 2–3 tables — decoded, structural summaries only

| Item | Status |
|---|---|
| Decoded IN HAND (repo, main) | `assets/data/wwe2k26-tier23-tables.json` — tag_finishers **31**, referees, weight_classes, locations, string_databases **6**, gameplay_group **74** sections, motion_parameter_group **11** (structural summaries only). Blob `b86a5bb5…`. |

#### 1.6.4 Tier 0 wiring — THE blocker for four systems (Universe, MyGM, Match types, Stables)

| Item | Status |
|---|---|
| Decoded | All 8 Tier 0 bf02 files decoded 2026-11-20 (lane `bannon-2k26-boltin/pull-tiers`, branch `muse/2k26-boltin-tier0`, report `docs/2K26-PULL-TIERS.md`). Outputs + brick + tools all on main. Do NOT re-run Tier 0 decodes. |
| Brick | `tools/bricks-2k26/BANNON_2K26_TIER0.html` — 146,239 chars, data embedded inline (`__DATA_JSON__`), menu-only panel, kill switch `localStorage bannon_2k26_tier0 = "off"`. Blob `b3912ad9…`. |
| NOT wired | `BANNON_2K26_TIER0` occurs **0 times** in the live `BANNON_v150.html`. It is in NONE of the three append scripts (`tools/bricks-2k26/append_bricks.py` lists CHAMPIONSHIPS, CREATION_EXT, ENTRANCE, MATCHTYPES, MODES; `append_bricks_modes.py` lists HUDS, MODE_SCREENS, RENAMES, SETTINGS; `append_bricks_creation.py` lists CREATION only). Running Batch A3 as written would still not append it. Tier 0 JSONs 404 live (`assets/creation/wwe2k26-tier0-teams.json`, `assets/modes/wwe2k26-universe-data.json`, `assets/matchtypes/wwe2k26-match-creator-tables.json` — all 404 nginx; `assets/modes/wwe2k26-mygm-stars.json` is the exception, served 200). Tier 0 JSON dirs (`assets/creation`, `assets/modes`, `assets/matchtypes`) are in neither `WHOLE_DIRS` nor `SMALL_DIRS` in `build_deploy_tree.py` (the Tier 0 brick embeds its data inline so it does not need them at runtime — but any future loader that fetches the JSONs by name would 404 unless the dirs/paths are added to BOTH `build_deploy_tree.py` and `scripts/bundle_apk_assets.cjs`). |
| Workspace fix prepared (NOT merged, NOT live) | `bannon-show-mode-wiring/` — patched append scripts (exact-marker table replacing filename-derived markers; Tier 0 + Sdb added to BRICKS; guard aborts if a marker is not inside its own brick file; `--check` dry-run), new `append_bricks_showmode.py` (4th script for the new bricks), `BANNON_SHOW_MODE_WIRING.html` draft brick (42,566 B), `test_show_mode_wiring.cjs` 119/119, `test_append_simulation.py` 15/15 (proves both append bugs: original script double-appends 5 bricks; original creation script skips forever). Blocker to run it: no local Bannon checkout / no gh auth in this sandbox — a VM/git-authed lane must execute `bannon-show-mode-wiring/RUN_SHEET.md`. |
| Raw inputs (VM only) | Raw `.jsfb` NOT tracked in the repo. Raw Tier 0 inputs live only at `/data/2k/extracted/2k26-subsets/bakedfile02/` on the Oracle VM. `CharProfileTable.jsfb` + `CharMoveSetDataTable.jsfb` deliberately not re-decoded (hashes match the movesets lane's copies); their outputs (14,999 records, 8,167 IDs) live only in the VM workdir `~/workspace/bannon-2k26-movesets/out/`. |

### 1.7 Full 28-system reconciliation (so the per-mode counts add up)

| # | System | Score | Mode group in this inventory |
|---|---|---|---|
| 1 | Create-A-Show (9 sections) | 1 | Universe (§1.2.1) |
| 2 | Universe (167 actions) | 1 | Universe (§1.2.2) |
| 3 | Universe Wizard | 0 | Universe (§1.2.3) |
| 4 | WWE Draft | 0 | Universe (§1.2.4) |
| 5 | Watch Show mode | 0 | Universe (§1.2.5) |
| 6 | Promos (11 files) | 1 | Universe (§1.2.6) / Career-supporting |
| 7 | MyGM (30 tables) | 1 | GM (§1.1.1) |
| 8 | MyRISE (2,451 files) | 1 | Career (§1.3.1) |
| 9 | Showcase → Story Mode | 1 | Story (§1.4.1) |
| 10 | MyFACTION (757 UI paths) | 1 | Out of scope — structure wired; BANNON_CARDS offline collection only (display-only); card values in unextracted MyF files missing; no collection/pack play |
| 11 | Tournament (16 files) | 1 | Out of scope — structure wired; flow/values missing; bracket sims fully but no live bracket play |
| 12 | Island / Orion (808 files) | 1 | God Within (§1.5.1) |
| 13 | Performance Center (13 drills) | 1 | Career (§1.3.2) |
| 14 | GhostWriter (22 files) | 0 | Story-supporting (§1.4.3) |
| 15 | Cutscene engine (12,728 files) | 1 | Story/Career-supporting (§1.4.2) |
| 16 | Highlight Reel (189 files) | 1 | Out of scope — refs wired; contents missing; no replay player |
| 17 | Jukebox / music | 1 | Out of scope — engine BANNON_JUKEBOX; 19 UI paths; audio 75 entries / 35,637,111 B on web-upgrade only; MusicList.jsfb 64 KB missing, no 2K26 track list |
| 18 | Championships + MITB (99 belts) | 1 | Universe (§1.2.9) |
| 19 | Match types (33) + rules | 1 | Universe (§1.2.7) |
| 20 | Stables / tag teams | 1 | Universe (§1.2.8) |
| 21 | MyStats | 0 | Out of scope — catalogued only; `MyStats_Database.db` 139 KB missing, not extracted |
| 22 | Director (camera) | 0 | Out of scope — catalogued only; `director2_wwe.iff` 1.78 MB missing |
| 23 | Post effects / palettes | 0 | Out of scope — catalogued only (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter); all missing (bf01) |
| 24 | Hide / culling | 0 | Out of scope — catalogued only; HideCtrlData 6.8 MB missing |
| 25 | Tutorials / FTUE | 0 | Out of scope — catalogued only; TutorialModes.jsfb + FTUE subtitles missing |
| 26 | Community Creations (27 files) | 0 | Out of scope — live-service by design; offline category pull not done |
| 27 | Online (94 files) | 0 | Out of scope — live-service by design; rule/lobby config tables not pulled |
| 28 | String DBs (12 + 6 Orion) | 2 | Shared (§1.6.1) |

Totals check: 1 at 2, 16 at 1, 11 at 0 = 28. ✓

### 1.8 Rosters (the Universe/GM substrate — 0 fully named)

- **Rosters fully named: 0 of 17 brands.** Best is JPCW (16 named). 86 book-named people total, all era-pinned partial; 13 people on two-plus rosters (timeline moves). Every person `rosterAssignment: TBD` pending an era snapshot. Source: `bannon-universe-gm-rosters-shows/rosters-from-books.md` + `BANNON_SHOWS_WIRING.json` (`peopleNamed` 86, `rostersWired` 0).
- Workspace draft: `bannon-universe-gm-rosters-shows/BANNON_ROSTERS.html` (75 KB, `window.BANNON_ROSTERS`): roster data model, era-pinned partial rosters, `assignPerson` refuses without an era snapshot. NOT merged, NOT live.
- 2K26 roster side: `assets/data/wwe2k26-charid-names.json` (32 KB, 255 charIds, 225 named) exists in the repo — 2K roster IDs, not Bannon rosters.

### 1.9 What is decoded IN HAND (summary list — do not re-decode any of these)

- Tier 0 bf02 (8 files → 6 compact JSONs + Tier 2–3 tables + Tier 0 brick), 2026-11-20: 40 teams; 631 entrance sets + 606 victory + 2,080 hash registry + 304 motion rows + 302 trons; 156 match-creator configs; 29 named Universe shows; 479 MyGM stars + 63 star phrases; tag finishers 31 + referees + weight classes + locations + 6 string DBs + gameplay group 74 sections + motion parameter group 11.
- Sdb (12 + 6 Orion → 714,104 strings), 2026-11-21, PR #227 — decoded, wired, live.
- Island/Orion (408 `.jsfb` → 637 KB compact tables), 2026-11-21: registries 12/12, OrionRewards 861 rows, quests 24 rows + QuestMessages 34 rows, 251 DCS scene files.
- Books (18 `.txt`, 36,653 lines, 136 verified matches) — TXT grep done; see §1.4.1 conflict note before re-quoting 136.

### 1.10 What is MISSING and where it lives (summary list)

- **VM / CAK extraction needed (bf01 unless noted):** `Subtitle_Universe.jsfb` 118 KB; `Subtitle_Promo.jsfb` 329 KB; `Subtitle_Career.jsfb` 19 KB; `Subtitle_Showcase.jsfb` 17 KB; `GameTypeData.jsfb` (bf01); `MusicList.jsfb` 64 KB; `MyStats_Database.db` 139 KB; `director2_wwe.iff` 1.78 MB; HideCtrlData 6.8 MB; TutorialModes.jsfb + FTUE subtitles; GhostWriter 22 files (~500 KB, bf01); `CreateShow/` 42 files + `ShowPresentation.jsfb` + CreateShow screen files (check bf02 first — catalogued-empty — else bf01/bf03 subset pull); MyRISE chapter contents (2,451 files, disk-gated); CutsceneAssembly contents (12,728 files, largest remaining pull); Highlight Reel contents (189 files); MyF card values; Tournament flow values; Performance Center drill contents (13); MyGM Dramas 358 KB + PowerCards 70 KB + 28 other GMMode tables (values in unextracted `.jsfb`); Island NO SOURCE files — `Story_*.jsfb` (16), `QuestStoryLines.jsfb`, `Orion/Ranks/*`, `Orion/Prestige/*`, `*XPDataTable.jsfb`, `Orion/TowerMode/*`, `Orion/Events/*`, `Orion/Badges/*`, `Orion/Boosts/*`, `Orion/ModsAndStips/*`, `Subtitle_Orion.jsfb` (not found in any extracted subset); belt art/geometry 2.3 GB (bf01/02/03); 7 unknown CAKs (bf51/56/57/60/61/80/100, 95.94 GB stored) uncatalogued — VM was at 100% disk 2026-11-20, needs 13–22 GB free per CAK, one at a time.
- **VM-only raw inputs (no re-decode needed):** Tier 0 raw `.jsfb` at `/data/2k/extracted/2k26-subsets/bakedfile02/`; CharProfileTable outputs only in VM workdir `~/workspace/bannon-2k26-movesets/out/`.
- **No source anywhere:** 2K22–25 Showcase files (zero anywhere); Island `Story_*.jsfb` + ranks/towers/events/badges (no source in any extracted subset); 10 of 30 MyGM table names; 162 of 167 UNI_Action names; 40 team names; 479 star names (counts only); 25-of-29 Universe show names as carried by the rosters lane (see §1.2.2 reconciliation note — the Tier 0 JSON itself names all 29).
- **Bannon-original builds needed (no 2K code exists to pull):** Universe Wizard, WWE Draft, Watch Show mode, MyGM season engine (50-week), StoryMaster/StoryModeConfig + STY chapter files + objectives engine, MyFACTION offline play, Tournament live play, offline equivalents for MyTAG / Seasonal Ranked / Ringside Pass.
- **Owner decisions owed (do NOT guess):** era snapshot for rosters; GMs for 8 of 9 weeklies; weekly names for the 10 GAP brands; 6 canon companies' names + palettes; BUC vs BANNON for Sunday/UNLOCKED; UNLOCKED day conflict (Wed premiere vs "Friday Night. UNLOCKED." Bk4(1):759); Story Mode owner questions (§1.4.1); Showcase/Story Mode canon subject; Face Club → SHINOBI or keep; JCW/GM/Nuketown mappings (conflicting notes — do not treat either as settled).

### 1.11 Critical path (in order)

1. Fix the append marker bug + add `BANNON_2K26_TIER0.html` to the append list (workspace patches in `bannon-show-mode-wiring/` ready; needs a VM/git-authed lane to run `RUN_SHEET.md`).
2. Run the append (modes + creation + Tier 0 + new show/mode bricks), grep-verify (Tier 0 present, no duplicates), deploy-tree check in BOTH lists for every JSON loaded by name.
3. Sync web-upgrade → main, redeploy the hosted build, fresh `phone_play` census. This is the batch that moves live % for Tier 0 values for the first time.
4. Wire Tier 0 values into Universe, match types, stables, MyGM and prove each with a live match/week — moves systems 2, 7, 19, 20 from 1 to 2.
5. Build the Bannon-original missing systems on the 2K26 structure: Wizard, Draft, Watch Show, MyGM season engine, Story Mode chapters, MyFACTION offline play, Tournament live play — each with its own play proof.
6. Extract the genuinely missing files (VM, disk-gated — §1.10 list, cheapest first: GhostWriter 22 files ~500 KB, the four subtitle files, GameTypeData, MusicList, MyStats).
7. Re-score with this same method after each phase. 100% is reached when every one of the 28 systems scores 2 (values decoded + wired + playable in the hosted build) for systems replicable offline; live-service-only systems score as "Bannon offline equivalent shipped"; and every promotion has a show (.showprofile + arena + reskin plan) that RUNs and SIMs on the hosted build.

---

## 2. WIRING BRICKS

Date: 2026-11-23. Lane: wiring bricks. Status: **DRAFT — workspace
only. Not merged, not appended, not live, no PR, no deploy.**
Generator: `build-wiring-bricks.py` (reads
`bannon-universe-gm-rosters-shows/BANNON_SHOWS_WIRING.json` and emits
the four bricks, so brick data cannot drift from the verified
registry). Tests: `test-wiring-bricks.cjs`. All bricks `node --check`
clean. Bannon-first ordering throughout; WWE kept as extras, never
deleted. Refuse contract (all four bricks): anything not in hand
returns `{ok:false, status:'MISSING'|'BLOCKED', reason:...}` — never
invented.

### 2.1 Bricks built

| Brick | Namespace | Size | What it wires |
|---|---|---|---|
| `bannon-universe-sim.js` | `BANNON_UNIVERSE_SIM` | 26,206 B | 9 weeklies + 21 events + WWE extras (35 list rows, Bannon first); era-tagged roster snapshots; deterministic seeded sim (card max 5 matches, title match when a named title's holder is in the snapshot); `simShow` / `simWeek` / `watchShow` (SIM-ONLY); rivalries (5 named UNI_Actions only); draft max 8; Bannon-original Universe Wizard |
| `bannon-gm-season-engine.js` | `BANNON_GM_SEASON` | 25,780 B | MyGM 30-table structure (20 named / 10 unnamed); 50-week season; GM rules (Cody = UNLOCKED only, Hall Nighter = Island only, anyone else needs explicit owner appointment, flagged NOT book-confirmed); budget refuses unless caller supplies an owner-set number; sign / trade (roster cap 35); PLE booking (21 book events); Power Cards / Dramas / Commissioner goals all return MISSING (0 values wired) |
| `bannon-career-mode.js` | `BANNON_CAREER_MODE` | 23,511 B | Pick-any-character creation (any of the 86 book-named people, or explicit custom); attributes 1–99; face/heel division; pivotal choices (caller-supplied Bannon content — 2K26 choice contents MISSING); Bannon act skeleton; weekly tick + Bannon-defined XP/level ladder; cutscene engine for caller-supplied scripts; 2K26 RTR / MyRISE chapters / Career subtitles all return MISSING |
| `bannon-godwithin-island.js` | `BANNON_GODWITHIN` | 21,511 B | God Within mode shell; Island loads inert ENABLED=false, enabled only inside God Within, standalone entry always refuses; zone spine + BFS walkable; 16 quest slots (stories MISSING); OrionRewards 861 rows, charIds 1465–1469 (names MISSING); Hall Nighter Island GM; Face Club → Shinobi Island reskin refs; GhostWriter / Ranks / Prestige / XP / TowerMode / Events / Badges / subtitles all MISSING |

### 2.2 Test counts

`node test-wiring-bricks.cjs`: **116 passed, 0 failed** (exit 0).
Breakdown: 8 checks for `node --check` + API exposure (4 bricks × 2);
Universe 27; GM 25; Career 26; God Within 22. Deterministic sim
verified (same seed → same winners, run twice). Test fixture
snapshots are TEST-ONLY caller-supplied snapshots in the test file —
the bricks themselves contain no invented rosters.

Notable verified behaviours:
- Universe `simWeek` with snapshots for 2 of 9 shows: 2 simmed,
  7 blocked (listed, never invented), 5 matches simmed.
- JPCW title match: holder Cain Elias (rating 60) vs challenger
  Machine Tiger (70) → title changes to Machine Tiger; match 1 is
  the JPCW World Championship.
- NWC sims with no title match and a note (no title named in the
  books for NWC); odd 5-member roster books 2 matches + 1 bye.
- Draft allows exactly 8, refuses the 9th; rivalry accepts Brawl,
  refuses 'Cheap Shot' citing 162 unnamed actions.
- GM season (Cody + UNLOCKED + owner budget 100,000, 6-member
  roster): weeks advance 1 → 3, 3 matches per week, standings
  record 3 wins per week; `recordCost(5000)` → budget 95,000.
- GM refuses: no budget (reason 'budget MISSING'), bad era, Hall
  Nighter as weekly GM, Cody on another show, non-book GM without
  owner appointment, roster over 35, duplicate sign, unknown person.

### 2.3 Pick-any-character proof (Career, MDickie style)

`createCareer` accepts ANY of the 86 book-named people, not just the
protagonist — proven in tests with 5 distinct characters, each
keeping its own character and distinct career id:
- 'Bannon (Marquis)' — protagonist
- 'Finxsse' — multi-roster person (AWE → NWC → Core/Resistance)
- 'Atlas Vance' — rival
- 'Maime' — manager / show runner (non-wrestler — still pickable)
- 'Tyneshia Hall (Karma, Queen)' — queen
Plus a custom character `{name:'Test Rookie', custom:true}` (explicit
flag). Refused: 'John Cena' (no WWE roster names are in hand),
'' (empty), 'Nobody McFake' (unknown). Progression proof on the
Bannon career: 2 weekly ticks → week 2, record 5–1, XP 155, level 2
(Bannon-defined ladder: 100 XP to level 2; rates labelled
Bannon-defined, NOT 2K26 values). Cutscene proof: caller-supplied
2-line Bannon script plays; unknown speaker refused.

Career does NOT change story/canon in this lane: acts are a Bannon
chapter skeleton mapped onto BANNON_CAREER + BANNON_STORY Acts, never
presented as decoded 2K26 chapters. 2K26 MyRISE chapter contents,
Subtitle_Career.jsfb, and RTR playback all return MISSING.

### 2.4 God Within + Island status

- God Within is its own mode shell: `enterGodWithin()` /
  `exitGodWithin()` / `state()`. Book 7 is The God Within Act 3.5
  (259 lines, names no shows/GMs/rosters/champions).
- Island loads inert, `ENABLED=false`: `enableIsland()` refuses
  outside God Within; works inside it; `enterIslandStandalone()`
  ALWAYS refuses (no Island menu entry, no Island mode select).
  Exit God Within turns the Island off again.
- Zones: spine of 31 labels in hand (locker room → arena → parking
  lot → street → Main Hub → 4 districts → 4 rings → 4 shops →
  arcade → Barber / Face Paint / Ink / CAS booth → Driporium /
  Mask / Nike / Truthwear → Fanatics / Jordan / Hurricane /
  Limited Edition / My Booth) vs the fold-in 30-zone count —
  **DISCREPANCY FLAGGED, not papered over** (do not renumber until
  reconciled with `docs/ISLAND_FOLDIN_MAP.md`). District / ring /
  shop individuals are numbered placeholders — names not in hand.
  BFS `walkable()` proven: Locker Room → Main Hub, Main Hub → Mask
  (hub spoke); unknown zones refused; refuses while Island inert.
- Quests: 16 slots, every story MISSING; `startQuest` MISSING
  (Story_*.jsfb (16) NO SOURCE). Rewards: 861 OrionRewards rows,
  charIds 1465–1469 (names MISSING). Island GM: Hall Nighter
  (Island booking; conditional on Team Nighter winning — they do).
- Factions: 4 Bannon (OTTR) + 3 WWE extras (Order of Tradition /
  Shadows / Anarchy — extras, not Bannon factions).
- Face Club → Shinobi Island (owner-approved 2026-11-22): refs to
  `shinobi_island_arena.glb` (3,510,724 B, 11 meshes, 7,719 tris)
  + `shinobi_island_ring.glb` (1,668,060 B, 8 meshes, 1,224 tris),
  accent #39ff14, show SATURDAY NIGHT LEVEL 99.
- MISSING (no source): GhostWriter (22 files), Ranks, Prestige,
  XP tables, TowerMode, Events, Badges/Boosts/ModsAndStips,
  Subtitle_Orion.jsfb. God Within foundation (PR #186) is open —
  this brick is the mode shell + Island wiring, not the foundation.

### 2.5 What is still blocked

- **Rosters: 0 fully named.** Every sim/season refuses without a
  caller-supplied era-tagged snapshot. Era snapshot pick is an
  owner call (Bk3 / Bk4 / Bk5 Act I / Bk5 post-Crash / Bk5 Pt 2);
  13 people are on multiple rosters across eras.
- **GMs for 8 of 9 weeklies** — only UNLOCKED has a named GM (Cody).
  Seasons for the other 8 need explicit owner-appointed GMs.
- **Weekly show names for 10 brands** (AWE, BANNON, LUCHA, RISING,
  MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING under the repo
  mapping) + 6 canon companies' names/palettes — owner calls.
- **162 UNI_Action names, 25 Universe show names, 10 MyGM table
  names, 40 team names, 479 star names** — decoded in repo JSONs,
  not read in this workspace (no repo checkout here); read them
  from the repo, do not guess.
- **2K26 values still MISSING (return MISSING, never invented):**
  MyGM budget/currency, Power Card values, Dramas values (358,372 B
  file inventoried), Commissioner goals, MyRISE chapter contents,
  Subtitle_Career (19 KB), CutsceneAssembly contents (12,728
  files), GhostWriter (22 files), Island quest stories / ranks /
  prestige / XP / TowerMode / events / badges / Subtitle_Orion,
  match-type rule values (GameTypeData.jsfb, bf01), Jukebox track
  list (MusicList.jsfb 64 KB), MITB cash-in logic.
- **Live play is 1v1 only** — multi-man chapters (Triple Threat,
  War Games, gauntlets) are sim-first until the live multi-man
  engine lands. No fresh phone_play census exists; rendered live
  play on a phone is unproven for everything here.
- **Repo-wide:** Tier 0 brick is in none of the three append
  scripts and Tier 0 JSON dirs are in neither deploy list; nothing
  from the 2K26 pull is merged into `muse/web-upgrade`. These
  bricks are workspace drafts — the append/merge/deploy step needs
  a VM/git-authed lane (see `bannon-show-mode-wiring/RUN_SHEET.md`
  pattern). Story Mode (Showcase renamed) chapters, objectives
  engine, StoryMaster/StoryModeConfig are a separate lane — not
  built here. The 2K26-modification plan for Career (reskinning
  MyRISE stories to Bannon canon) is a separate lane — this lane
  gets 2K26 in first, unchanged.
- **Two fixes made during this lane (kept in the record):**
  (1) Title-holder matching: book tables write 'The Great White
  North', the person list writes 'Great White North' — the matcher
  now strips a leading 'The ' (and matches 'Bannon' → 'Bannon
  (Marquis)' by prefix). (2) Registry managers live nested under
  `gm.manager`, not top-level — the generator reads them there
  (7 managers wired).

---

# 3. CAREER MODIFICATION PLAN

**Re-skinning WWE 2K26 MyCareer/MyRISE into Bannon Career Mode to fit the
OTTR universe/books/world.**

- Date: 2026-11-22. Lane: career modification-plan.
- **Status: PLAN ONLY. No story/canon has been changed.** Every change below
  is proposed, not made. Every point where the owner must decide is flagged
  `OWNER DECISION OWED` (§3.12) — nothing in that list is decided here.
- Method: read `bannon-story-mode.md` (Story Mode plan + canon summaries),
  `bannon-2k26-show-universe-island.md` §2.4/§2.6/§4.2 (2K26 MyRISE
  structure), `bannon-bk2-videos-voiceovers-all-modes.md` (video/voice
  pipeline), `bannon-missing-voice-music.md` (music pipeline), this file's
  §1 inventory, and grepped the OTTR `.txt` books in
  `~/workspace/bannon-ottr-txt/` directly. Every book fact below carries a
  file + line citation. Nothing is invented as a book fact; anything not
  found in the TXT is labelled GAP.

## 3.0 Definitions — do NOT conflate (owner order)

| Mode | What it is |
|---|---|
| **Story Mode** | Showcase renamed. Linear, book-ordered retelling of the OTTR books. 136 verified matches per this file §1.4.1 (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21, Bk7 0 matches / 1 boss encounter), source `bannon-missing-txt-showcase.md` — **with the §1.4.1 conflict note still open**: the play lane documented a floor of 27 summary-named / ≥34 playable and the re-grep is owed before quoting either number again (see D2). Pick-a-character Relive/Change History (play the book winner = book outcome; play the book loser = different objectives, win either way). |
| **God Within mode** | Its own mode. The Island is PART of God Within (walkable world, not a separate mode). Book 7's file is literally titled "The God Within — Act 3.5 — New Game Plus" (259 lines). |
| **Career Mode** | Renamed WWE 2K26 MyCareer/MyRISE. **Plays like 2K26 first** — same structure, same systems — **then** its RTRs/cutscenes/stories are modified to fit OTTR. Pick **ANY** character, MDickie style (owner order), not only a created wrestler. |

Career Mode is therefore **not** a second Story Mode. Story Mode retells the
books in order with fixed outcomes; Career Mode is a career you play through
the OTTR world, with the OTTR beats as its story spine, where your choices
(heel/face, division, pivotal choices) change how you get there. Per §1.3.1:
do NOT count book matches as MyRISE values — Story Mode is a separate system.

## 3.1 What 2K26 MyRISE actually is (the thing being re-skinned)

Source: `bannon-2k26-show-universe-island.md` §2.4, §2.6, §4.2; this file
§1.3.

- **2,451 CurrentYear files** + CareerChapters + CareerPivotalChoiceOverride
  (M/F) + Prototype 26 + PreviousYear 24 + CareerHUB/InGame screens.
  Score 1: structure only; chapter contents missing (§1.3.1).
- **2 new division-based storylines** in 2K26, where heel/babyface decisions
  impact the MyPLAYER "like never before", as part of a **comeback story**;
  **keep playing after the main stories**, more unlockables/achievements.
- Subtitles: `Subtitle_Career.jsfb` 19 KB (bf01, **missing**).
- **Chapter contents live inside unextracted `.jsfb` files** — the structure
  is wired (registry `assets/modes/wwe2k26-modes-registry.json`, modes hub
  `BANNON_2K26_MODES.html`, open PR #174), the chapter *words* are missing.
  No per-chapter RTR/cutscene count can be verified until those `.jsfb`
  files are decoded (Tier 0 / bf01). All counts in §3.6 are therefore
  structural-unit counts, not verified line counts.
- **Promos: 11 files** — Self, Callout, SelfPromoInterrupt,
  IssueOpenChallenge, AcceptOpenChallenge, PostMatchInterview,
  PostMatchInterviewInterrupt + Talk screens (`Features/MyCAREER/Promo/`).
  Subtitles 329 KB missing (§1.2.6). New in 2K26: Self-Promos (turn
  hero/heel, switch division, set challenges, leave a show); Call-Out/
  Interrupt (challenger picks match type or title, champion picks a show
  for title matches).
- **Performance Center: 13 drills** (26 files): OUNCE_SJC_Tutorial,
  PC_BigSlams, PC_Final, PC_FreePlay, PC_Grabs, PC_HighFlying, PC_IQuit,
  PC_Running, PC_SpecialTechs, PC_Strikes, PC_TechWrestling, PC_ThirdPerson,
  PC_Weapons + Master + DrillsList. Tutorial content maps to Bannon's
  `BANNON_WARM` / training (§1.3.2).
- Engine target in Bannon: **`BANNON_CAREER` + `BANNON_STORY` Acts**
  (MyRISE mapping). Live play today is 1v1 only; multi-man career matches
  are sim-first until the live multi-man engine lands (same constraint as
  Story Mode).
- Related missing systems Career leans on: **GhostWriter story system**
  (22 files, score 0, §1.4.3); CutsceneAssembly contents missing (12,728
  files, refs wired, §1.4.2); `MyStats_Database.db` 139 KB missing (§1.7 #21).

## 3.2 The mapping principle: MyRISE shape → OTTR spine

MyRISE's own shape already fits the books with almost no structural change:

| MyRISE structural beat | OTTR beat it maps to | Why it fits |
|---|---|---|
| Comeback story (the whole mode is a comeback) | Marquis/Bannon's whole arc: betrayal → heel turn → loss of the title → return as an authentic free agent | Book 1's own outline is a comeback story in three phases (see §3.3, Act 1) |
| 2 division-based storylines, heel/babyface decisions matter | Book 1 Phase 1 face run vs Phase 3 heel "Broker/Architect" run | The books *are* a face-run / heel-run pair with a betrayal between them |
| Pivotal choices (M/F overrides) | The book's decision points: answer the betrayal with silence or revenge; take the low blow or lose clean; hand JPCW to Saito or keep it | Each is a real book moment with a real fork (see §3.4) |
| Keep playing after the main stories | Book 7, "New Game Plus" — and the post-Book-6 world | The books literally ship a NG+ file; which mode owns it is an owner call (D3) |
| Performance Center drills | The Training Ground (`BANNON_WARM`) | No story in drills; pure re-skin |
| CareerHUB (hub screens between chapters) | The locker-room / backstage hub between book chapters | Re-skin the shell; re-write every line |

**What does NOT map and must be dropped or rebuilt:** everything WWE —
Superstar likenesses and voices, WWE brand/division names (RAW/SmackDown/
NXT), WWE titles, the 2K25 "PreviousYear" story (24 files — 2K25's story,
not OTTR's), Prototype 26 (dev prototype files).

## 3.3 Act-by-act mapping: MyRISE storylines → OTTR book beats

Citations use the TXT file + line. `Bk1` =
`Off_The_Top_Rope__Life_In_Limbo_Book_1.txt` (2,675 lines);
`Bk2` = `Off_The_Top_Rope_Book_2__The_Structural_Collapse___The_Tower_of_Babel.txt`
(2,164); `Bk3` =
`Off_The_Top_Rope_Book_3__The_War_of_Warped_Corruption.txt` (2,966);
`Bk3-fin` = `Off_the_top_rope__book_3_final_chapters.txt` (769);
`Bk5-pt2` =
`Off_The_Top_Rope_Book_5__Level_99_Pt__2.txt` (5,783);
`Bk7` =
`Off_The_Top_Rope_Book_7__The_God_Within__Act_3_5___New_Game_Plus_.txt`
(259). Books 4 and 6 beats below are from the canon summaries in
`bannon-story-mode.md` §3 (their TXT lines were not re-grepped in this lane;
each is marked SUMMARY until the TXT grep pins the line).

### Act 1 — Book 1: the face run, the betrayal, the heel turn (the two storylines)

This is the core of the plan: **MyRISE's 2 division-based storylines map
one-for-one onto Book 1's two runs.** The player does not pick "Men's" vs
"Women's" here (see D4/D5) — the two storylines are the **Face Run** and the
**Heel Run**, and the betrayal is the hinge between them.

- **Face Run (MyRISE storyline 1).** "A natural, charismatic 'Face' (good
  guy)… incredibly relatable and eloquent (LP 3)… quickly gaining a reputation
  as an innovator" (Bk1 L34–35). Tag-team ascent: "They win the Tag Team
  Championship. Marquis is genuinely overjoyed, feeling the emotional
  security and validation he craves" (Bk1 L133); "They quickly win the Tag
  Team Championship. The synchronicity is strong" (Bk1 L293).
- **The betrayal (pivotal choice hinge).** "The partnership breaks — not
  through his betrayal, but through the partner's betrayal or a major career
  failure" (Bk1 L40). "The betrayal is devastating… 'I can never rely on
  another person again. To be secure, I must be in control'" (Bk1 L139).
- **Heel Run (MyRISE storyline 2).** "The Turn: Marquis realises that
  relying on others led to pain. He decides his security must come from
  absolute control… New Persona (The Heel): 'The Broker'" (Bk1 L43–45).
  "Marquis goes silent for a week. When he returns… he delivers a chilling,
  calculated promo… He is now a Heel" (Bk1 L140). "The Era of 'The
  Architect' (Heel Reign)" (Bk1 L141). Title win: "He immediately challenges
  the World Champion and wins, not through a flashy move, but by exploiting
  a technicality or a referee mistake" (Bk1 L147).
- **The loss and the return (comeback payoff).** "Marquis loses the
  championship, but in the process, he reconnects with the joy of
  performance (LP 3)" (Bk1 L156). "Post-Match Promo (The Return of the
  Voice): Marquis doesn't apologise, but he acknowledges that his relentless
  pursuit of control was a mistake… He promises to be a more authentic,
  dangerous free agent" (Bk1 L157).
- **Book 1 career matches** (same three Story Mode anchors, different
  treatment — in Career the player can be *anyone* in them, per the
  pick-any-character order, not only Bannon):
  - Bannon vs Grixf, I Quit Match — "The Purity of Pain". Aftermath line:
    "Bannon loses the match but wins the war… He proved he could break
    Grixf's body and silence his taunts, but in doing so, he confirmed
    Grixf's central thesis: Control is an illusion" (Bk1 L1899).
  - Bannon vs Jackboy/Stick-Up, Life in Limbo Match — **rules GAP**
    (shared Story Mode Q1; D6).
  - Triple Threat, AWE World Heavyweight Championship — Bannon vs Zenith vs
    Cold Frost. Book texture: "Cold Frost, desperate to be unpredictable…
    delivers a sloppy, desperate Forearm Smash to Zenith… Zenith, incensed…
    responds… with a vicious, uncharacteristic series of Eye Rakes and
    Closed-Fist Punches to Cold Frost" (Bk1 L2520).

### Act 2 — Book 2: champion who will not defend (heel-decision consequences)

- **The champion's goal is the career hook:** "Bannon's Goal: To hold the
  championship without having to defend it as a wrestler. The title is his
  ultimate security blanket" (Bk2 L9). Career objective, not just story:
  the player's job is to *keep* the title while avoiding defences — the
  exact inverse of a normal title chase.
- **The Pure Wrestling Rules match vs Atlas Vance:** "Atlas… refuses to play
  Bannon's corporate games. He forces the match to happen, insisting on
  rules Bannon can't easily break, like a 'Pure Wrestling Rules' match"
  (Bk2 L11). Chapter table: Ch. 4 "Sanctioned Match: Bannon vs. Atlas for
  the World Title (Under Atlas's demanded 'Pure Wrestling Rules'). Atlas
  dominates with submissions" (Bk2 L45); Ch. 5 "Finish: Bannon resorts to a
  blatant low blow/illegal object to win" (Bk2 L46) — **a pivotal choice in
  Career: take the low blow (keep the title, stay heel) or lose clean**.
- **Zero Point debuts** (Ch. 6, Bk2 L47) and the uneasy alliance with Atlas
  (Ch. 7, Bk2 L48) — the alliance system in Career starts here.
- **Finale:** "The Main Event: War Games/Extreme Match Type: Bannon & Atlas
  vs. Stick-Up & The Zero Point (Stan is ringside)" (Bk2 L80).
- **Career theme line (keep, cleaned):** "I must win the Championship to
  destroy the system from the Apex. I am sorry, Anchor. This is the final
  calculation" (Bk2 L1825).

### Act 3 — Book 3: titles change hands, then the player becomes an owner

- Career match results named in the TXT: "Result: Stick-Up wins the TLC
  Match" (Bk3 L856); "Result: The Vandal wins the Last Man Standing Match
  by count-out, as Mr. Zero Point deliberately steps away" (Bk3 L969);
  "Result: Marquis Whitacre (Bannon) wins the JPCW World Championship via
  Pinfall" (Bk3 L1465).
- **The owner beat — the biggest Career/GM boundary in the plan:**
  "(Bannon stands in the main office, handing a signed contract and the
  JPCW World Championship belt to… Saito, Stan Favorite's representative and
  the new owner of JPCW.)" (Bk3 L2746). And the founding note: "a brand new
  wrestling federation ran by the alliance… Bannon will leave jpcw in the
  hands and ownership of stand favorite, Saito. And the 4th book will see
  much more of an inner conflict between maime and Bannon" (Bk3-fin L524);
  "Bannon leaves JPCW to Saito. The Alliance formally separates"
  (Bk3-fin L534); handover line: "You now inherit a stable, clean structure
  (LP 4). Our mission here is complete" (Bk3-fin L547).
  - In Career this is the **endgame pivot**: the player stops chasing
    titles and starts *giving one away* — then founds The Core. Whether
    that pivot plays in Career or in GM mode is an owner call (D8).

### Act 4 — Book 4: the Labyrinth as a career ladder (SUMMARY-level)

From `bannon-story-mode.md` §3 (Book 4): seven-layer Labyrinth, gatekeeper
matches (7 layers, 7 rings, one Key per ring), Masterpiece gatekeepers
(Minotaur, Radiant Child, Starry Knight, Surrealist — **4 named vs 7 layers,
GAP**), then the 50-person War Games Tournament Turmoil finale. In Career
this maps cleanly onto MyRISE's chapter-ladder + gauntlet structure
(Showcase Gauntlet equivalent): each Labyrinth layer is a career chapter
with a Key as its unlock. **Do not assign a gatekeeper to a layer until the
Book 4 TXT grep** (D9). 50-person finale is sim-first (live play is 1v1
today; prove 30 live before promising 50 — Story Mode §3).

### Act 5 — Book 5: the Island, Admin Keys, and deposing a President

From `bannon-story-mode.md` §3 (Book 5) + TXT greps in Bk5-pt2:

- THE CRASH — winner-take-all War Games for the Admin Keys; Finxsse vs
  Zero Point ladder match inside it; Iida vs Saito; Jager silenced by
  Shinobi's "Mute Strike". **Admin Keys ≠ Labyrinth Keys — do not conflate.**
- King of the Pit tournament, Cooling Tower; finals Triple X vs Finxsse.
- **Career climax beat (Bk5-pt2):** "Match 3: Bannon breaches the Oval
  Office to face The Final Boss: El Toro de Oro (The President's Personal
  Bodyguard)" (Bk5-pt2 L2367); "BANNON: 'Mr. Slump. You are no longer the
  President'" (Bk5-pt2 L2511); "Big Cash walked to the ramp. He dragged
  President Slump, Kennedy, and Melissa out by their collars. They were
  handcuffed" (Bk5-pt2 L2563). In Career this is the final-boss chapter:
  the player's career ends with *removing* a ruler, not winning a belt.
- Weekly-show spine for Career weeks: **9 weeklies verified in the books**
  (§1.2.1) — the 7 Book-5 verbatim (MONDAY NIGHT NWC, WEDNESDAY NIGHT
  SLAUGHTERHOUSE, FRIDAY NIGHT JPCW, SATURDAY NIGHT LEVEL 99, SUNDAY NIGHT
  CORE UNLOCKED, MONDAY NIGHT IRON, WEDNESDAY NIGHT VOGUE) + UNLOCKED (Wed /
  The Core) + CIPHER (Fri / JPCW). Which calendar Career uses in Books 1–3
  (before those shows exist) is an owner call (D14). Note the GM gap rides
  with it: only 2 named GMs exist in all 17 book TXTs (Cody Callahan, GM of
  UNLOCKED / The Core; Hall Nighter, GM of the Island's booking) — 8 of 9
  weeklies have NO named GM (§1.1.1).

### Act 6 — Book 6: Hollywood, Heaven, Hell — and a debate, not a match

From `bannon-story-mode.md` §3 (Book 6): Temple tag match (Shinobi +
Stick-Up vs Vato and Razor, El Jefe's underground lucha Temple); Banyan Ring
main event (Finxsse defeats Hall Nighter); Elias Brothers double
chokeslams; **First Presidential Debate as Monday Night Wars — a
promo/debate chapter, not a match**. Career must therefore support
non-match chapters (debate/promo chapters with objectives but no fight) —
MyRISE's promo/talk screens are the structural home for this. Book 6 Pt 1
ends after Chapter 7 with a "Next Step: Chapter 8" teaser never written —
flag, do not bridge with invented chapters.

### Act 7 — Book 7: New Game Plus — the boundary question (do NOT place yet)

Bk7 (259 lines) is **"The God Within — Act 3.5 — New Game Plus"**. It is a
God Within design document, not a Career chapter list: "The God Mode OS is
not a pause menu. It is a live neuralink UI… It tracks everything in real
time" (Bk7 L1–7); the Ontology Skill Tree (Tree of Life: Malkuth, Geburah,
Chesed, Daat, Kether); "Act 3: The Drop"; "Act 5: The Vacancy (Final Boss)"
vs Onyx, a Denial Grappler with no health bar. MyRISE's "keep playing after
the main stories" maps *naturally* onto a New Game Plus — but the only NG+
file in the books belongs to God Within. **Owner call (D3):** does Career
get its own NG+ loop (replay the career as another character, keep stats),
or does post-story play hand off to God Within? Do not build either until
answered. If there is no Book 7 as a book, there is no Book 7 (owner,
2026-11-22, via Story Mode §3) — the 259-line file is a God Within design
doc, and this plan treats it as such.

### Preface material (before Book 1)

Owner order (Story Mode §0): start from Book 1 **and everything in all the
TXT files that prefaces Book 1**. The preface file on disk is
`_no_preface__Off_The_Top_Rope__Life_In_Limbo_Book_1__book_only_no_preface_.txt`
(1,898 lines) — i.e. the book *without* its preface; the preface itself is
not separately on disk here. The Claude feedback file independently confirms
the preface's opening is the strongest material in the books: "Chapter 1 —
the arrest, 'It's all mine,' stepping out of the car in cuffs while Tye
watches… The moment Maime is born in the jail cell"
(`Book_help_idea_Off_the_top_rope_improvements_tips_and_honest_feedback_from_claude.txt`
L71). **Owner call (D13):** is that autobiographical opening the Career
Mode opening (created-wrestler origin / character-select intro), or is it
Story-Mode-only, or is it kept out of the game? This plan does not place it.

## 3.4 Pivotal choices: MyRISE `CareerPivotalChoiceOverride` → OTTR forks

MyRISE ships a pivotal-choice override system (M/F). In Career each
override becomes one book fork. Each row below is a *real* book moment; the
"other fork" is a what-if the player may choose (Career, unlike Story Mode,
allows the fork — Story Mode's Relive/Change History rule is the reference
for how a what-if plays: different objectives, win either way).

| # | Book fork (pivotal choice) | Book source | Career effect if player takes the other fork |
|---|---|---|---|
| P1 | After the betrayal: go silent and return as the Heel Broker, or stay and rebuild as a face? | Bk1 L139–140 | Heel path (Architect era, title via technicality) vs face path (rebuild the tag division) |
| P2 | Atlas Pure Rules title match: low blow / illegal object to retain, or lose clean? | Bk2 L46 | Retain the title hollow (heel heat, manager celebrates, Bannon silent) vs lose the title, gain Atlas as an ally sooner |
| P3 | Zero Point debut attack: defend Atlas/the system, or let chaos have him? | Bk2 L47–48 | Alliance with Atlas forms (book) vs Bannon stays corporate |
| P4 | JPCW handover: hand JPCW + belt to Saito and found The Core, or keep JPCW? | Bk3 L2746; Bk3-fin L524, L545 | Found The Core (book) vs stay JPCW owner (what-if; GM-mode crossover — see D8) |
| P5 | THE CRASH: chase the Admin Keys, or walk away from the Island? | Story Mode §3, B5-M1 (SUMMARY) | Keys route vs exile route — TXT grep must confirm the choice exists in the book before it is built as a choice |
| P6 | Book 5 finale: depose President Slump, or cut a deal with him? | Bk5-pt2 L2511, L2563 | Depose (book) vs deal (what-if — changes the Book 6 setup, so flag as high-risk fork) |

**Rule:** a pivotal choice is only built where the book *shows* a decision
being made. If the TXT grep finds no decision at P5, P5 is cut, not invented.

## 3.5 Promos: the 11 MyRISE promo files → OTTR promo beats

Structure kept (re-skin); every line re-written (re-write). Promo logic per
Story Mode §4a: a promo must want *one* thing and say it in one clean idea.

| MyRISE promo file | Career use (OTTR beat) | Book source |
|---|---|---|
| Self | Bannon's return-from-silence promo (heel turn) | Bk1 L140 |
| Callout | Atlas calling out Bannon, demanding Pure Rules | Bk2 L43–45 |
| SelfPromoInterrupt | Zero Point interrupting / debut attack promo | Bk2 L47 |
| IssueOpenChallenge | Bannon issuing the open challenge he then refuses to defend | Bk2 L9 |
| AcceptOpenChallenge | Atlas accepting / forcing the match | Bk2 L11 |
| PostMatchInterview | Post-title-loss "Return of the Voice" promo | Bk1 L157 |
| PostMatchInterviewInterrupt | Combs/Kennedy interrupting to reassert corporate control | Bk2 L68 (promo/press conference) |
| Talk screens | Backstage hub dialogue: Kennedy, Combs, Atlas, Stick-Up, Saito | Throughout; voices per character, §3.7 |
| (remaining promo/Talk files) | Contract signing (Bk2 Ch. 24, Bk2 L77), handover scene (Bk3 L2746), debate chapter (Book 6) | As cited |

## 3.6 Re-write vs re-skin vs new — counts

Counts are **structural units**, because the chapter contents are inside
unextracted `.jsfb` files and cannot be counted line-by-line yet. "TBD"
means the count is established by the `.jsfb` decode (Tier 0 / bf01), not
by guessing.

| Disposition | Unit | Count | Notes |
|---|---|---|---|
| **RE-WRITE** (structure kept, all WWE story/dialogue replaced with OTTR) | Division storylines | **2** | Face Run / Heel Run (Book 1, §3.3 Act 1) |
| RE-WRITE | Career chapters (`CareerChapters`) | **TBD** (2,451 files contain them; per-chapter count unknown) | One chapter per career beat in §3.3; chapter text follows the real-writer rules (§3.8) |
| RE-WRITE | Pivotal-choice overrides | **2 files (M/F)** + 6 forks (§3.4) | Forks P1–P6; M/F handling is D5 |
| RE-WRITE | Promo files | **11** | Dialogue re-written (§3.5); structure kept |
| RE-WRITE | Career subtitles (`Subtitle_Career.jsfb`) | **1 file, 19 KB, currently missing** | Every cutscene line, cleaned voice |
| RE-WRITE | CareerHUB dialogue screens | **TBD** (hub screens in the 2,451) | Shell re-skinned, lines re-written |
| RE-WRITE | Post-story "keep playing" loop | **1 system** | Design is D3/D15 — do not build before the call |
| **RE-SKIN** (structure + systems kept, names/branding swapped to Bannon canon) | MyRISE mode shell + menus | **1 mode** | "MyRISE" → "Career Mode" everywhere; WWE → Bannon canon names |
| RE-SKIN | CareerHUB/InGame screens (layout) | **TBD** (in the 2,451) | Layout kept; OTTR art, shows, belts |
| RE-SKIN | Performance Center drills | **13 drills** (26 files) | → The Training Ground (`BANNON_WARM`); no story, no re-write |
| RE-SKIN | Unlockables/achievements framework | **1 system** | Unlocks re-pointed: arenas, attires, wrestlers, book chapters (Story Mode §1 pattern) |
| RE-SKIN | MyStats schema | **1 db (139 KB, missing)** | Career records/momentum/titles via `BANNON_UNIVERSE` sim |
| **NEW** (built from scratch, no 2K26 equivalent to keep) | Voice lines (all dialogue + narration) | **Every line** | Kokoro-82M #1, Qwen3-TTS #2 (§3.7) |
| NEW | Cutscene MP4s | **3 per career chapter** (intro / mid / post) | MP4 ships, not BK2 (§3.7) |
| NEW | Entrance themes + show themes + jukebox | **1 theme per wrestler; 1 per weekly show (9 first)** | ACE-Step 1.5 songs + Stable Audio 3.0 beds (§3.7) |
| NEW | OTTR arenas / belts / roster models | **Per §3.9** | AWE, JPCW, Core, Labyrinth, Level 99, Pit, Temple, etc. |
| NEW | `VOICE_CAST.json` + Career registry (`CareerMaster` / `CareerModeConfig`, mirroring `StoryMaster` pattern) | **2 files + 1 registry** | Chapter list, order, unlock chain, book source (file + line) |
| **DROP** | PreviousYear story (2K25) | **24 files** | Not OTTR; drop unless owner wants a "previous year" recap (D17) |
| DROP | Prototype 26 | **TBD files** | Dev prototype; drop |
| DROP | WWE likenesses / voices / brands / titles | **All** | No WWE branding stays in Bannon (owner rule) |

**Totals (structural units, verified part only):** re-write **2 storylines +
11 promos + 2 pivotal-override files + 1 subtitle file + TBD chapters**;
re-skin **1 mode shell + 13 drills + 2 systems (unlocks, MyStats)**;
new **all voice + 3 MP4s/chapter + themes + assets in §3.9**; drop **24
PreviousYear files + Prototype 26 + all WWE content**. The per-chapter
RTR/cutscene/line counts are **blocked** on the `.jsfb` decode — see §3.10.

## 3.7 Voice, video, music — Career uses the established pipeline (no new pipeline)

Per `bannon-bk2-videos-voiceovers-all-modes.md` and
`bannon-missing-voice-music.md`; nothing here invents a new tool.

- **Video — Bannon ships MP4, not BK2.** WWE uses Bink 2 `.bk2` (219
  catalogued, 5.45 GB); a browser cannot play `.bk2`, and the Bink encoder
  needs a commercial licence. Bannon generates MP4s and ships MP4s; BK2s
  are made only for studying a WWE slot / a future native build / a modded
  PC install. **Cutscene plan: 3 MP4s per chapter** (intro / mid / post),
  8 seconds each for the between-match movies, at
  `assets/story/cutscenes/STY_B<book>_<nnn>_<slot>.mp4` for Story Mode —
  Career uses the parallel path `assets/career/cutscenes/CAR_<act>_<nnn>_<slot>.mp4`
  (new path, same convention; exact path is a build detail, not canon).
- **RTR is not generated video and not a BK2.** RTR = real-time-render
  in-engine cutscenes, hard-cut to generated MP4 / book-text / comic-panel
  at the exact spot. RTR is gated on clips; MP4s + voiceovers are not —
  generate the MP4s and record the voiceovers now, build RTR as the clips
  land.
- **Voice #1 — Kokoro-82M, local.** Unlimited on own hardware, Apache 2.0,
  54 voices, runs on CPU. The bulk narrator + most dialogue. **One fixed
  Kokoro voice per character, never changed.**
- **Voice #2 — Qwen3-TTS, local.** Apache 2.0, clones a voice from a
  3-second reference clip. Per-character voices where Kokoro cannot give a
  distinct voice. Reference clips must be owner-approved; **never clone a
  real wrestler without consent**.
- **Music #1 — ACE-Step 1.5, local.** MIT, full songs with vocals. Entrance
  themes (one per wrestler, ~2 min), jukebox songs, show themes.
- **Music #2 — Stable Audio 3.0 Small/Medium, local.** Community Licence
  (commercial free below $1M revenue, registration + "Powered by Stability
  AI" credit). Instrumental beds, loops, SFX — menu music, arena ambience,
  beds under dialogue (mix −24 LUFS under dialogue at −16 LUFS).
- **Registry:** `CUTSCENES.json` records source MP4, voice cast, book file +
  line, BK2 settings if a BK2 was also made; `VOICE_CAST.json` records
  character → Kokoro voice (or Qwen3-TTS reference file). A voice re-cast
  is recorded like a theme change — same voice forever unless the owner
  approves a change.

## 3.8 How to rewrite it better — the real-writer rules (shared with Story Mode)

Career uses Story Mode §4 wholesale (do not duplicate the table here; apply
it). Short version: fix what sounds AI-made, do not change the story.

- **Strip the scaffolding.** The Claude feedback file names the exact tell:
  "The AI voice shows most in the dialogue tags and the character annotation
  brackets — '(The Architect, weary)' and '\text{LP 3} expression' bleeding
  into the prose" (`Book_help_idea_…_from_claude.txt` L105). Those
  annotations come out of every Career line. Whether the LP/astrology system
  survives as a *gameplay* stat system (rather than dialogue) is an owner
  call (D16).
- **Voice per character** (Story Mode §4b): Kennedy = corporate, short,
  cold. Stick-Up = street, short, direct. Bannon = plain, stubborn. Shinobi
  = playful, fast. Jager = bard, sings/raps the line. If two characters are
  interchangeable on the page, rewrite one.
- **Promo logic:** one want, one line. **Match psychology:** shine / heat /
  comeback; the book spot belongs in the heat or the comeback. **Kayfabe:**
  what the crowd sees, what the characters know, and what is real are three
  different things — dialogue must know which one it is in (Book 6 is
  literally "Kayfabe Is Real").
- **Rule:** every rewritten line keeps the book's meaning, outcome, and
  names. If a rewrite would change who wins, who turns, or what happens
  next, it is not a rewrite — it does not go in. If a line is already good,
  leave it alone.

## 3.9 New assets needed (not re-skins — these do not exist in 2K26)

| Asset | Career need | Book grounding |
|---|---|---|
| AWE arena + show dressing | Acts 1–2 home base | Bk1–Bk2 (AWE); `awe.json` in Story Mode §2c |
| JPCW arena + show dressing | Act 3 home base | Bk3 (JPCW); Friday Night JPCW / CIPHER |
| The Core arena (`bannon.json`) | Act 3 endgame unlock | Bk3-fin L524 (new federation); Story Mode §3 B3-M5 |
| Labyrinth (7 layers / 7 rings) + Tower roof | Act 4 ladder | Story Mode §3 B4-M1…M8 (SUMMARY) |
| Level 99 Arena (floating magnetic platform, AR cloud city) + The Pit (steel cable ropes) | Act 5 | Story Mode §3 B5-M1/M2 (SUMMARY) |
| El Jefe's underground lucha Temple; Banyan Ring | Act 6 | Story Mode §3 B6-M1/M2 (SUMMARY) |
| Belts: 12 named in the books | Acts 1–3 title chases | §1.2.9: full JPCW 7-title table (Bk3:66–72, with in-book revision); AWE World Heavyweight lineage; Unified Title; Level 99 title unnamed; Mayan Title Belt explicitly "not a title… it is a Key" |
| Roster models: the playable cast | Pick-any-character | 86 book-named people total (§1.8); **0 of 17 brands fully named**; best is JPCW (16 named); 13 people on two-plus rosters across eras — roster assignment is TBD pending an era snapshot. Women on the roster include Lady Rhiannon (`Off_The_Top_Rope_cast_and_characters.txt` L12, L97) and Astrid "The Ice Maiden" (L25, L87); Tyneshia/Tye is the vulnerability anchor (Bk3-fin L165). Full roster count is a TXT-grep output, not a number in this plan |
| Entrance themes (ACE-Step) + 9 weekly-show themes | Every wrestler + every show | §3.7; 9 weeklies per §1.2.1 |
| CareerHUB backstage/locker-room hub art | Between-chapter hub | Re-skin shell (§3.6); art is new |
| God Mode OS overlay art (if D3 puts NG+ in Career) | Post-story loop | Bk7 L1–7 — only if the owner places NG+ in Career |

## 3.10 What is still blocked (no owner action needed for these — they are work items)

1. **`.jsfb` chapter contents unextracted (2,451 MyRISE files).** Structure
   is wired; the chapter *words* are missing. Until decoded (Tier 0 /
   bf01), no per-chapter RTR/cutscene/line count exists. This is the single
   blocker for the §3.6 "TBD" rows.
2. **`Subtitle_Career.jsfb` (19 KB) + promo subtitles (329 KB) missing**
   (bf01). Career has no WWE dialogue words to replace — the re-write
   starts from the books, not from decoded WWE lines.
3. **GhostWriter story system missing (22 files, score 0)** — the
   highest-value missing piece for story work; if unextractable, build the
   Bannon equivalent on its documented table structure.
4. **CutsceneAssembly contents missing** (refs wired) — RTR is gated on
   clips; MP4s + voiceovers are not (§3.7).
5. **136-match count conflict (see §1.4.1).** This file's inventory counts
   136 verified matches (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21,
   Bk7 0) from `bannon-missing-txt-showcase.md`; the play lane documented a
   floor of 27 summary-named / ≥34 playable. The re-grep of
   `~/workspace/bannon-ottr-txt/` to count directly is still owed (D2).
   **Do not quote 136 as re-verified by this lane.**
6. **Live play is 1v1 only.** Multi-man career matches (Triple Threat
   Act 1, War Games Act 2/Act 4, 50-person finale) are sim-first until the
   live multi-man engine lands.
7. **Book 4 / Book 6 TXT lines not re-grepped in this lane** (SUMMARY-level
   in §3.3). The TXT grep must pin file + line for every Act 4/Act 6 beat
   before it is built.
8. **Preface file not separately on disk** (the `_no_preface_` variant is
   the book without it). The preface inventory is a TXT-list step (Story
   Mode §6.1).
9. **Rosters: 0 of 17 brands fully named (§1.8).** Pick-any-character needs
   an era snapshot before a Career roster can be fixed; 13 people sit on
   two-plus rosters across eras.

## 3.11 Build order and wiring

1. **`.jsfb` decode / inventory (no owner action):** decode the MyRISE
   chapter contents; count chapters, RTRs, cutscenes, pivotal choices;
   replace every TBD in §3.6 with a verified count.
2. **TXT grep (no owner action):** pin file + line for every Act 4/Act 6
   beat; settle the 136-vs-27/34 count (D2); list preface files in order.
3. **Act 1 first:** `CareerMaster` + `CareerModeConfig` +
   `CAR_A1_000…` chapter files (mirroring the `StoryMaster` pattern),
   Face Run + Heel Run + betrayal hinge, objectives from the TXT,
   cutscene text in the cleaned voice (§3.8), arena (`awe.json`), unlocks.
4. **Acts 2–6 in order,** one act at a time; owner questions (§3.12) asked
   as they arise in that act — not all up front.
5. **Act 7 / NG+ last, only after D3.**
6. **Engine wiring:** Career as a modes-hub entry
   (`BANNON_2K26_MODES.html` / `assets/modes/wwe2k26-modes-registry.json` —
   MyRISE entry renamed Career Mode); chapter files as data (not code) so a
   new act is a data PR, not an engine PR; objectives wired to the fight
   engine (`startFight` + objective checks, not just win/lose); unlocks to
   localStorage (offline — no live-service); cutscenes via CutsceneAssembly
   / GhostWriter refs once decoded.
7. **Prove it:** one chapter, one proof, one PR — play the first Act 1
   chapter live, objectives pass, cutscene plays, unlock lands, then the
   next chapter. Do not build all six acts before proving Act 1.
8. **Deploy rule:** new Career data paths go in **both** deploy lists
   (`build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs`) in the
   same PR, or they 404 on phone/APK.

## 3.12 Owner decisions owed (flagged — do NOT decide here)

| # | Decision | Why it is owed / what rides on it |
|---|---|---|
| D1 | **Created wrestler (MyPLAYER) vs pick-any-book-character.** MyRISE is built around a created player; the owner order says pick ANY character, MDickie style. Keep both (created wrestler + roster pick)? Roster-only (creation moves to Universe)? Or created-wrestler-only for a "newcomer" path? | Decides the entire character-select and progression design |
| D2 | **The 136 number.** This file §1.4.1 counts 136 verified Story Mode matches (Bk1 14, Bk2 15, Bk3 31, Bk4 34, Bk5 21, Bk6 21); the play lane documented 27 named / ≥34 minimum, and the re-grep is owed. Which number is real, and does Career reuse Story Mode's match pool or have its own? | Decides the Career match pool size |
| D3 | **Book 7 / New Game Plus boundary.** Bk7 is "The God Within — Act 3.5 — New Game Plus". Does MyRISE's "keep playing after the main stories" live in Career as its own NG+ loop, or hand off to God Within? | Decides the post-story loop and whether God Mode OS art belongs in Career |
| D4 | **What are the 2 division-based storylines?** Book 1 Face Run vs Heel Run (this plan's mapping, §3.3)? AWE vs JPCW brands? Or keep WWE-style men's/women's divisions? | Decides the two-storyline structure |
| D5 | **M/F pivotal-choice override.** `CareerPivotalChoiceOverride (M/F)` assumes a men's/women's split. The books name women on the roster (Lady Rhiannon, Astrid) but no women's division. How do M/F paths work in Career? | Decides the override system |
| D6 | **Life in Limbo Match rules + Tag Match of Isolation rules** (shared with Story Mode Q1). | Blocks the Act 1 signature match and the Book 3 tag match |
| D7 | **Zero Point's death** (shared with Story Mode Q2). Dies impaled on rebar in a 1h45m crane match (Book 2), reappears in Books 3 and 5. Real death, worked/kayfabe death, or undone? | Blocks the Book 2 crane match as a playable chapter |
| D8 | **Bannon-as-owner beats.** JPCW handover to Saito + founding The Core — Career endgame beats, GM-mode beats, or both? | Decides the Career/GM boundary at Act 3 |
| D9 | **4-vs-7 Labyrinth gatekeepers** (shared with Story Mode Q3). Seven layers, four named gatekeepers. | Blocks Act 4 chapter assignment |
| D10 | **Tower identity, Books 2 vs 4** (shared with Story Mode Q4). Same tower or different? | Blocks Act 2/Act 4 arena work |
| D11 | **Voice casting approval.** Kokoro fixed voice per character + Qwen3-TTS 3-second references — does the owner approve each character's voice / reference clip? (Never clone a real wrestler without consent — already policy.) | Gates all voice recording |
| D12 | **Theme-brief approval.** ACE-Step entrance/show themes — owner approves each theme brief, or does the lane proceed from the book's brand palette + character? | Gates theme generation (approval gate, not a blocker) |
| D13 | **Preface as Career opening?** The arrest / "It's all mine" / Maime born in the jail cell — is that autobiographical opening the Career Mode opening, Story-Mode-only, or kept out of the game? | Decides the Career opening chapter |
| D14 | **Career calendar.** Do career weeks run on the 9 verified weekly shows, or on the AWE/JPCW calendar of Books 1–3 (before those shows exist)? And who books them — only 2 named GMs exist in all 17 TXTs (§1.1.1), 8 of 9 weeklies have none. | Decides the weekly structure for Acts 1–3 |
| D15 | **Post-story loop content.** After the main stories: NG+ replay as another character, Universe free play, or generated rivalries? (Tied to D3.) | Decides what "keep playing" means |
| D16 | **LP/astrology as gameplay stats?** The books are full of LP numbers and `\text{LP 3}` annotations; the feedback says strip them from dialogue. Do they survive as a Career stat/progression system (LP/Exp as attributes), or are they cut entirely? | Decides the progression stat design |
| D17 | **PreviousYear 24 files.** Drop 2K25's story outright, or keep a "previous year" recap chapter? | Small; decides the drop row in §3.6 |

## 3.13 Sources

- This file §1 (inventory, 2026-11-23): MyRISE §1.3.1, promos §1.2.6, Performance Center §1.3.2, Story Mode / 136-count §1.4.1, GhostWriter §1.4.3, Cutscene engine §1.4.2, rosters §1.8, GMs §1.1.1, weeklies §1.2.1, belts §1.2.9.
- `bannon-story-mode.md` §0–§6 — Story Mode plan, canon summaries, real-writer rules, owner questions, build order. (Books 4–6 beats in §3.3 above are SUMMARY-level from here until the TXT grep pins lines.)
- `bannon-2k26-show-universe-island.md` §2.4 (MyRISE), §2.6 (promos, Performance Center), §3.3 (BANNON_CAREER + BANNON_STORY Acts), §4.2 (2K26 MyRISE → Bannon career paths).
- `bannon-bk2-videos-voiceovers-all-modes.md` — BK2/MP4 decision, 3 MP4s per chapter, Kokoro-82M #1, Qwen3-TTS #2, RTR rule, `VOICE_CAST.json` / `CUTSCENES.json`.
- `bannon-missing-voice-music.md` — ACE-Step 1.5 #1, Stable Audio 3.0 #2, theme/jukebox/bed plan.
- `bannon-story-mode-objectives-count.md` — 27 named / 34 minimum matches (the 136 discrepancy, D2).
- `bannon-universe-gm-rosters-shows/rosters-from-books.md` — 9 weekly shows verified verbatim; corpus table (17 narrative/reference TXTs, 41,404 lines); 86 book-named people.
- OTTR TXT books (file + line cited inline): Bk1, Bk2, Bk3, Bk3-fin, Bk5-pt2, Bk7, cast file, Claude feedback file.
- Owner decisions, 2026-11-22 (MEMORY.md): Career Mode renamed from MyCareer/MyRISE, plays like 2K26 first, pick ANY character MDickie style, then modify RTRs/cutscenes/stories to fit OTTR; Story Mode / God Within / Career definitions; rewrite-better + flag-AI-as-we-go; no WWE branding stays.
- **Not a source:** any match, chapter number, outcome, or line of dialogue not cited above. Those are TXT-GREP or GAP, labelled as such throughout.

