# Bannon show/mode PLAY proof — headless harness results

- **Date run:** 2026-11-23 ~00:21 UTC (Sun 2026-11-22 19:21 EST). Harness: `node harness.cjs`, 9.4 s, exit 0, 85 checks.
- **Files:** `~/workspace/bannon-show-mode-play/` — `harness.cjs` (runner), `extract_bricks.cjs` (verbatim extractor), `bricks/` (23 live bricks extracted verbatim from the live HTML), `BANNON_v150.live.html` (5,614,597 B snapshot, sha256 `cb20104b…`), `ENG.strings.json` (8,548,195 B, sha256 matches repo manifest), `results.json` (full machine-readable results), `live_build_census.json`, `harness_run4.log`.
- **Method:** the harness loads the verbatim live bricks into a Node `vm` sandbox (DOM/localStorage/THREE/Audio stubs) and executes each system for real — no JSON-existence counting. GitHub was NOT usable (private repo, `gh` not logged in, raw/API return 404 unauthenticated), so all brick code comes from the live HTML snapshot, not from repo files.

## What "PLAY" means here — read before quoting the counts

- **PLAY** = the system's live path executes end-to-end in this harness (e.g. RUN SHOW drives `playMatch` → `MATCH_SETUP` → `startFight` entry with the correct 1v1 setup). The `startFight` entry is **stubbed**: no WebGL/THREE fight renders headless, so **rendered live play on a phone is NOT proven here** — that still needs `phone_play` on the hosted build. PLAY = wiring proven, render not proven.
- **SIM-ONLY** = only the simulation/resolution path executes; no live path exists.
- **BLOCKED** = cannot run: missing function or missing 2K26 value, named in plain words.

## Headline — the 28 systems (§1.2 table)

**6 PLAY, 6 SIM-ONLY, 16 BLOCKED (of 28).**

