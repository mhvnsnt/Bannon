# Bannon — show / mode systems to 100%: consolidated record

Date: 2026-11-23 (lanes run 2026-11-22 evening – 2026-11-23 ~00:23 UTC).
Repo: mhvnsnt/Bannon (private). Main head eb352e4 (PR #357); muse/web-upgrade head 2ce41ce0 (PR #390).
This record synthesises three lanes run in parallel for this task:
- Audit: bannon-show-mode-audit-28.md
- Wiring: bannon-show-mode-wiring.md + bannon-show-mode-wiring/ (patches, bricks, tests, RUN_SHEET.md)
- Play proof: bannon-show-mode-play.md + bannon-show-mode-play/ (harness.cjs, results.json, live build snapshot)

Note: an earlier file at this same path (written by a land-all lane) used the stale
12/28 baseline and the stale "Sdb 0 decoded" claim. This version supersedes it.

## 0. Scoring rule

- Score 2 = values decoded + wired into the playable build + playability proof.
  Decoding alone never scores 2. A brick merely existing as a file never scores 2.
- Score 1 = structure inventoried + registry and/or brick exists. Values may be
  decoded in the repo but not yet wired/playable — still 1, flagged "values in repo, not wired".
- Score 0 = no structure in Bannon and/or no source in hand.
- PLAY (play lane) = the system's live path executes end-to-end in a headless
  Node vm harness against the verbatim live bricks. startFight is stubbed headless,
  so rendered live play on a phone is NOT proven — that still needs phone_play.
- SIM-ONLY = only the simulation/resolution path executes; no live path exists.
- BLOCKED = cannot run: missing function or missing 2K26 value, named.

## 1. Headline counts

Audit (structure/values):
- Score 2: 1 of 28 — String DBs only
- Score 1: 16 of 28
- Score 0: 11 of 28
- Structure (score >= 1): 17/28, about 61%

Play (headless harness, 85 checks: 62 PLAY / 7 SIM-ONLY / 16 BLOCKED):
- PLAY: 6 of 28
- SIM-ONLY: 6 of 28
- BLOCKED: 16 of 28

Baseline correction: the old §1.2 table's own rows count to 15 at score 1 and
13 at 0, not the labelled "12/28, about 43%". Correct old baseline was 15/28,
about 54%. Every doc repeating "12/28" inherited the miscount.

What changed since that corrected baseline:
- String DBs 0 -> 2: decoded 2026-11-21, PR #227, 714,104 strings; brick
  BANNON_SDB2K26 appended and live-served; ENG verified string-level from the host.
- Stables 0 -> 1: TeamsTable.jsfb decoded 2026-11-20, 40 teams in repo.
  Values in repo, not wired.
- Values decoded in repo but not wired (still score 1): Universe (29 named shows),
  Match types (156 configs), MyGM (479 stars + 63 phrases), Championships
  (names now available via Sdb, hash join open), Island (dialogue strings now
  available via Sdb; Story_*/ranks/towers still no source).

"0% appended" is FALSE as an append claim. Two evening lanes verified by full
download that the live build is main @ eb352e4, 5,614,597 B, containing all five
append_bricks.py bricks plus Create-Show, Create-Arena, Shows, GodWithin Island,
and Sdb. The play lane re-verified this run: BANNON_CREATE_SHOW_2K26 10x,
BANNON_GODWITHIN_ISLAND 11x, BANNON_SDB2K26 8x in the live HTML.
Still NOT appended: Tier 0 brick (in none of the three append scripts), the four
modes bricks, BANNON_2K26_CREATION, BANNON_RING_NSIDED, BANNON_HIDDEN_ASSETS.

Caveat on the audit lane's own live check: its two downloads of BANNON_v150.html
truncated (2.38 MB / 139 KB vs expected 5.6 MB), so its marker greps were
inconclusive; the append claim rests on the evening lanes' full downloads and
the play lane's full snapshot (sha256 cb20104b…).

## 2. Per-system table (all 28)

| # | System | Audit score | Play verdict | Files in hand | What is missing / blocker |
|---|---|---|---|---|---|
| 1 | Create-A-Show (9 sections) | 1 | PLAY | Brick live (10 hits); editor mirrors all 9 sections; .showprofile Bannon-defined 19 fields; test_show_logic.cjs 48 checks; React ShowCreator.tsx 6 sections (PR #170 merged), unmerged second creator | CreateShow/ 42 files + ShowPresentation.jsfb + CreateShow screens catalogued, not extracted; no 2K .showprofile format exists; 0 of 7 weekly shows shipped |
| 2 | Universe (167 actions) | 1 | PLAY | assets/modes/wwe2k26-universe-data.json, 216,041 chars, 29 named shows; registry 16.5 KB; modes brick live | Values not wired (Tier 0 brick not appended; JSONs 404 live); Subtitle_Universe.jsfb 118 KB (bf01) missing |
| 3 | Universe Wizard | 0 | BLOCKED | None | Whole system missing; Bannon-original build on 2K26 structure, after UniverseData wired |
| 4 | WWE Draft | 0 | BLOCKED | None | No draft/trade function anywhere; missing Draft rules/timeslot, max-8 rule, draft pool. Closest available is U.sign() free-agent re-signing (proven PROVING -> BUC) — a signing, not a Draft |
| 5 | Watch Show mode | 0 | BLOCKED | None | No Watch Show code; Bannon-original pure-sim watch build |
| 6 | Promos (11 files) | 1 | SIM-ONLY | Structure wired in modes brick; 11 files inventoried | Subtitle_Promo.jsfb 329 KB missing; Self-Promo / Call-Out / Interrupt types not built |
| 7 | MyGM (30 tables) | 1 | BLOCKED | assets/modes/wwe2k26-mygm-stars.json, 479 stars + 63 phrases, live-served 200 | 30 tables listed, zero season-sim function; Dramas 358 KB + DCGs + 29 other tables missing; no Bannon GM system built |
| 8 | MyRISE (2,451 files) | 1 | SIM-ONLY | Structure wired; maps onto BANNON_CAREER + BANNON_STORY Acts | Chapter contents in unextracted .jsfb; Subtitle_Career.jsfb 19 KB missing; tickWeek is Bannon's engine, not 2K26 chapters |
| 9 | Showcase -> Story Mode | 1 | BLOCKED | Modes brick lists 89 files / 56 distinct; books in repo (see conflict note below) | No StoryMaster, StoryModeConfig, STY chapter files, objectives engine; ShowcaseMaster/Config values missing; Subtitle_Showcase.jsfb 17 KB missing; 2K22-25 Showcase files zero anywhere |
| 10 | MyFACTION (757 UI paths) | 1 | BLOCKED | Structure wired; BANNON_CARDS offline collection only | BANNON_CARDS is display-only ({news, dialogue, moment, close}); card values in unextracted MyF files; no collection/pack play |
| 11 | Tournament (16 files) | 1 | SIM-ONLY | Structure wired; 16 files + flow screens catalogued | Flow/values missing; bracket sims fully (8-man, 3 rounds, 7 matches, winner ATLAS_VANCE) but no live bracket play |
| 12 | Island / Orion (808 files) | 1 | PLAY | assets/data/godwithin/island/ 637 KB from 408 .jsfb decoded; registries 12/12; OrionRewards 861 rows; 5 reward charIds 1465-1469 named; brick live (11 hits); 30 zones, 16 quests, BFS 127/127 | Quest Story_*.jsfb (16) NO SOURCE; QuestStoryLines, Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/ModsAndStips NO SOURCE; Subtitle_Orion.jsfb not found. Zones resolve 5 exact / 25 via fallback onto LIFE's 6 places; quest objectives are Bannon stand-ins |
| 13 | Performance Center (13 drills) | 1 | PLAY | List wired (13 drills, 26 files); maps onto BANNON_WARM | Drill contents missing; the 4 Bannon training minigames that play are not the 13 2K26 drills |
| 14 | GhostWriter (22 files) | 0 | BLOCKED | Documented table structure only | All 22 files missing entirely; highest-value missing piece for God Within story work |
| 15 | Cutscene engine (12,728 files) | 1 | BLOCKED | Refs wired (Assembly 3,610 files + databases) | Assembly contents missing; no playback |
| 16 | Highlight Reel (189 files) | 1 | BLOCKED | Refs wired; 189 files catalogued | Contents missing; no replay player (results screen is a #winnerMenu shell) |
| 17 | Jukebox / music | 1 | PLAY | Engine BANNON_JUKEBOX; 19 UI paths; audio 75 entries / 35,637,111 B on web-upgrade only | MusicList.jsfb 64 KB missing — no 2K26 track list; lookup/assignment proven, no audio output verified headless |
| 18 | Championships + MITB (99 belts) | 1 | SIM-ONLY | Registry 20 KB: 99 belts, 12 logo groups; brick live | Belt names available via Sdb but hash join open; belt art/geometry 2.3 GB in bf01/02/03 not extracted; no MITB cash-in flow; belt 3D is a procedural placeholder |
| 19 | Match types (33) + rules | 1 | SIM-ONLY | assets/matchtypes/wwe2k26-match-creator-tables.json, 156 configs; registry 22 KB: 33 types, 15 win conditions, 16 rule settings; brick live | Values not wired (Tier 0 not appended); config->type mapping needs GameTypeData.jsfb (bf01, not extracted); definition hashes not FNV-1a-32 (0/36 tested); live play 1v1 only, other 32 types sim only |
| 20 | Stables / tag teams | 1 | SIM-ONLY | assets/creation/wwe2k26-tier0-teams.json, 40 teams | Values not wired; StableAnnounceStrings missing; team-name hash join open; Bannon-original formTeam/seedTeams work, 2K26 values do not |
| 21 | MyStats | 0 | BLOCKED | Catalogued only | MyStats_Database.db 139 KB missing, not extracted |
| 22 | Director (camera) | 0 | BLOCKED | Catalogued only | director2_wwe.iff 1.78 MB missing, not extracted |
| 23 | Post effects / palettes | 0 | BLOCKED | Catalogued only (8Bit, 16Bit, BadVHS, Sepia, Vignette, CrossLensFilter) | All missing (bf01) |
| 24 | Hide / culling | 0 | BLOCKED | Catalogued only | HideCtrlData 6.8 MB missing, not extracted |
| 25 | Tutorials / FTUE | 0 | BLOCKED | Catalogued only | TutorialModes.jsfb + FTUE subtitles missing |
| 26 | Community Creations (27 files) | 0 | BLOCKED | Category data catalogued (27 files) | Upload/download live-service, not replicable offline by design; offline category pull not done; Bannon offline equivalent (localStorage saves) not built |
| 27 | Online (94 files) | 0 | BLOCKED | 94 files catalogued; 9 online match-data files identified reusable | Live-service, not replicable offline by design; rule/lobby config tables not pulled |
| 28 | String DBs (12 + 6 Orion) | 2 | PLAY | assets/data/wwe2k26-sdb/: 12 .strings.json + _manifest.json, 714,104 strings total; ENG 8,548,195 B / 112,310 keys, live-served 200, sha256 matches manifest; brick live (8-9 hits) | Remaining gaps are joins in other systems, not Sdb itself: numbered move names ("Spear 16", "F-5 1") NOT in Sdb; team/belt-name hash joins open |

## 3. The 7 weekly shows — RUN SHOW + SIM SHOW (all PLAY in harness)

From the live build itself (BANNON_SHOWS): Book 5 verbatim names, full cards
(5 matches each), titles, divisions, power rankings, logo slots. validate() clean,
seed() seeds all 7 with 0 problems, .showprofile round-trips 7/7 (19 fields).

- MONDAY NIGHT NWC (Mon / NWC / NWC_2K): VIPER vs KAGE, Singles, RUN SHOW live path + SIM SHOW 5/5
- WEDNESDAY NIGHT SLAUGHTERHOUSE (Wed / STICKUP / STICKUP_2K): MORTUS vs VIPER, 5/5
- FRIDAY NIGHT JPCW (Fri / JPCW / JPCW_2K): ZEPHYR vs KAGE, 5/5
- SATURDAY NIGHT LEVEL 99 (Sat / SHINOBI / SHINOBI_2K): VIPER vs SOMBRA_NEGRA, 5/5
- SUNDAY NIGHT CORE UNLOCKED (Sun / BUC / BANNON_2K): KARMA vs QUEEN_TYNESHIA, 5/5
- MONDAY NIGHT IRON (Mon / IRONDOJO / IRONDOJO_2K): VIPER vs KAGE, 5/5
- WEDNESDAY NIGHT VOGUE (Wed / HOLLYWOOD / HOLLYWOOD_2K): ZEPHYR vs FINXSSE, 5/5

Full Universe week (7 shows + 1 PLE, THE CRASH, 3-match card incl. ladder match
for the Admin Keys): 38/38 matches resolved, advanceWeek 1 -> 2. The week itself
is SIM-ONLY — live play happens per-show via RUN SHOW, not for the week as a whole.
Two Mondays + two Wednesdays is canon (Book 5), not a mistake.

## 4. Wiring built this task (workspace, NOT merged, NOT live)

Location: bannon-show-mode-wiring/ (+ record bannon-show-mode-wiring.md).
Sources for every patched file were fetched live from muse/web-upgrade via the
GitHub connector, not reconstructed.

- Patched append scripts (patches/ apply cleanly, patch -p1 --dry-run verified):
  - append_bricks.py — marker-bug fix (exact-marker table replacing
    filename-derived markers), Tier 0 + Sdb added to BRICKS, guard aborts if a
    marker is not inside its own brick file, --check dry-run.
  - append_bricks_creation.py — SECOND bug found this lane: old marker
    "<!-- BANNON · 2K26 CREATION" is a prefix of the already-appended
    CREATION_EXT header, so the CREATION brick would be skipped forever;
    fixed with the em-dash marker.
  - append_bricks_modes.py — verified unchanged (already exact markers).
  - append_bricks_showmode.py — NEW 4th script for the new bricks; ring +
    hidden-assets conditional (skip-if-absent); ten standalone-doc drafts
    listed as never-appended (need <script> extraction first).
  - build_deploy_tree.py + bundle_apk_assets.cjs — 13 dirs added to BOTH
    lists (clips-animit, wwe2k26 glb/arena + arenas, wwe2k19 glb/arenas +
    textures, godwithin/creation/matchtypes/modes/shows, wwe2k26-sdb,
    props/2k26, wwe2k26/glb/props).
- Draft bricks: BANNON_SHOW_MODE_WIRING.html (42,566 B) — 7 Book-5 shows,
  17 brands, 29-slot 2K26 PLE calendar, 167 Universe actions, 33 match types
  + 15 win conditions + 16 rule settings + 5 env + 11 minigames, 30 MyGM
  tables, 13 PC drills, 99 belts + 12 logo groups, Island fold-in hooks,
  Bannon-original Wizard/Draft/Watch Show. Every embedded 2K26 value was
  generated from the fetched registries, not hand-copied. Refuse contract:
  team/belt names, config->match-type mapping, MyRISE chapters, Showcase
  subject (owner decision), Island quest stories, Jukebox list, GhostWriter —
  all return status 'MISSING', never invented. loadTier0() count-validates
  the five Tier 0 JSONs and refuses on any 404 or mismatch.
  Plus BANNON_HIDDEN_ASSETS.html as an append fragment.
- Tests, all green in sandbox: test_show_mode_wiring.cjs 119/119;
  test_append_simulation.py 15/15 (proves both bugs: original script
  double-appends 5 bricks; original creation script skips forever).

Exact blocker for running it: no local Bannon checkout in this sandbox
(gh not logged in, private repo not clonable). The GitHub connector reads but
cannot run/push/deploy. A VM/git-authed lane must execute RUN_SHEET.md
(checkout web-upgrade -> CHECKPOINT -> branch -> apply patches -> --check ->
run 4 scripts in order -> grep verify -> harness gates -> PR vs web-upgrade ->
main sync -> redeploy -> fresh phone_play census). The sheet includes the exact
expected --check output and stop conditions.

Open TBDs (flagged, not blocking the append PR):
- RING_NSIDED marker TBD — brick only on PR #391's branch (0 hits in repo;
  branch read failed with a GitHub 500). 7 ring GLBs still need the VM push
  before #391 merges.
- Hidden-assets glbDir conflict: registry says assets/props/2k26, brick says
  assets/reference/wwe2k26/glb/props — both dirs listed until reconciled.
- test_show_logic.cjs (48), test_brick_logic.cjs, Island BFS 127/127,
  phone_play not run here — need the real checkout + hosted build.

## 5. Play proof built this task (harness, NOT phone proof)

Location: bannon-show-mode-play/ (harness.cjs, extract_bricks.cjs, bricks/ 23
live bricks extracted verbatim, BANNON_v150.live.html 5,614,597 B snapshot
sha256 cb20104b…, results.json, live_build_census.json, harness_run4.log)
+ record bannon-show-mode-play.md.
Method: downloaded the live build (host drops connections — needed 6 resumable
attempts), extracted 23 script bricks verbatim, loaded them in a Node vm sandbox
with DOM/THREE/Audio stubs, executed each system. 85 checks, 9.4 s, exit 0.

Refuse behaviour verified: SHOWS.validate()/seed() refuse bad shows with named
problems; applyToMatch unknown type -> null, known type flags
rulesPending2k26 = 'Per-type rule values pending MatchCreatorTables.jsfb
extraction'; simMatch unknown fighter -> null; BANNON_2K26_TIER0 undefined in
live build so nothing invents its values. One flagged non-refuse:
CS.simShow falls back to rank-weighted pickByRank for non-Universe fighters
(never needed in this run).

## 6. Stale claims corrected (do not re-use)

- Tier 0 "DO FIRST on the VM" and Sdb "0 decoded — encrypted" are both stale.
  Tier 0 decoded 2026-11-20, Sdb decoded 2026-11-21 (PR #227). Do not re-run
  those decodes; only Tier 0 wiring remains. The stale document is
  docs/HANDOFF_2K26_100_PERCENT.md (PR #376, merged into web-upgrade, NOT on
  main), which contains 0 mentions of docs/2K26-PULL-TIERS.md,
  docs/2K26-SDB-DECODED.md, or "714,104". CHECKPOINT.md on web-upgrade repeats
  the stale "Batch A1 — Tier 0 decodes" next step. Fix the handoff + CHECKPOINT.
- "0% merged" is stale: 7+ show/mode PRs merged 2026-11-21, plus A2
  (#352/#356/#369, merged 2026-11-22 19:51-19:59 UTC) and #358/#371/#372/
  #374/#375/#376/#385. Web-upgrade is ~20 merges ahead of main.
- "UniverseData / MatchCreatorTables / TeamsTable / stars MISSING" is stale
  as "missing". All decoded and in the repo. Correct to "decoded, in repo, not wired".
- "Showcase: 89 files in hand" is overstated: path registry only, no .jsfb
  binary parsed; Features/Showcase/ does not exist in the repo.
- "TXT books not found" is false per the audit lane: 18 OTTR .txt files in
  the repo root on main, 136 matches verified by grep — see conflict note §7.
- "Weekly show names for the 10 brands without one — owner decision" is
  superseded per owner direction recorded 2026-11-22: weekly show names and
  the 6 canon companies are in the books — search the book/TXT files, do not
  ask the owner.
- "GM Construct -> PROVING / JCW Lunacy -> NETFED / Nuketown -> SANDLOT"
  owner notes conflict in the records (one note says drop them as meaningless,
  another says gap item 5 APPROVED free-only). Do not treat either as settled
  without owner reconciliation.
- Cage matches do NOT belong to a brand's arena (owner): any brand can have
  them, at any arena, at random or during PPVs. Exceptions: UFC-type show
  always in the octagon; a Pride-style one that fights like Pride.
- Six-sided: only LUCHA is owner-confirmed. Hex scale is x1.0 true scale,
  shrink gameplay rect to hex bbox (5.486 x 4.752 m), do NOT inflate to 31.5 ft.
  BANNON + SHINOBI six-sided and OCTAGON eight-sided remain proposals.

## 7. CONFLICT flagged, not resolved: Story Mode match count

- Audit lane (bannon-show-mode-audit-28.md §3 #9, citing bannon-missing-txt-showcase.md):
  18 .txt files, 36,653 lines, 136 verified matches (Bk1 14, Bk2 15, Bk3 31,
  Bk4 34, Bk5 21, Bk6 21, Bk7 0 matches / 1 boss encounter).
- Play lane (bannon-show-mode-play.md): "the brief's '136 matches in books'
  appears in no record — grep across the story-mode records finds no '136'.
  The documented floor is 27 named entries / >=34 playable matches, true
  total unknown until the TXT grep."
- These two cannot both be right as stated. The TXT grep file
  (bannon-missing-txt-showcase.md) is the primary source to re-check: re-grep
  the 18 .txt files in ~/workspace/bannon-ottr-txt/ and count matches
  directly before quoting 136 or 34 again. Story Mode stays score 1 / BLOCKED
  either way — no StoryMaster, chapter files, or objectives engine exists.

## 8. Critical path to move scores (in order)

1. Fix the append marker bug (exact space-separated headers) — otherwise the
   next append double-appends five live bricks. Also fix the Creation
   prefix-marker bug (would skip forever).
2. Add BANNON_2K26_TIER0.html to the append list — in none of the three
   scripts today; running Batch A3 as written would still not append it.
3. Run the append (modes + creation + Tier 0 + new show/mode bricks) on a
   muse/web-upgrade checkout, grep-verify (Tier 0 present, no duplicates),
   deploy-tree check in BOTH lists for every JSON loaded by name.
4. Sync web-upgrade -> main, redeploy the hosted build, fresh phone_play
   census (node tools/harness/phone_play.cjs, save report.json). This is the
   batch that moves live % for Tier 0 values for the first time.
5. Wire Tier 0 values into their systems (Universe, match types, stables,
   MyGM) and prove each with a live match/week — that moves systems 2, 7,
   19, 20 from 1 to 2.
6. Build the Bannon-original missing systems on the 2K26 structure: Wizard,
   Draft, Watch Show, MyGM season engine, Story Mode chapters, MyFACTION
   offline play, Tournament live play — each with its own play proof.
7. Extract the genuinely missing files (VM, disk-gated): GhostWriter 22 files,
   Subtitle_Universe (118 KB), Subtitle_Promo (329 KB), Subtitle_Career
   (19 KB), Subtitle_Showcase (17 KB), GameTypeData.jsfb (bf01),
   MusicList.jsfb (64 KB), MyStats_Database.db (139 KB),
   director2_wwe.iff (1.78 MB), HideCtrlData (6.8 MB), TutorialModes.jsfb,
   Story_*.jsfb (16), Ranks/Prestige/XP, TowerMode, Events, Badges/Boosts/
   ModsAndStips, Subtitle_Orion.jsfb, belt art/geometry 2.3 GB, CutsceneAssembly
   contents, Highlight Reel contents, MyRISE chapter contents, Performance
   Center drill contents, MyF card values, Tournament flow values.
8. Re-score with this same method after each phase. 100% is reached when every
   one of the 28 systems scores 2 (values decoded + wired + playable in the
   hosted build) for systems replicable offline; live-service-only systems
   score as "Bannon offline equivalent shipped"; and every promotion has a
   show (.showprofile + arena + reskin plan) that RUNs and SIMs on the hosted
   build.

## 9. What is still NOT done (plain summary)

- Nothing from this task is merged or live. All wiring is workspace-prepared;
  the single blocker for running it is no local Bannon checkout / no gh auth
  in this sandbox — a VM/git-authed lane must execute RUN_SHEET.md.
- No fresh phone_play census exists, so rendered live play on a phone is
  unproven for every system, including the 6 that PLAY in the headless harness.
- 16 of 28 systems are BLOCKED in the play harness, 6 more are SIM-ONLY.
  Only String DBs scores 2.
- Owner decisions still open (do not guess): weekly show names for the 10
  brands without one (books are the source to search first); BANNON +
  SHINOBI six-sided; Face Club -> SHINOBI or keep; WM split AWE vs
  HOLLYWOOD; Chamber -> OCTAGON or BUC; JCW/GM/Nuketown mappings (conflicting
  notes, see §6); 6 canon companies' names/palettes; Showcase/Story Mode
  canon subject; MyTAG/Ranked/Ringside Pass online-vs-local; repo public vs
  self-hosted runner (CI down, Pages frozen at run #213, 2026-10-14).

## Sources

- bannon-show-mode-audit-28.md (this task, audit lane)
- bannon-show-mode-wiring.md + bannon-show-mode-wiring/ (this task, wiring lane)
- bannon-show-mode-play.md + bannon-show-mode-play/ (this task, play lane)
- bannon-2k26-show-universe-island.md (§1.2 28-system table — baseline)
- bannon-2k26-to-100-percent.md (re-baseline 2026-11-22)
- bannon-wired-append-a1.md (append + A1/A2 lane record)
- bannon-missing-tier0-sdb.md (Tier 0 + Sdb verification, live host)
- bannon-missing-append-merge.md / bannon-missing-list-done.md (live-file append verification)
- bannon-story-mode.md (Story Mode plan; 136-match basis per audit lane — see §7 conflict)
