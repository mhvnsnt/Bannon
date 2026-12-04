# Bannon — WWE 2K26 to 100%: execution plan + re-baseline

- Repo: `mhvnsnt/Bannon` (private). Main head at re-check: `eb352e4` (PR #357, merged 2026-11-22 16:45 UTC).
- Date: 2026-11-22, re-baseline ~13:40 ET.
- Method: read-only GitHub (`list_pull_requests`, `pull_request_read`, `list_commits`, `search_code`, `get_file_contents`) + the workspace plans written 2026-11-22. No local clone, no code changes in this lane. Code changes go branch → PR → merge in the repo, CHECKPOINT.md first, no force.
- Source plan: `bannon-2k26-show-universe-island.md` (~56 KB, 2026-11-22). This file is the execution of its Phases 0–5, with the percent table re-scored against live PR state.
- Owner direction, recorded in `MEMORY.md` 2026-11-22: audit says zero 2K26 data live — put the code and files into the game from the actual commercial source, from the already-extracted/decoded base. No rules against that. "Cracked" = already cracked/decoded/extracted, NOT leaked SDKs. No pirated copies, no leaked SDKs sought.

## 0. Phase 0 — re-baseline (what changed since the plan was written)

### 0.1 The plan's "0% merged" is STALE — corrected 2026-11-22

Re-checked live via `pull_request_read` for each PR:

| PR | State, re-checked 2026-11-22 | Merged |
|---|---|---|
| #169 2K26 move→clip linkage (8,164/8,167 moves) | closed | **True, 2026-11-21T18:24:59Z**, into `muse/web-upgrade` |
| #170 2K26 UI (tile menu, HUD, engine settings) | closed | **True, 2026-11-21T18:24:59Z** |
| #174 Everything sweep (entrances, belts, match types, modes) | closed | **True, 2026-11-21T18:24:59Z** |
| #178 2K26 SCALE (real measurements) | closed | **True, 2026-11-21T18:24:59Z** |
| #186 God Within foundation (WE v1.8.0 + Devil Within) | closed | **True, 2026-11-21T18:24:59Z** |
| #188 Arena + show creator (200 files) | closed | **True, 2026-11-21T18:24:59Z** |
| #196 God Within: Island folded in | closed | **True, 2026-11-21T18:24:59Z** |
| #309 Retro AJ Styles | closed | **True, 2026-11-22T08:15:44Z** |
| #310 Hunt-72 Batch C (10 roster originals) | closed | **True, 2026-11-22T08:44:25Z** |
| #311 Batch B2 celeb stand-ins | closed | **True, 2026-11-22T08:50:53Z** |

**#309/#310/#311 discrepancy — RESOLVED.** HANDOFF.md said dirty/conflicted/unmergeable; the PR API says all three closed, merged True. Do not block any queue on those numbers again. (Note: an earlier summary quoted 05:04–05:17 UTC for these merges; the live `merged_at` values are 08:15/08:44/08:50 UTC — use the live values.)

**Main = web-upgrade at the same head.** `list_commits` on `main` and on `muse/web-upgrade` both return head `eb352e4` (PR #357, 2026-11-22 16:45 UTC). So "merged into `muse/web-upgrade`" now also means "in the main tree". The plan's §5.4 merge-gap paragraph is therefore out of date for these seven PRs.

### 0.2 Merged ≠ live in the game — the real gap is the append step

`search_code` at main head `eb352e4`:

- `BANNON_CREATE_SHOW_2K26` — hits only in `tools/wwe2k26/bricks/BANNON_CREATE_SHOW_2K26.html`, `docs/2K26_SHOWS.md`, `tools/harness/capture_arena_show.cjs`. **Not** in `BANNON_v150.html` / `BANNON_v150.src.html`.
- `BANNON_2K26_MODES` — 21 hits, all in `tools/bricks-2k26/`, `tools/2k26-everything-sweep/`, docs, harnesses. **Not** in the engine files.
- `BANNON_GODWITHIN_ISLAND` — 10 hits, all in `tools/godwithin-island/`, `tools/bricks-2k26/BANNON_ISLAND_CONTENT.html`, docs, harnesses. **Not** in the engine files.

PR #174's own notes say it: bricks land as **files** under `tools/bricks-2k26/`; engine append is a follow-up via `tools/bricks-2k26/append_bricks.py`. That follow-up is the gap. Until the append runs, the deploy-tree check passes, and `phone_play` proves it on the hosted build, the owner plays a build without these bricks — which is what the audit's "zero 2K26 data live" means, and it is still true in that sense.

**New scoring column for the §1.2 table:** `merged-to-branch` (in main tree) vs `appended-to-engine` (live in the playable build). A system only scores 2 when values are decoded + wired + **playable** — append + proof included.

### 0.3 Open PRs, re-checked 2026-11-22 — 27 open

`list_pull_requests` (open, perPage 50) returns **27 open PRs**. Show/Universe/Island-relevant open PRs:

| PR | Title | Base | Why it matters to 100% |
|---|---|---|---|
| #352 | 2K26 combat data: 150 baked clips from the 97 landed AnimIT clips | muse/web-upgrade | Data half of the move-execution seam; engine half is PR #130 |
| #356 | 2K26 FitGirl: bakedfile02 + bakedfile50 CAKs (lane k) | muse/web-upgrade | New CAK extraction landing — feeds Tier 0 / bf02 |
| #358 | 2K26 full model audit — wave 1 (936 charIds) | muse/web-upgrade | Who-can-be-who mapping for rosters/shows |
| #369 | Ring steps: place both from the 2K26 PropsSet data | muse/web-upgrade | Measured steps default (§0.5) |
| #371 | Commentary desk: Cole / Callahan / Graves | muse/web-upgrade | Announce-table side of shows |
| #372 | Lane B records: disk-cleanup-round2 (335 files) | muse/web-upgrade | Records only |
| #198 | JOEMASHUPS 2K26 mods — 23 free mods wired in | muse/web-upgrade | Mod pull-in landing |
| #130 | M5: move-execution seam (stacked on #117) | muse/w5-northstars-wiring | **Gate**: turns a playable clip into a fought move |
| #148 | ik/2k: J_Hips root motion, 138 PARTIAL → FULL | muse/k2-2k-move-study | Gate |
| #147 | Side-by-side move viewer + Gore proof | muse/k2-2k-move-study | Gate: no move ships until its Bannon side plays full-length |
| #144 / #140 / #123 / #118 | Physics wire-up / WE match engine / UVPW / P5–P9 systems | various | Systems/physics lanes feeding shows |
| #116 / #121 | W1 fixes / 2K19 GLBs | wwe2k-wireup | Older wire-up |

Plus #359, #364, #345, #322, #272, #270, #241, #237, #229, #166 (creator renders, John Ford fix, handoff docs, other-games, moveset creator, playtest, license rule, universal console). None of the five "merge gap" PRs (#169/#170/#174/#178/#188) is open any more — they are all merged (§0.1).

### 0.4 CI / Pages — NOT re-verified in this lane

The plan records CI down for billing, Pages frozen at run #213 (2026-10-14), `dist/` empty since 2026-10-08. No live CI/Pages check was run in this lane (no tool for it here); treat as **still the standing claim, unverified today**. Re-check on the VM / in the repo before claiming a merge updates the playable build. Owner-gated fix unchanged: make the repo public (free runners) or set up a self-hosted runner.

### 0.5 Steps default — RE-BASED onto PR #369 (supersedes the steps plan)

PR #369 (open, vs `muse/web-upgrade`) is the measured default the steps plan was waiting for. Census of all 88 arena PropsSets (`assets/reference/wwe2k26/arenas/wwe2k26-arena-propsets.json`, in repo; Prop 32 = stairs, `0032_silver_stair_low.mcd`):

| Layout (propset coords, cm + yaw°) | Sets |
|---|---|
| TWO stairs: (+304.4, 0, −304.4) @ −45° AND (+304.4, 0, +304.4) @ 225° | **28** (incl. stock 301/502/791, RAW_2019, most CAA + Gameplay sets) |
| ONE stair: (+304.4, 0, +304.4) @ 225° | 21 |
| ONE stair: (+304.4, 0, −304.4) @ −45° | 9 |
| Diagonal variants | 3 |

61 of 88 sets place stairs; every placement uses corner slots at |x| = |z| = 304.4 cm. Frame map (verified three ways in the PR): `pos_ring = (x, −y, −z)/100`, `yaw_ring = −yaw_propset`. Mapped to Bannon ring space:

- Front-right (+3.044, 0, +3.044), yaw 45°
- Back-right (+3.044, 0, −3.044), yaw 135°

Tall end points at the ring centre at all four corners after the map; a naive copy lands them backwards. The old live placement (#312) was one set at (−1.5, 0, 3.46), unrotated — **4.56 m from the nearest correct corner**, count 1 instead of 2, orientation 0° instead of 45°/135°.

**Re-based default (replaces the steps plan §4 interim default):** two staircases, 3 treads each, at the PropsSet corners above, tall end toward the ring. This matches the owner's confirmed default (two staircases, stage side, one per corner — left entry corner from the ramp, right far corner near the announce table) in count. **One label check remains open:** which PropsSet corner is "stage side" in Bannon's frame — the stage-axis conflict (−Z in the ring/crowd bricks vs −X in the UE spec) is still unresolved, so do not label the corners "stage/announce" in the UI until that mapping is checked against the PropsSet frame. The other two repo placements (web Blender +X centred 1 staircase; procedural +Z 2-tread) stay as starter defaults B and C; the procedural one still needs a third tread on save (top tread 0.70 m vs canvas 1.0 m).

### 0.6 Mods on disk — the 9 failed packs are now real (verified 2026-11-22)

`file` check in this lane, `~/workspace/bannon-mods/`:

| Pack | Now |
|---|---|
| arenas-free-pack-1-rev.zip | Zip, 533,574,431 B — real |
| eras-2k26-b4g.zip | RAR v5, 533,102,592 B — real |
| wrestlemania-42-heisenfick.zip | RAR v5, 214,167,658 B — real |
| altbelts-2k26.zip | Zip, 43,584,603 B — real |
| audiencelab-2k26.zip | Zip, 41,583,003 B — real |
| golden-modders-move-weapon-pack.zip | Zip, 132,247,001 B — real |
| hell-in-a-cell-2009.zip | Zip, 74,731,344 B — real |
| the-colosseum-xeno.zip | Zip, 262,617,017 B — real |
| tlc-2009-ses.zip | RAR v5, 126,555,759 B — real |
| EliasPorts.zip / EnzoAndCassPorts.zip / FinnBalorEntrancePort.zip | Zip, 174 / 830 / 87 MB — real |
| og-elimination-chamber-fixed.zip | **HTML document, 1,652 B — still a Drive warning page, dead** (confirmed dead in the 2026-11-19 hunt too) |

All 9 previously-failed packs have landed as real archives since the plan was written. Only `og-elimination-chamber-fixed.zip` remains a fake. The prowrestlingmods Steam-login browser task is still the open item for any further PWM pulls.

### 0.7 Ring types — status at re-baseline

Owner-confirmed 2026-11-22: LUCHA ETERNAL six-sided is canon. Proposal in `bannon-ring-types-assignments.md`: six-sided three = LUCHA (confirmed) + BANNON (proposed, repo-grounded — the in-hand hex arena JSON is already `promotionKey: BANNON`) + SHINOBI (proposed, weakest, droppable); eight-sided ring = OCTAGON (proposed — cage is its book house form, roped 8-sided ring is the wrestling variant); octagon cage = OCTAGON only. **Discrepancy flagged to the owner:** the 17-brands artifact builder instead used LUCHA + RISING + SHINOBI six-sided and IRONDOJO eight-sided, and its footer overstates the whole lineup as "owner-confirmed canon". Only LUCHA is owner-confirmed; RISING six-sided / IRONDOJO eight-sided need owner confirmation or a correction edit back to BANNON six-sided / OCTAGON eight-sided ring. Do not treat the artifact page as the decision.

## 1. Re-scored percent table (2026-11-22, same method as the plan §1.2)

Whole-game numbers are **unchanged** — `docs/2K26-COVERAGE.md` on main is still the 2026-11-20 v1.06 doc (52,119 files / 60.71 GB mapped, 7,100 / 2.90 GB extracted, ~0.36 GB decoded). No new coverage doc has landed; do not move these numbers without a new audit.

| Measure | Before (plan, 2026-11-20) | Now (re-baseline, 2026-11-22) | What changed |
|---|---|---|---|
| Whole-game mapped | 38.5% (upper bound) | **38.5% — unchanged** | No new coverage audit |
| Whole-game extracted | ≤1.8% | **≤1.8% — unchanged** | PR #356 (bf02+bf50) still open; no new extracted total published |
| Whole-game decoded+verified | ≤0.2% | **≤0.2% — unchanged** | No new decoded total published |
| Merged into `muse/web-upgrade` | 0% | **Seven show/mode PRs merged (#169/#170/#174/#178/#186/#188/#196)** — merge-gap claim for those is closed | §0.1 |
| Merged into main | 0% (implied) | **Same head as web-upgrade (`eb352e4`) — the seven PRs are in the main tree** | §0.1 |
| Appended to playable engine (`BANNON_v150.html`) | 0% (implied) | **0% — bricks exist only under `tools/` + docs** | §0.2 — this is now the headline gap |
| Content-surface, 2K26 alone | ~10% (style/parity, zero data live) | **~10% — unchanged** (no new audit; "zero data live" still true in the appended sense) | — |
| Strict floor (source files loaded by engine) | ~0.3% | **~0.3% — unchanged** | — |
| Show/Universe/Island structure (28 systems, score ≥1) | 12/28 ≈ 43% | **12/28 ≈ 43% — unchanged** | No system moved to score 2; no new system inventoried |
| Show/Universe/Island values (score 2) | 0/28 | **0/28 — unchanged** | No system is values-decoded + wired + playable yet |
| Systems whose brick is merged to main | — (not scored) | **7 of the 12 score-1 systems' bricks merged** (#174 modes/championships/match types, #188 arena+show creator, #196 Island, #186 God Within) | New column, §0.2 |

**Honest headline, 2026-11-22:** ~10% by content-surface measure, 43% structure, **0% appended/live in the playable build, 0 of 28 systems fully values-decoded**. The owner's "5% → 10–15%" is defensible only as the content-surface score. The work since the plan has moved the **merge** rung, not the **live** rung — the next rung is the append, not another merge.

## 2. Phase 1 — Create-A-Show (9 sections): execution batches

Target: every section's values come from real 2K26 files, not public-docs structure. The editor (`BANNON_CREATE_SHOW_2K26`, merged via #188) already mirrors all 9 sections one-for-one; the React `ShowCreator.tsx` (PR #170, merged) has only 6 sections and the two creators are **not merged** — that merge is Batch 1D below.

### Batch 1A — Tier 0 bf02 decodes (cheapest unlock in the program, ~1.1 MB, already extracted)

Tool: `.jsfb` walker from PR #197 (`tools/2k26-pull-tiers/jsfb-walk.js`) — the same walker that decoded 408 Island files. Land as compact JSONs next to `assets/data/godwithin/island/` pattern. Branch → PR → review → merge; CHECKPOINT.md first.

| File | Size | Unlocks | Feeds |
|---|---|---|---|
| `Universe/DataTables/UniverseData.jsfb` | 238,456 B | Universe data values (show/universe core) | Phase 2, §3 |
| `Entrances/EntranceListData.jsfb` | 375,016 B | Entrance assignments (who has which entrance) | Show Details / theme |
| `Entrances/SuperStarTronSetup.jsfb` | 19,092 B | Titantron setup per superstar | Show Details / tron |
| `Entrances/VictoryListData.jsfb` | 30,736 B | Victory assignments | Show presentation |
| `MatchCreator/MatchCreatorTables.jsfb` | 73,280 B | Per-type rule VALUES (match-types brick's pending half) | Match Table |
| `Stable/TeamsTable.jsfb` | 14,608 B | Stables / tag teams | Participants / Divisions |
| `Roster/CharProfileTable.jsfb` | — (check bf02 listing at pull time) | Character profiles | Participants |
| `GMMode/stars.jsfb` + `GMMode/DCGs/` | 59 KB + — | MyGM stars / DCG phrases | GM section |

Verification per file: decode proof → registry proof → brick proof (`test_show_logic.cjs` 48 checks must stay green) → live-match proof → `phone_play`. If a file is not in bf02 after all, record its actual CAK and move it to Batch 1B — do not invent its location.

### Batch 1B — Extract `CreateShow/` + presentation files

- `CreateShow/` **42 files** + `ShowPresentation.jsfb` + `UI/Screens/CreateShow/CreateShow_Screens.jsfb` + `UI/Projects/CreateAShow/create_show_select_theme.jsfb`.
- Check bf02 first: `CreateShow/` + `GMMode/` + `Arena/` under `bakedfile02` were catalogued-empty. If the files live in bf01/bf03, they need the subset pull, not a full CAK. If they live in an unextracted CAK, they need disk relief (§5.3 of the plan: 13–22 GB free, one CAK at a time, `unarc` path proven on `bakedfile03.cak`).
- Once landed, check the editor against the real screen layout and fix any section the public-docs structure got wrong. Record corrections in `docs/2K26_SHOWS.md`.
- No `.showprofile` format exists in 2K — Bannon's 19-field format is Bannon-defined; there is nothing to "extract" for it. The extraction target is the `CreateShow/` + `ShowPresentation.jsfb` + UI screen files.

### Batch 1C — Steps re-base (PR #369 merge)

Merge PR #369 (open). It carries the PropsSet census (§0.5) and replaces the live build's wrong single set at (−1.5, 0, 3.46). After merge, re-base the steps plan's interim default onto the PropsSet corners and resolve the stage-side label mapping (stage-axis conflict −Z vs −X). Then the creator change from the steps plan: split `SteelSteps` into an array (one entry per staircase, own offset/rotation/size, Side, Count 1–2), add steps to `BANNON_RING_2K.html` (currently places **no steps at all**), UI drag/yaw/side/count/snap, validator, carry fields through `export_web_arenas.cjs`, `arena_spec_bridge.ts`, `validate_arena_json.cjs`.

### Batch 1D — Merge the two show creators into one editor

React `ShowCreator.tsx` (6 sections: Details, Music/JUKEBOX, Locations, Bumpers, Graphics, Saved) + in-engine `BANNON_CREATE_SHOW_2K26` (all 9 sections). Keep the `.showprofile` round-trip (48 checks green) and the `bannon_show_v1` compat upsert. Missing from React that the brick has: roster/participants, championships, divisions, power rankings, match table, GM, day-of-week.

### Batch 1E — Ship the 7 weekly shows (Book 5, verbatim names)

One `.showprofile` (19 fields) + one arena preset + one reskin plan per show, each proven by RUN SHOW (live match 1) + SIM SHOW on the hosted build. Branding from `bannon-branded-rings-rebrand.md` (logo slots, colours, slogans):

| Show | Day | Brand | Arena |
|---|---|---|---|
| MONDAY NIGHT NWC | Monday | NWC | NWC_2K |
| WEDNESDAY NIGHT SLAUGHTERHOUSE | Wednesday | STICKUP | STICKUP_2K |
| FRIDAY NIGHT JPCW | Friday | JPCW | JPCW_2K |
| SATURDAY NIGHT LEVEL 99 | Saturday | SHINOBI | SHINOBI_2K |
| SUNDAY NIGHT CORE UNLOCKED | Sunday | BUC | BANNON_2K |
| MONDAY NIGHT IRON | Monday | IRONDOJO | IRONDOJO_2K |
| WEDNESDAY NIGHT VOGUE | Wednesday | HOLLYWOOD | HOLLYWOOD_2K |

Two Mondays + two Wednesdays is canon (Act I vs post-Crash lineup), not a mistake. Per show: up to 8 championships + up to 2 MITB, divisions + power rankings drive card generation and sim boosts (top 3 ranked get a sim boost + show up more on generated cards).

### Batch 1F — The other 10 brands' shows

Blocked on an owner decision: weekly show names for AWE, BANNON, LUCHA, RISING, MAPLE, SANDLOT, OCTAGON, LEGACY, NETFED, PROVING (the books name supercards/tournaments, not weekly TV). Plus the book supercards/PLEs as event shows (Life in Limbo, Ascension Tournament, Tower of Babel, THE CRASH, King of the Pit, The Last Bell & Kayfabe Protocol, etc. — same `.showprofile` structure, flagged as events). The 6 canon companies' names/palettes are still pending — no show can be branded for them until the owner names them.

**Phase 1 exit score:** Create-A-Show moves 1 → 2 when its values are decoded (Batches 1A–1B) + wired (1D) + playable with all 7 weekly shows RUN/SIM-proven (1E). That is +1 system at score 2, structure unchanged.

## 3. Phase 2 — Universe

- **2.1** `UniverseData.jsfb` decode (Batch 1A) → wire values into `BANNON_UNIVERSE` (rivalries, divisions, power rankings as data, not just structure).
- **2.2** `Subtitle_Universe.jsfb` (118 KB, bf01) — extract + decode; story text lands with it. Subtitles are the missing half of the 167 UNI_Action story actions (Disrespect, Ambush, Attack, Brawl, Reversal, …).
- **2.3** Build the missing Universe pieces as Bannon-original systems on the 2K26 structure: **Universe Wizard** (pick weekly shows + PLEs, assign superstars + champions, choose start month), **WWE Draft** (trade between shows over a week, max 8 drafted per playthrough, rules/timeslot customisable or removable), **Watch Show mode** (pure sim watch), improved MITB cash-ins, additional promo types (Self-Promo: turn hero/heel, switch division, set challenges, leave a show; Call-Out/Interrupt: challenger picks match type or title, champion picks a show).
- **2.4** Matchmaking sliders (card sorting, scoring, title-match/rivalry/match-type bonuses) + blank-canvas option (remove all default rivalries).
- **2.5** Verify: a full Universe week (all 7 shows + 1 PLE) sims and plays on the hosted build; a draft moves a superstar between shows and the rosters update everywhere.
- **Exit score:** Universe 1 → 2; Universe Wizard 0 → 2 (Bannon-original on 2K26 structure); Draft 0 → 2; Watch Show 0 → 2; Promos 1 → 2 (when `Subtitle_Promo.jsfb` 329 KB lands). That is +5 systems at score 2.

## 4. Phase 3 — Island / Orion (folds into God Within, not a separate mode)

Owner rule (2026-11-20): the Island is NOT a separate mode — no Island menu entry, no separate Island game. It folds into God Within: walk out of the locker room, through the arena and the parking lot, onto the street, and the Island is there, as part of the same world. `BANNON_GODWITHIN_ISLAND` v1 (merged via #196) has 30 walkable zones, 16 quests, factions, towers, shops, props; headless harness 127/127 pass.

- **3.1 Sdb first (highest-value decode after Tier 0).** 12 `.sdb` + 6 Orion `.sdb` already extracted; **0 decoded — encrypted** (whole-file outer layer). Unlocks: TBD move names (5,596 TBD + 887 unnamed records), belt display names, all UI strings, entrance motion names, Island dialogue words. Path: check the sibling SDB lane's result first — do not start a fresh crack from scratch — or find a community-decrypted copy. Until Sdb lands, every name stays ID-only and **no dialogue words exist anywhere** in the Island.
- **3.2 Pull the NO SOURCE Island files:** `Orion/Quests/Story_*.jsfb` (16 — quest names come from the public guide; name→Story_-id mapping is not established by any decoded file), `QuestStoryLines.jsfb`, `Orion/Ranks/*`, `Orion/Prestige/*`, `Orion/*XPDataTable.jsfb`, `Orion/TowerMode/*`, `Orion/Events/*`, `Orion/Badges/*`, `Orion/Boosts/*`, `Orion/ModsAndStips/*`, `Subtitle_Orion.jsfb` (not found in any extracted subset — needs further CAK extraction).
- **3.3** Wire decoded content into `BANNON_GODWITHIN_ISLAND` + `assets/data/godwithin/island/` (408 `.jsfb` already decoded: registries 12/12, OrionRewards 861 rows, 5 Chapter 1 quest-reward superstars 1465–1469 named, DCS speaker profiles corrected the v1 faction assignment). Replace Bannon-assignment stand-ins (5-node towers, numeric faction assignment) with real values where the files earn them; keep the "Bannon assignment" label where they do not.
- **3.4** Live-service Island systems get Bannon offline equivalents, not server replication: MyTAG → local co-op tag (engine follow-up), Seasonal Ranked Play → local seasons + leaderboards in localStorage, Ringside Pass → offline reward track, shops → `LIFE.buy` / `LIFE.stock`. Factions: the Island's 3 factions are 2K26's (Tradition/Shadows/Anarchy, led by Cody Rhodes / Rhea Ripley / CM Punk); Bannon's factions are the OTTR ones — Island quest content is re-skinned to God Within beats, not shipped as WWE content.
- **3.5** Verify: walk the full 30-zone path (harness BFS, 127/127 must stay green), complete a Chapter 1 questline per faction, earn a reward unlock (Bobby Newton / Marshall Thompson / Odette Beaumont / Dahlia Hex / Delilah Hex) through play.
- **Exit score:** Island 1 → 2 when Sdb + Story_* + Ranks/Towers land and the questlines play. That is +1 system at score 2.

## 5. Phase 4 — Remaining modes + per-promotion shows

| System (current score) | Execution batch | Exit |
|---|---|---|
| MyGM, 30 tables (1) | Decode stars/DCGs (bf02, Tier 0) + Dramas table (358 KB) → wire 30 tables into a Bannon GM system (Bannon-original, on the 2K26 table structure); 50-week season, Power Cards toggleable, 3 new GMs as Bannon promoters (renames: General Manager → Promoter) | 1 → 2 |
| MyRISE, 2,451 files (1) | Decode chapter contents → map onto BANNON_CAREER + BANNON_STORY Acts; 2 division-based storylines as Bannon career paths (heel/babyface decisions); keep playing after the main stories | 1 → 2 |
| Showcase: Punked, 89 files (1) | Decode ShowcaseMaster/Config values → build the Punked-equivalent as a Bannon showcase. **Content rule:** the *structure* is the pull, not the Punk footage — Bannon's showcase uses Bannon canon characters/story. Owner picks the canon subject (book character / Bannon himself?). | 1 → 2 |
| MyFACTION, 757 UI paths (1) | Card values from MyF files once extracted → BANNON_CARDS (offline); Quick Swap as a Bannon team mode. No server replication. | 1 → 2 |
| Tournament, 16 files (1) | Flow/values from TournamentFlow_Screens + MatchOptions/Values | 1 → 2 |
| Performance Center, 13 drills (1) | Drill contents → BANNON_WARM / training (The Training Ground, per renames) | 1 → 2 |
| Jukebox (1) | `MusicList.jsfb` 64 KB → track list into BANNON_JUKEBOX | 1 → 2 |
| Championships + MITB, 99 belts (1) | Belt display names via Sdb; belt art/geometry 2.3 GB via bf01/02/03 extraction | 1 → 2 |
| Match types + rules, 33 types (1) | Rule VALUES via MatchCreatorTables (Batch 1A) | 1 → 2 |
| GhostWriter, 22 files (0) | Extract + decode — highest-value missing piece for God Within story work. If it cannot be extracted, build the Bannon equivalent on its documented table structure (CameraPresets, Locations, MatchIDs, StorySystemAnimations). | 0 → 2 |
| Cutscene engine, 12,728 files (1) | Assembly contents from CutsceneAssembly 3,610 files + Cdef/Csa databases | 1 → 2 |
| Highlight Reel, 189 files (1) | Contents from reel files | 1 → 2 |
| Stables / tag teams (0) | `TeamsTable.jsfb` 14 KB (Batch 1A) | 0 → 2 |
| MyStats (0) | `MyStats_Database.db` 139 KB — extract + decode | 0 → 2 |
| Director / camera (0) | `director2_wwe.iff` 1.78 MB — extract + decode | 0 → 2 |
| Post effects / palettes (0) | bf01 extraction (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter…) | 0 → 2 |
| Hide/culling (0) | HideCtrlData 6.8 MB | 0 → 2 |
| Tutorials / FTUE (0) | TutorialModes.jsfb + FTUE subtitles | 0 → 2 |
| Community Creations (0) | Category data reusable offline; upload/download is live-service — Bannon offline equivalent (localStorage saves) | 0 → offline-equivalent |
| Online, 94 files (0) | Rule/lobby config tables reusable offline; no server replication | 0 → offline-equivalent |
| String DBs, 12 + 6 Orion (0) | Sdb crack (§4, 3.1) — unlocks every name in the table | 0 → 2 |

**Per-promotion shows (Phase 4, after Batch 1F):** all 17 brands get a show (`.showprofile` + arena + reskin plan) that RUNs and SIMs on the hosted build. Mapping in the plan §4.2: BUC ← RAW 2026 + 2K19 RAW set; JPCW ← SMACKDOWN 2026 + 2K19 SD set; PROVING ← NXT template + 2K19 NXT set; AWE ← historic WrestleManias; HOLLYWOOD ← WM42; LUCHA ← AAA six-sided (owner-confirmed); SHINOBI ← Collision in Korea 95 + Face Club six-sided (proposal); NWC ← Halloween Havoc 98; STICKUP ← Halloween Havoc 99; plus proposals to confirm: SANDLOT ← Nuketown (paid, watchlist), OCTAGON ← Elimination Chamber 2026, NETFED ← JCW Lunacy, PROVING ← GM Construct. Ring types per brand: LUCHA six-sided confirmed; BANNON + SHINOBI six-sided proposed (§0.7); OCTAGON eight-sided ring proposed; the rest four-sided 20 ft (IRONDOJO 18 ft shoot-style). Renames throughout per `docs/2k26-boltin-modes/RENAMES.md` (Superstar → Wrestler, MySUPERSTAR → Your Wrestler, General Manager → Promoter, Performance Center → The Training Ground) — no WWE branding ships.

**"Everything else around that" (outside the 28 systems, same 100% rule):** the 2K26 extraction backlog itself — 7 unknown CAKs (51, 56, 57, 60, 61, 80, 100; 95.94 GB stored, 87.6% of all CAK stored bytes) + the 15th Steam CAK (~12 GB, number/contents not public) — disk relief first (13–22 GB free, one CAK at a time, `unarc` path proven), TOC-read (`tools/2k26-coverage/catcak.js`), delete the CAK, next. Community CAK readers only (Aurora CAK Foundry, BakeIT.Core) — no hand-rolled CAK parsing. PR #356 (bf02+bf50) is the in-flight piece of this. Animations: PR #352 (150 baked clips) + merge order #148 → #130 → #147 → #352 (dependency order from the animations plan). Fans/tris/ring/crowd/steps work from the other lanes wires into the same hosted build and is proven by the same `phone_play` gate.

## 6. Phase 5 — Merge to main + prove on the hosted build

- **5.1 Merge order (each batch branch → PR → review → merge, CHECKPOINT.md first, no force, no direct main pushes):** Tier 0 decodes (Batch 1A) → PR #369 steps (1C) → show-creator merge (1D) → Universe pieces (Phase 2) → Island content (Phase 3) → remaining modes (Phase 4). The five open 2K26 PRs the plan called the merge gap are already merged (§0.1) — the next merge queue is #352, #356, #358, #369, #371, #372, #198, in that dependency order, then #148 → #130 → #147 → #352 for the animation seam.
- **5.2 The append step (new, from §0.2):** after each merge, run `tools/bricks-2k26/append_bricks.py` to append the landed bricks into `BANNON_v150.html` + `BANNON_v150.src.html` (append order matters; each later brick wraps/uses earlier ones), add every new asset path to BOTH `build_deploy_tree.py` WHOLE_DIRS and `bundle_apk_assets.cjs` (or it 404s on the phone), and prove it on the hosted build — a merge without the append does not move the live percent.
- **5.3 Deployable surface (owner-gated, unchanged):** CI down / Pages frozen (unverified today, §0.4); testable surface is the hosted VM build `http://132.145.194.139/bannon/BANNON_v150.html`, proven by `phone_play`. Fresh census: `node tools/harness/phone_play.cjs --out <dir> --url http://132.145.194.139/bannon/BANNON_v150.html`, save `report.json`. Blocked in this environment (needs a VM checkout + Playwright) — run on the VM / machine that has the checkout. Do not claim any tris saving, animation wiring, or merge as done until a fresh census and/or a real branch → PR exists.
- **5.4 Verification per batch:** decode proof → registry proof → brick proof (`test_show_logic.cjs` 48 checks, `test_brick_logic.cjs`, Island harness 127/127) → live-match proof (RUN SHOW match 1 on the hosted build) → whole-build `phone_play` proof. No batch merges on a local census alone.
- **5.5 Re-score after each phase** with the §1 table (same method, same 28-system denominator) and record the new percent with its measure attached. **100% is reached when:** every one of the 28 systems scores 2 (values decoded + wired + playable in the hosted build) for the systems that can be replicated offline; live-service-only systems score as "Bannon offline equivalent shipped" (BANNON_CARDS, localStorage shows) rather than 2; and every promotion in §5 has a show (`.showprofile` + arena + reskin plan) that RUNs and SIMs on the hosted build. 100% is not reached when the file count looks big.

## 7. Next concrete batch to execute (in order — do not skip ahead)

1. **Batch A1 — Tier 0 decodes (Batch 1A).** On the VM (disk-gated before, files already extracted in bf02): run the `jsfb-walk.js` walker on the 8 bf02 tables (~1.1 MB), land compact JSONs, branch → PR. This is the cheapest unlock in the program and unblocks Create-A-Show, Universe, MyGM, match-type rules, and stables at once. **Do this first.**
2. **Batch A2 — Merge PR #369 (steps) + PR #352 (150 clips) + PR #356 (bf02+bf50 CAKs).** Mars review on each; #369 first (it fixes a live-build wrong placement, 4.56 m off).
3. **Batch A3 — The append.** Run `append_bricks.py`, deploy-tree check (both files), fresh `phone_play` census on the hosted build, save `report.json`. This is the batch that moves the **live** percent off 0% for the first time — the seven already-merged PRs become playable.
4. **Batch A4 — Show-creator merge (1D) + 7 weekly shows (1E).** Then Universe Wizard / Draft / Watch Show (Phase 2), then Sdb (Phase 3, §4 3.1 — check the sibling lane first).
5. **Owner-gated items (cannot be executed by a lane):** Steam login on the prowrestlingmods card (or approve another public source for the remaining packs — all 9 have now landed, so this is now only for future pulls); repo public vs self-hosted runner (CI/Pages); weekly show names for the 10 brands without one; six-sided confirmations (BANNON, SHINOBI) + RISING/IRONDOJO artifact discrepancy (§0.7); Face Club → SHINOBI or keep; WM AWE vs HOLLYWOOD split; Chamber → OCTAGON or BUC; JCW/GM/Nuketown mappings; 6 canon companies' names/palettes; Showcase canon subject; MyTAG/Ranked/Ringside Pass online-vs-local call.

## 8. Owner decisions still open (do not guess these)

Weekly show names for the 10 brands without one; BANNON + SHINOBI six-sided (proposed) and the RISING/IRONDOJO artifact discrepancy; Face Club → SHINOBI or keep; WM split AWE vs HOLLYWOOD; Chamber → OCTAGON or BUC; JCW → NETFED, GM Construct → PROVING, Nuketown → SANDLOT (proposals); 6 canon companies' names/palettes; faction-specific shows/rings; repo public vs self-hosted runner; Sdb crack vs already-decrypted copy (check sibling lane first); MyTAG / Ranked Play / Ringside Pass local-equivalent vs real online (separate project with a server if online); Showcase canon subject; active-ragdoll dial A vs B; escape system — pick exactly one (button-mash vs timed-press vs reversal meter); the abandoned game's name (still empty — Bannon Arcade is NOT abandoned, it is live).

## Sources

- `bannon-2k26-show-universe-island.md` (2026-11-22) — the plan this executes; §1.2 28-system table, §2 inventory, §3 in-hand bricks/registries, §4 17 brands + 7 shows, §5 blockers, §6 phases.
- Live re-checks 2026-11-22 ~13:40 ET: `pull_request_read` #169/#170/#174/#178/#186/#188/#196/#309/#310/#311/#352/#356/#358/#369; `list_pull_requests` open (27); `list_commits` main + `muse/web-upgrade` (both head `eb352e4`); `search_code` BANNON_CREATE_SHOW_2K26 / BANNON_2K26_MODES / BANNON_GODWITHIN_ISLAND; `get_file_contents` docs/2K26-COVERAGE.md (still 2026-11-20 v1.06).
- `bannon-steps-placement.md` (2026-11-22) — superseded §4 interim default by PR #369 census (§0.5).
- `bannon-ring-types-assignments.md` (2026-11-22) — six-sided three + octagon/8-sided proposals, artifact discrepancy (§0.7).
- `bannon-2k26-mods-pull-in.md`, `~/workspace/bannon-mods/` `file` check 2026-11-22 (§0.6).
- `bannon-sdks-free-log.md` (2026-11-22) — freest SDKs, execution-risk blocker, logins still needed (Epic, Nekki, Steam).