| # | System | Verdict | One line |
|---|---|---|---|
| 1 | Create-A-Show (9 sections) | **PLAY** | RUN SHOW 7/7 + SIM SHOW 7/7, validate clean, seed 7/7, .showprofile round-trips 7/7 |
| 2 | Universe (167 story actions) | **PLAY** | playMatch live path + bookWeek/simMatch/advanceWeek all execute; 20 fighters, 9 promos |
| 3 | Universe Wizard | **BLOCKED** | No Wizard code anywhere — missing the whole flow (pick shows + PLEs, assign superstars + champions, choose start month) |
| 4 | WWE Draft | **BLOCKED** | No draft/trade/move function in `BANNON_UNIVERSE` or `BANNON_2K26_MODES` — missing Draft rules/timeslot, max-8-drafted-per-playthrough rule, draft pool/event |
| 5 | Watch Show mode | **BLOCKED** | No Watch Show code — missing the pure-sim watch flow |
| 6 | Promos (11 files) | **SIM-ONLY** | 7 promo types listed; `promoBattle` resolves as data/heat — no promo cutscene or dialogue words (`Subtitle_Promo.jsfb` 329 KB missing) |
| 7 | MyGM (30 tables) | **BLOCKED** | 30 tables listed, zero season-sim function — missing a MyGM season engine (season loop, booking, Power Cards, ShakeUps). 479 stars + 63 star phrases exist as data; the sim does not |
| 8 | MyRISE (2,451 files) | **SIM-ONLY** | `BANNON_CAREER.tickWeek()` executes — but that is Bannon's own career-week engine, not 2K26 MyRISE chapters; chapter contents live in unextracted `.jsfb`, `Subtitle_Career.jsfb` missing |
| 9 | Showcase: Punked / Story Mode | **BLOCKED** | Hub lists Showcase only as a count (89 files) — no StoryMaster, no `STY_B1_000…` chapter files, no objectives engine, no chapter-play function |
| 10 | MyFACTION (757 UI paths) | **BLOCKED** | `BANNON_CARDS` exposes only `{news, dialogue, moment, close}` — display layer, no collection/pack/card play; card values in unextracted MyF files |
| 11 | Tournament (16 files) | **SIM-ONLY** | 8-man bracket sims fully (3 rounds, 7 matches, winner declared) — no live bracket play (no `playTournamentMatch`; live play is 1v1 only) |
| 12 | The Island / Orion (808 files) | **PLAY** | 30-zone walk BFS ok, walkTo across distinct LIFE places works, questline 5A completes (talk/match/shop) and opens 101A |
| 13 | Performance Center (13 drills) | **PLAY** | Bannon's 4 training minigames start + score — caveat: the 13 2K26 drills are names only, contents missing |
| 14 | GhostWriter (22 files) | **BLOCKED** | No code — all 22 GhostWriter files missing entirely |
| 15 | Cutscene engine (12,728 files) | **BLOCKED** | No playback — CutsceneAssembly contents missing (3,610 files, refs only) |
| 16 | Highlight Reel (189 files) | **BLOCKED** | No playback — contents missing (refs only) |
| 17 | Jukebox / music | **PLAY** | 16 tracks; all 7 show themes resolve — caveat: lookup/assignment proven, no audio output verified headless |
| 18 | Championships + MITB (99 belts) | **SIM-ONLY** | 99 belts, `setChampion`/`champion` work — no MITB cash-in flow; belt 3D is a procedural placeholder (real belt art/geometry 2.3 GB not extracted) |
| 19 | Match types (33) + rules | **SIM-ONLY** | `applyToMatch` works, but per-type rule VALUES are not live (MatchCreatorTables values decoded in repo, TIER0 brick not appended); beyond singles, types are card/sim only |
| 20 | Stables / tag teams | **SIM-ONLY** | Bannon-original `formTeam`/`seedTeams` work — 2K26 TeamsTable values (40 teams) decoded in repo but NOT live (TIER0 brick missing) |
| 21 | MyStats | **BLOCKED** | No code — `MyStats_Database.db` (139 KB) missing |
| 22 | Director (camera) | **BLOCKED** | No code — `director2_wwe.iff` (1.78 MB) missing |
| 23 | Post effects / palettes | **BLOCKED** | No code — post-effect files in bf01 missing |
| 24 | Hide/culling | **BLOCKED** | No code — HideCtrlData (6.8 MB) missing |
| 25 | Tutorials / FTUE | **BLOCKED** | No code — `TutorialModes.jsfb` + FTUE subtitles missing |
| 26 | Community Creations (27 files) | **BLOCKED** | No code — upload/download is live-service, not replicable offline; no offline pull either |
| 27 | Online (94 files) | **BLOCKED** | No code — live-service; rule/lobby config tables not pulled for offline use |
| 28 | String DBs (12 + 6 Orion) | **PLAY** | ENG live: 112,310 keys, id `1347023978` → "Spear"; sha256 matches repo manifest |

## The 7 weekly shows — RUN SHOW + SIM SHOW (all PLAY)

Shows come from the live build itself (`BANNON_SHOWS`, block 266) — Book 5 verbatim names, full cards (5 matches each), titles, divisions, power rankings, logo slots. `validate()` is clean and `seed()` seeds all 7 with 0 problems. Every participant is a Universe fighter (20-fighter roster from `MOVESET_DB`), so every sim resolves through `U.simMatch` — the `pickByRank` fallback was never needed.

| Show | Day / brand / arena | RUN SHOW match 1 (live path) | SIM SHOW |
|---|---|---|---|
| MONDAY NIGHT NWC | Mon / NWC / NWC_2K | VIPER vs KAGE (Singles) → MATCH_SETUP → startFight entry | 5/5, history 0 → 5 |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | Wed / STICKUP / STICKUP_2K | MORTUS vs VIPER (Singles) → startFight entry | 5/5, history 5 → 10 |
| FRIDAY NIGHT JPCW | Fri / JPCW / JPCW_2K | ZEPHYR vs KAGE (Singles) → startFight entry | 5/5, history 10 → 15 |
| SATURDAY NIGHT LEVEL 99 | Sat / SHINOBI / SHINOBI_2K | VIPER vs SOMBRA_NEGRA (Singles) → startFight entry | 5/5, history 15 → 20 |
| SUNDAY NIGHT CORE UNLOCKED | Sun / BUC / BANNON_2K | KARMA vs QUEEN_TYNESHIA (Singles) → startFight entry | 5/5, history 20 → 25 |
| MONDAY NIGHT IRON | Mon / IRONDOJO / IRONDOJO_2K | VIPER vs KAGE (Singles) → startFight entry | 5/5, history 25 → 30 |
| WEDNESDAY NIGHT VOGUE | Wed / HOLLYWOOD / HOLLYWOOD_2K | ZEPHYR vs FINXSSE (Singles) → startFight entry | 5/5, history 30 → 35 |

`.showprofile` round-trips clean for all 7 (19 fields, `ShowProfileStart`, 677–826 chars each).

## Full Universe week — SIM-ONLY

7 shows + 1 PLE (THE CRASH, built as an event show with a 3-match card incl. a ladder match for the Admin Keys): **38/38 matches resolved**. `advanceWeek` 1 → 2, history 38 → 46, next card re-booked with 8 matches. The week itself is a sim — live play happens per-show via RUN SHOW, not for the week as a whole.

## Draft move — BLOCKED (with the closest available move shown)

No `draft`/`trade`/`moveFighter`/`transfer`/`draftWeek`/`runDraft` function exists in `BANNON_UNIVERSE` (40 public keys listed in `results.json`) or `BANNON_2K26_MODES`. Missing: 2K26 Draft rules/timeslot, the max-8-drafted-per-playthrough rule, a draft pool/event. The closest available move is free-agent re-signing — proven: `U.sign()` moved BANNON from PROVING to BUC — but that is a signing, not a Draft (no draft event, no inter-show trade week, no 8-pick cap).

## Island — PLAY (with two honest caveats)

- `walkable()` BFS: **ok** — 4 distinct places on the 30-zone path, 6 reached over the LIFE exit graph, 30 path steps, missing = [].
- Zones: all 30 resolve, but only **5 exact**; the rest resolve via the brick's fallback chain (`fallback:street` 12, `fallback:arena` 3, others 10). Island places do not exist in LIFE's 6-place graph (ARENA, BACKSTAGE, PARKING, CITY, JAIL, GYM), so zones are mapped onto LIFE places, not matched exactly.
- `walkTo` across distinct LIFE places works: locker → BACKSTAGE, arena → ARENA, parking → PARKING, street → CITY (all `exact`, via `life`). Mapping limit, not a walk failure: `main_hub` also resolves to CITY, so walking street → main_hub reports "travel failed" because `LIFE.goTo` refuses a move to the place you already occupy.
- Questline **5A completes**: start ok → steps talk ✓ / match ✓ / shop ✓ (driven by zone: talk in main_hub, ring win in any ring, visit main_hub shop) → status `done`, hall-clear recorded, reward granted ($100, +200 XP, +500 Island XP — quest 5A has no faction). Chain opens next: **101A status `open`, start ok**.
- Caveat: quest objectives are **Bannon stand-ins** (talk / win in faction ring / visit faction shop). Real `Story_*.jsfb` quest text is unextracted, so this proves the quest state machine, not the real 2K26 quest content.

## MyGM season sim — BLOCKED

`MODES.mygmTables()` lists 30 tables, but the MODES API exposes no season-sim function at all (keys: universeActions, startUniverseAction, universeLog, mygmTables, drills, promos, counts, openHub, isEnabled, setEnabled, status). Missing: a MyGM season engine. The 479 stars + 63 star phrases exist as data; the sim does not.

## Tournament bracket — SIM-ONLY

AWE bracket: pool 9, asked 8 got 8, 3 rounds, 7 matches, winner ATLAS_VANCE (momentum +5). Bracket sims fully; no live bracket play exists.

## Showcase / Story chapter — BLOCKED

Modes hub lists Showcase only as a count (89 2K26 files, PNK chapters). `BANNON_STORY` has relationships/turns/dialogue choices but **no chapters, no objectives, no StoryMaster, no chapter-play function**. Missing values: StoryMaster, StoryModeConfig, `STY_B1_000…` chapter files, `Subtitle_Story.jsfb`, per-character objective paths.

**Count correction:** the brief's "136 matches in books" appears in **no record** — `grep` across the story-mode records finds no "136". The documented floor is **27 named entries / ≥34 playable matches**, true total unknown until the TXT grep (Book 1 alone is 23 chapters with only 3 matches named in the summaries).

## Refuse behaviour — verified (nothing invented)

- `SHOWS.validate()` + `seed()` refuse bad data with named problems (a show naming a non-roster wrestler fails validation; seed refuses, seeds nothing).
- `applyToMatch(unknown type)` → `null` (refuses). `applyToMatch('singles')` applies definitional values and flags `rulesPending2k26 = 'Per-type rule values pending MatchCreatorTables.jsfb extraction'` instead of inventing rule values.
- `U.simMatch` with an unknown fighter → `null` (refuses, no invented winner).
- `BANNON_2K26_TIER0` is **undefined** in the live build (0 hits in the HTML) — no code path can consume Tier 0 values. Named missing-live values: UniverseData.jsfb values (29 shows), MatchCreatorTables.jsfb values (156 configs), TeamsTable.jsfb values (40 teams) — all decoded in the repo but NOT appended and NOT served.
- **One non-refuse, flagged honestly:** `CS.simShow` does NOT refuse for non-Universe fighters — it falls back to rank-weighted `pickByRank`. It was never needed in this run (every show participant is a Universe fighter), but the fallback exists.

## Live-build state at run time (curl, this run)

- `BANNON_v150.html`: HTTP 200, 5,614,597 B, Last-Modified Sun 22 Nov 2026 16:49:46 GMT, ETag `"6b031d2a-55ac05"`. **The host drops connections mid-download** — a single curl truncated at 1.9 MB and 141 KB; the full file needed 6 resumable attempts.
- Marker counts in the live HTML: `BANNON_CREATE_SHOW_2K26` 10, `BANNON_2K26_MODES` 4, `BANNON_GODWITHIN_ISLAND` 11, `BANNON_SDB2K26` 8, `BANNON_2K26_TIER0` **0**, `BANNON_UNIVERSE` 97, championships/matchtypes/entrance 4 each, arena creator 13, `playMatch` 15, `simMatch` 15, `startFight` 151.
- **Change vs the prior lane (2026-11-22 ~22:18 UTC):** that lane found CREATE_SHOW 0× and GODWITHIN_ISLAND 0× in the live build. This run finds them 10× and 11× — **the show + island bricks have been appended and deployed since then**. The "appended/live 0%" claim is now stale for the show/mode bricks. TIER0 is still 0×.
- SDB ENG live: HTTP 200, 8,548,195 B, sha256 `49b46193…` = repo manifest value; 112,310 keys; id `1347023978` → "Spear".
- Tier 0 JSONs live: `match-creator-tables.json` **404** (verified this run); `mygm-stars.json` 200; `tier0-teams.json` and `universe-data.json` returned **000 (connection dropped — inconclusive this run; prior lane verified 404)**.

## What is still needed (in plain words)

1. **TIER0 append** — the decoded Tier 0 JSONs are in the repo; the `BANNON_2K26_TIER0` brick is in none of the three append scripts and is absent from the live build. Appending it unblocks real UniverseData / MatchCreatorTables / TeamsTable values (Universe, match-type rules, stables).
2. **Draft** — build a Draft system (or wire `U.sign` into a draft event with the 2K26 rules: week-long, max 8 drafted, rules/timeslot) — nothing exists today.
3. **MyGM season engine** — tables only; needs a season loop.
4. **Story Mode chapters** — needs `StoryMaster` + `StoryModeConfig` + `STY_Bx_yyy` chapter files + objectives engine; the TXT grep comes first (it sets the true book-match count).
5. **Rendered live proof** — re-run `phone_play` on the hosted build to prove RUN SHOW renders a real fight on a phone; this harness proves wiring only.
6. **MyFACTION, Wizard, Watch Show, GhostWriter** — no code at all; the first three need Bannon-original builds on the 2K26 structure, GhostWriter needs its 22 files extracted.
