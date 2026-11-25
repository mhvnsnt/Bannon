# Bannon — Removed match types + modes lane report

- Date: 2026-11-22
- Repo: mhvnsnt/Bannon. Owner: Marquis Whitacre.
- Scope: the 19 items in the task — 5 removed match types, 14 removed modes/presentation systems.
- Inputs read first: `~/workspace/bannon-removed-features.md`,
  `~/workspace/bannon-removed-features-modes.md`,
  `~/workspace/bannon-wiring-weapons-cages-mitb/BANNON_MATCH_ENGINES.html`,
  `~/workspace/bannon-wiring-weapons-cages-mitb/BANNON_2K26_MATCHTYPES_WIRING.json`.
- Outputs (this folder, `~/workspace/bannon-comebacks-multiman/`):
  - `BANNON_MATCHTYPES_MODES.html` — working draft brick (pure logic, no DOM/THREE/Rapier).
  - `BANNON_REMOVED_MATCHTYPES.json` — per-item rules + win-checks + engine hooks.
  - `matchtypes-modes-lane.md` — this report.
- **Status: DRAFT. Not merged, not live, not appended to any playable engine.
  SIM logic only.** Live play in Bannon is 1v1 only until the live multi-man
  tick hook lands; every multi-man item here is therefore `play: simulated`.

## 0. Verification

- `node --check` on the brick's extracted script: **OK**.
- Headless harness (vm, window stub): **all checks passed** — Scramble
  (last-fall-wins, not most-falls), Buried Alive (minigame path + finisher
  bypass + defender timing block), Lumberjack (opposite-side attack,
  ring-entry DQ), Slobber Knocker (health persists across bouts, Gauntlet
  tower resets on loss), First Blood (threshold refuse + scrape rejection),
  Story Designer (scene-kind validation, winner branch, share validation),
  RTWM (3-act advance), Create-A-Finisher (pose-chain, final-clip damage),
  GM (contract-ladder refuse, champion +5, ratings), MyCareer (path perks,
  morality, respect → custom title), Towers, Universe draft/interference/
  momentum, Titantron, music import, commentary booth (refuses without a
  line bank), Match Creator (cage-only scoping refuse, save to
  registry-compatible type), Highlight Reel, offline library (hash verify).
- One self-correction during the lane: the first draft labelled three
  required parameters (burial throw-in window, First Blood severity
  threshold, commentary line bank, Universe picks-per-show) as "pending
  MatchCreatorTables decode". That was wrong provenance — those are
  owner-set / to-be-written values, not 2K26 decode values. Fixed to plain
  `refuse()` with accurate reasons; re-checked.

## 1. What this lane extends, not duplicates

`BANNON_MATCH_ENGINES.html` already owns: MultiMan, EntryQueue (Rumble /
Chamber / WarGames / Gauntlet skins), ObjectWin (grab/trap/break),
WinChecks (LMS 10-count, Iron Man scoring, First Blood check, finisher
gate, over-the-top, 3 Stages playlist), NoRing pin zones. This brick reuses:

| Reused hook | Used by |
|---|---|
| `trapAttempt(..., 'casket')` — TrapInObject skeleton | Buried Alive (gravesite variant) |
| `firstBloodCheck(bloodEvent)` — attributed bleed | First Blood wrapper (adds DQ-off + severity threshold) |
| `ironManScore()` / `ironManWinner()` — falls scoring | Championship Scramble (winner rule DIFFERS: last fall, not most falls — implemented here, not copied) |
| `createEntryQueue(roster, 'gauntlet', ...)` concept | Slobber Knocker (persistent-health layer on top) |
| `threeStagesPlaylist()` | NOT re-implemented (already exists) |

New win-condition names introduced here: `BuryAlive`, `ScrambleInterim`,
`SurvivalScore`. Everything else reuses the 2K26 registry win conditions
already listed in `BANNON_2K26_MATCHTYPES_WIRING.json`.

Rules of the brick (same as the engines brick): no 2K26 rule value is
invented; anything living in undecoded `MatchCreatorTables.jsfb` (73,280 B,
bf02, Tier 0, Batch A1) is a REQUIRED parameter and the function refuses
when it is null. Old-game values are labelled with their game and are
Bannon defaults with provenance, not 2K26 values. Anything labelled
"Bannon-original" is this lane's design decision, not a restoration claim.

## 2. Per-item rules, sources, gaps

### 2.1 Buried Alive — STILL REMOVED

- **Last game:** SvR 2008 (2007) full; Showcase-only in WWE 2K16 (2015).
- **Rules (SvR 2006–08, verified this lane):** 1v1, no DQ/count-out. Beat
  the opponent down, drag / Irish-whip them to the casket on a dirt mound
  at the top of the entrance ramp. Grapple at the casket starts the burial
  minigame: button-mash to fill the throw-in meter within a time window.
  Once inside, attacker closes the lid (right-stick down in SvR 2007/08);
  the defender has a timing window (press L2/R2 when the marker is in the
  blue zone) to block the close. **Finisher bypass:** stored finisher +
  full momentum — Irish-whip into the casket + finisher throws them in and
  closes the lid automatically, no minigame. A shovel sits next to the
  casket as a weapon. The 2K16 Showcase version adds the backhoe dirt-drop
  as the presentation finish.
- **Sources:** GameFAQs SvR 2008 move list/guide
  (https://gamefaqs.gamespot.com/ps2/938802-wwe-smackdown-vs-raw-2008/faqs/50829?print=1);
  Neoseeker SvR 2007 FAQ
  (https://faqs.neoseeker.com/Games/PS2/wwe_svr_2007_a.txt); Slam Wrestling
  THQ designer interview
  (https://slamwrestling.net/news/getting-into-the-smackdown-vs-raw-game-with-thqs-designer/);
  modes lane §A3 (prior research, same conclusions).
- **Bannon design:** `createBuriedAlive()` / `burialAttempt()` — phases
  `fight → atGravesite → throwIn → inside → closed`; win condition
  `BuryAlive`; dirt/backhoe drop is the presentation finish, not a
  separate check. Reuses the engines brick's TrapInObject skeleton.
- **Gaps:** no source pins the throw-in minigame window in seconds — the
  brick makes `throwWindowSec` a REQUIRED caller parameter and refuses
  without it. No SvR 2008 / 2K16 files in hand; the gravesite prop and
  drag-to-stage roaming (FCA zone) still need building. The 2K26 Casket
  match (in the repo registry) is the closest in-hand skeleton.

### 2.2 Championship Scramble — STILL REMOVED

- **Last game:** WWE '13 (2012); removed in 2K14.
- **Rules (verified this lane):** 5 wrestlers, **20-minute time limit**,
  2 start, a new wrestler enters **every 5 minutes** until all five are
  present. Any pinfall or submission makes the scorer the **interim
  ('temporary') champion**; interim reigns are NOT officially recorded.
  Whoever is interim champion when the 20-minute bell rings is the
  official champion. Nobody is eliminated. Unforgiven 2008 ran three
  scrambles (ECW, WWE, World Heavyweight titles).
- **Sources:** SmackDown Hotel time-limit page
  (https://www.thesmackdownhotel.com/match-types/time-limit);
  WrestlingNewsSource Unforgiven 2008 updated rules
  (https://www.wrestlingnewssource.com/news/8008/Updated-Rules-For-Championship-Scramble-Matches-At-WWE-Unforgiven/);
  TheSportster failure post-mortem
  (https://www.thesportster.com/wwe-championship-scramble-was-failure-explained/).
- **Bannon design:** `createScramble()` (exactly 5, refuses otherwise),
  `scrambleTick()` (timed entries), `scrambleFall()` (sets interim),
  `scrambleWinner()` (winner = **last** fall scorer — the deliberate
  difference from Iron Man's most-falls rule). Win condition
  `ScrambleInterim`. Needs the live multi-man engine; no new geometry.
  Title-agnostic in Bannon — any belt, or a #1-contender scramble.
- **Gaps:** none on the rules. Needs live multi-man (5 active) + a
  scramble leaderboard HUD (current interim + clock).

### 2.3 First Blood — STILL REMOVED

- **Last game:** WWE 2K14 (2013) via Match Creator (standalone vs
  craftable **not pinned** — do not claim standalone).
- **Rules (verified this lane):** no-DQ match; first wrestler to make the
  opponent bleed wins; pin/submission do NOT win. Real-life standard: a
  scrape does not count — "it had to be a good laceration" (TheSportster).
  Real-life first: Kane def. Steve Austin, King of the Ring 1998; last:
  Cena def. JBL, One Night Stand 2008. PG era ended the real-life match.
- **Sources:** Bleacher Report comeback list
  (https://bleacherreport.com/articles/1260915-wwe-10-match-types-that-need-to-make-a-comeback);
  TheSportster goofy-stipulations piece
  (https://www.thesportster.com/wrestling/goofy-gimmick-matches-good-wwe-aew/);
  SmackDown Hotel 2K14 match types (Match Creator craftable note)
  (https://www.thesmackdownhotel.com/wwe2k14/match-types/).
- **Bannon design:** `firstBloodMatch()` wraps the engines brick's
  `firstBloodCheck()` (attributed bleed event) and adds DQ-off + a
  **severity threshold** (REQUIRED, owner-set — a scrape below threshold
  does not win). Win condition: existing 2K26 registry `FirstBlood`.
- **Gaps / owner decision:** blood-win is a Bannon-original-content
  decision — the owner decides whether it belongs in Bannon canon (per
  the modes lane). The severity threshold value is owner-set, not sourced.

### 2.4 Lumberjack — STILL REMOVED (exact last year UNVERIFIED — narrowed)

- **Last game:** **verified at least SmackDown vs. Raw 2011 (2010)** —
  Triple Threat Lumberjack (Cena vs MVP vs Orton, lumberjacks Cody Rhodes
  / Ted DiBiase / Vladimir Kozlov) as the WrestleMania main event of
  Cena's RTWM; also a Lumberjack Triple Threat in SvR 2010's RTWM
  (Undertaker story). Absent from 2K16, 2K23, and the 2K26 33-type list.
  **No source pins a later last game** — do not claim one. (This lane
  narrows the modes lane's "SvR era only" to "verified ≥ SvR 2011".)
- **Rules (verified this lane):** standard singles base (pinfall,
  submission, count-out, DQ). Ring surrounded by lumberjacks; a competitor
  thrown out is attacked by lumberjacks and thrown back in, **no DQ** for
  lumberjack contact. Lumberjacks are split **face / heel sides** — the
  side opposite the exiting wrestler attacks, the same-alignment side
  assists/returns them. Lumberjacks may **not** actively interfere inside
  the ring (entering the ring risks DQ). Variants: Lumberjill (women),
  Canadian Lumberjack / Fan's Revenge (TNA, straps), adaptable to
  Handicap and Triple Threat (verified).
- **Sources:** SmackDown Hotel lumberjack page
  (https://www.thesmackdownhotel.com/match-types/lumberjack-match);
  GameSpy SvR 2010 walkthrough (Lumberjack Triple Threat, RTWM)
  (http://ps3.gamespy.com/playstation-3/wwe-smackdown-vs-raw-2010/guide/page_29.html);
  Freeola SvR 2011 walkthrough
  (https://walkthrough.freeola.com/game/101136/ps3/wwe-smackdown-vs-raw-2011.html?page=2);
  Wikipedia Lumberjack match
  (https://en.wikipedia.org/wiki/Lumberjack_match).
- **Bannon design:** `createLumberjack()` / `ringsideExit()` /
  `lumberjackEnterRing()` — ringside-event hook, not a new win condition
  (win stays `PinSubmission`). Needs ringside AI + the no-DQ carve-out
  for lumberjack contact outside the ring.
- **Gaps:** exact last game still unpinned (WWE '12 / '13 exhibition
  status unknown). Lumberjack attack damage values are not sourced —
  the brick returns attacker/helper lists and lets the caller apply
  damage; no values invented.

### 2.5 Slobber Knocker — STILL REMOVED (Gauntlet is NOT the same thing)

- **Last game:** WWE 2K14 (2013) — unlocked after **21 Defend-The-Streak
  wins**; the Defend-The-Streak mode itself is the same format.
- **Rules (verified this lane):** survival, **one health bar for the whole
  run — no health reset between opponents**. Defeat an opponent by
  pin/submission, a fresh opponent enters immediately. The run ends when
  the player loses; score = opponents defeated; trophies at 10 / 30 / 50
  in Defend The Streak; max **100 opponents** (Neoseeker walkthrough).
  Defeat-The-Streak skin: any superstar vs ultra-powerful Undertaker
  (boosted durability, special counters — a pin attempt can become a
  chokeslam, lights-out teleport tricks), difficulty beyond Legend.
  Defend-The-Streak skin: play as Undertaker. Scores uploaded to an
  online leaderboard in 2K14 (Bannon uses the offline library instead).
- **Sources:** Game Informer 2K14 Streak preview
  (https://gameinformer.com/games/wwe_2k14/b/xbox360/archive/2013/10/14/the-undertaker-s-streak-is-on-the-line-in-new-wwe-2k14-mode--);
  Bleacher Report 2K14 review
  (https://bleacherreport.com/articles/1826250-wwe-2k14-review-impressions-roster-gameplay-videos-creation-suite-and-more);
  CheatCC unlock guide
  (https://www.cheatcc.com/articles/wwe-2k14-cheats-cheat-codes/);
  Neoseeker 2K14 walkthrough
  (https://www.neoseeker.com/wwe-14/faqs/823985-wwe-2k14-a.html);
  2K14 manual via archive.org
  (https://archive.org/stream/manualzilla-id-5653871/5653871_djvu.txt).
- **Bannon design:** `createSlobberKnocker()` / `slobberKnockerFall()` /
  `slobberKnockerDamage()` — persistent health (never reset), score =
  defeated count, win condition `SurvivalScore` (there is no win — the
  run ends on loss). **Bannon does NOT gate it behind the 21-win unlock**
  (Bannon-original decision; the owner can re-gate). Built on the engines
  brick's EntryQueue 'gauntlet' skin concept.
- **Gaps:** none on the rules. Do NOT conflate with Gauntlet (restored
  2K24, in 2K26): Gauntlet resets health per match and has a fixed roster
  (up to 30); Slobber Knocker is one bar + endless queue.

### 2.6 Road To WrestleMania — STILL REMOVED, folded into Story Mode

- **Last game:** WWE '12 (2011). Replaced by Attitude Era in WWE '13.
- **Structure (verified this lane):** two forms. **SvR 2009–11 (classic):**
  pick a superstar, play their pre-scripted branching storyline, Royal
  Rumble (January) → WrestleMania (March), ~3 months in-game, backstage
  roaming, mini-quests, real wrestler voices. **WWE '12:** one **18-month**
  story in **three acts** across two WrestleManias — Act 1 villainous
  Sheamus (UK stable: Drew McIntyre, Wade Barrett, William Regal), Act 2
  heroic Triple H (recapture the WWE title; ambushes Sheamus mid-run),
  Act 3 created superstar **Jacob Cass** (voiced by Austin Aries) as the
  outsider vs former WCW stars. 10–12 hour experience (IGN preview).
- **Sources:** Simple Wikipedia WWE '12
  (https://simple.wikipedia.org/wiki/WWE_%2712); Game Informer WWE '12
  review (https://gameinformer.com/games/wwe_12/b/ps3/archive/2011/11/21/review?amp=);
  IGN preview via SmackDown Hotel
  (https://www.thesmackdownhotel.com/news/wwe12/new-wwe-12-ign-com-preview-a-new-road-to-wrestlemania-trailer-inside).
- **Bannon design:** **not a separate mode** (owner direction). A RTWM
  arc is a Story Designer story (`createRTWMArc()` / `rtwmAdvance()`)
  with 3 acts and a handover between acts (ambush, WWE '12 style), inside
  Bannon Story Mode (book-driven, OTTR books). The WWE '12 cast is NOT
  reused — Bannon people/movies only. Structure stolen: 3-act arc per
  superstar, role per act (villain / hero / outsider), backstage roaming
  + mini-quests between matches.
- **Gaps:** no WWE '12 files in hand; the Story Mode plan
  (`~/workspace/bannon-story-mode.md`) is the host document.

### 2.7 Showcase older formats — formats STILL REMOVED

- **Last games:** Attitude Era — WWE '13 (2012) only. 30 Years of
  WrestleMania + Defeat/Defend The Streak — WWE 2K14 (2013). Showcase
  itself was absent 2K17–18, returned 2K19; present in 2K26 ('Punked',
  21 matches).
- **Formats (verified this lane):**
  - **Attitude Era (WWE '13):** abridged Monday Night Wars saga, **8
    superstars** (incl. Austin, Rock), chapter-based, WWE-edited video
    packages + in-game cutscenes.
  - **30 Years of WrestleMania (2K14):** **46 matches**, at least one
    from each WrestleMania 1–29, **5 eras** (Hulkamania Runs Wild / New
    Generation / Attitude Era / Ruthless Aggression / WWE Universe Era).
    Play as the historical victor; **primary objective = win** (required
    to advance); **bonus historical objectives** recreate real moments
    (e.g. HBK moonsault into the announce table vs Flair, WM XXIV) and
    unlock attires / arenas / superstars.
  - **Defeat The Streak (2K14):** any superstar vs ultra-powerful
    Undertaker (see §2.5).
  - **Defend The Streak (2K14):** Slobber Knocker as Undertaker (see §2.5).
- **Sources:** GameGrin 2K14 preview
  (https://www.gamegrin.com/previews/wwe-2k14-preview/?os=20); Gamicus
  WWE 2K series page (https://gamicus.fandom.com/wiki/WWE_2K_(series));
  WeGotThisCovered 2K14 review
  (https://wegotthiscovered.com/gaming/wwe-2k14-review/).
- **Bannon design:** `createShowcase()` / `showcaseObjective()` —
  chapter list + primary/bonus objectives + unlocks. Reuses the 2K26
  Showcase shell in the repo (ShowcaseMaster + ShowcaseModeConfig +
  PNK###, 89 files; values/subtitles missing). **Old-format match lists
  are NOT in hand** — the caller supplies them; Bannon lists come from
  the OTTR books, not from 2K13/2K14 files. The Story Mode plan already
  directs: pull ALL Showcase modes exactly, reskin with Bannon
  people/movies.
- **Gaps:** 2K13/2K14 Showcase files not in hand (`wwe2k14-recomp` is
  the closest local lead). The 2K26 Showcase values/subtitles are
  missing (`Subtitle_Showcase.jsfb` 17 KB, bf01).

### 2.8 Create-A-Story / Story Designer — STILL REMOVED

- **Last game:** WWE 2K14 (2013); introduced SvR 2010; removed 2K15.
- **What (verified this lane):** build storylines scene-by-scene on a
  show calendar (cutscenes, dialogue, match stipulations, branching),
  play them in Universe, share via Community Creations. Scene kinds
  (2K14 GameFAQs walkthrough §5): Animation, Attack, Branching,
  Commentary, Diva moments, Encounter, Entrance, GM scenes, Interview,
  Mid-match, Post-match, Pre-match, Promo, Prop scenes, Show intro,
  Union formation. Matches placed on shows with stipulations + win
  conditions; branches key on the winner (e.g. heel wins → ally calls
  out the face for a 2v1). **Share cap: 15 CAWs** (same CAW reused across
  weeks counts once; a second attire counts as a second slot — GameFAQs
  forum, edge unverified, flagged).
- **Sources:** GameFAQs 2K14 walkthrough
  (https://gamefaqs.gamespot.com/ps3/704519-wwe-2k14/faqs/68498?page=3);
  KB Technologies 2K14 review
  (https://kb-technologies.blogspot.com/2013/10/wwe-2k14-review.html);
  GameFAQs forum thread on Story Designer vs Universe
  (https://gamefaqs.gamespot.com/boards/704518-wwe-2k14/68893805);
  modes lane §B6.
- **Bannon design:** `createStory()` / `addScene()` / `addMatch()` /
  `storyBranch()` / `validateStory()` — scene graph with branching nodes;
  `validateStory()` enforces the 15-CAW share cap and that every branch
  has a next node (no dead-ends except the finale). Built on the **2K26
  Universe 167 `UNI_Action` story actions** in the repo — the
  action/cutscene vocabulary. Also powers Bannon Story Mode tooling.
- **Gaps:** `UniverseData.jsfb` (238 KB) is MISSING from the repo — the
  167 actions are registry-level only until decoded. Calendar UI and the
  offline sharing path (see §2.19) still need building. No 2K14 Story
  Designer files in hand.

### 2.9 Create-A-Finisher — STILL REMOVED

- **Last game:** WWE 2K14 (2013); introduced SvR 2009. **Conflict note:**
  TheGamer says removed in 2K20 — best-supported reading is 2K15 removal
  / last in 2K14 (Wikipedia, SmackDown Hotel, HopZone). **Do NOT cite 2K20.**
- **What (verified this lane):** choose **up to 10 animations out of
  ~500** and chain them into one finisher. Preview on the green/red dummy
  wrestlers in an empty ring (the dummies became unlockable characters in
  SvR 2010). Community memory: chains were often absurd (endless groin
  kicks, 10 transitions mid-air) and underpowered in matches.
- **Sources:** Annals of America 2K14 Q&A (10 of 500 animations)
  (https://annalsofamerica.com/who-has-the-highest-overall-in-wwe-2k14/);
  Instagram 2K14 footage showing the "10th Move" UI label; modes lane §B7.
- **Bannon design:** `createFinisher()` / `addFinisherMove()` /
  `validateFinisher()` / `finisherDamage()` — max 10 moves, chain
  validation by **pose tags** (a clip's start pose must match the previous
  clip's end pose; the brick refuses a mismatch or an unknown clip).
  **Bannon-original rule:** only the FINAL impact clip deals finisher
  damage; earlier clips are setup/transition (no damage). This answers
  the 2K14 complaint that custom finishers were underpowered/absurd —
  the chain is spectacle, the payoff is the last move. The owner can
  change this.
- **Gaps:** the clip library (decoded 2K26 clips with pose tags) does not
  exist yet — clip-name search in the 2K26 banks (4,829 clips) is the
  cheapest route (per the master removed-features plan). The brick refuses
  without a clip library.

### 2.10 Original GM Mode depth — PARTIAL (MyGM present, remainder unverified)

- **Last game (original):** SvR 2008 (2007). MyGM returned 2K22,
  expanded through 2K26.
- **SvR 2008 values (verified this lane, GameFAQs walkthrough):**
  start **$10,000,000 cash**; contracts **5 weeks / 3 months / 6 months /
  9 months / 1 year**; champion popularity **+5 major title** (ECW /
  World Heavyweight / WWE), **+3 all other titles**; **alternating draft**
  (first pick random; cruiserweights/divas flagged); set each superstar
  **clean/dirty** (face/heel) — rivalries are built on clean-vs-dirty
  pairings; brands Raw (Coachman) / SmackDown (Teddy Long) / ECW (Tommy
  Dreamer); **52-week seasons**, unlimited years; goal = **GM of the
  Year** award; morale / injuries / rivalry-length toggles.
- **MyGM 2K26 (verified this lane, SmackDown Hotel):** 7 brands (Raw / SD /
  NXT / NXT 2.0 / WCW / ECW / NXT Mutiny); 4 players max; **50-week
  default season**, unlimited years; starting budgets **$3M–$7M**
  (default $5M); **10 new match rules, 8 new match types** (names in
  undecoded GMMode/ tables — do NOT guess), 11 new PLEs, double booking,
  cancelled promos, mid-season push (boost stamina+morale of up to 6
  after week 25), 20 challenges/season, Hall of Fame trophies; draft,
  budget, contracts, morale, injuries, trades, power cards, shake-ups,
  Slammies, commissioner goals, emails, tweets, talent scouts, show
  logistics all present.
- **Sources:** GameFAQs SvR 2008 walkthrough
  (https://gamefaqs.gamespot.com/xbox360/938801-wwe-smackdown-vs-raw-2008/faqs/56007);
  SmackDown Hotel MyGM vs SvR GM comparison
  (https://www.thesmackdownhotel.com/news/wwe2k22/wwe-2k22-mygm-compared-to-gm-mode-in-svr-2006-2007-2008);
  SmackDown Hotel 2K26 MyGM guide
  (https://www.thesmackdownhotel.com/news/wwe2k26/wwe-2k26-mygm-mode-full-guide-all-features-tips-tricks);
  Windows Central 2K26 ringside report
  (https://www.windowscentral.com/gaming/wwe-2k26-has-unleashed-a-mountain-of-new-gameplay-information-and-its-packed-with-changes-and-additions-for-mygm-universe-and-the-creations-suite).
- **Bannon design:** `createGMSeason()` / `gmDraft()` / `gmSetChampion()`
  / `gmBookRivalry()` / `gmWeeklyRatings()` — SvR 2008 values with
  provenance (contract ladder enforced, champion +5/+3, clean-vs-dirty
  rivalry basis). The ratings **formula is Bannon-original and labelled
  as such** (popularity + rivalry length + match quality) — no SvR
  formula is in hand.
- **Gaps / do-not-claim:** the SmackDown Hotel side-by-side table was
  NOT read line-by-line in this lane or the modes lane. Do NOT claim a
  specific remaining SvR-vs-MyGM gap beyond (a) SvR's named-GM identity
  per brand vs MyGM's custom-GM selection, (b) the contract ladder +
  champion-popularity bonus as explicit values, (c) the clean/dirty
  rivalry basis. The comparison table must be read before claiming more.
  The 8 unnamed 2K26 MyGM match types need the GMMode/ decode
  (BookingAssetData.jsfb / Params.jsfb / MatchVisualization.jsfb).

### 2.11 MyCareer depth — STILL REMOVED (MyRise is thinner, fixed-story)

- **Last game with full depth:** WWE 2K18 (2017).
- **What was lost (verified this lane):**
  - **Free-roam backstage hub (2K18):** locker room, GM office,
    interview area, gym — walk up to superstars / GMs / legends instead
    of menus; ambush rivals backstage; side quests found by talking to
    people.
  - **Two paths (2K18):** **Company Man** (help the GM — conspire
    backstage, ambush rivals during interviews; rewards: orchestrate a
    run-in to win a match, access Vince McMahon's office to lobby for
    card changes / title rematches) vs **Fan Favorite** (best matches +
    promos, earn locker-room respect, legends give in-ring bonuses,
    complete package earns your own customised WWE/Universal
    Championship).
  - **Morality (2K15):** face/heel meter — choices move the meter and
    change outcomes.
  - **Own name / own story:** 2K19 forced fixed name "Buzz"; 2K20
    forced fixed duo "Red and Tre" (~20 hours, 2,700+ lines of dialogue).
  - **15-year sim (2K15):** career simulated 15 years into the future
    to a final match.
  - **Promos (2K18):** 200 new animations, promo cohesion scoring;
    **MyCareer Invasion:** friends' MyPLAYERs can invade your career as
    partner / rival / quest-giver.
- **Sources:** GameSpot 2K18 MyCareer
  (https://www.gamespot.com/articles/wwe-2k18s-expanded-mycareer-mode-detailed/1100-6453348/);
  PlayStation Lifestyle 2K18 career
  (https://www.playstationlifestyle.net/2017/09/13/wwe-2k18-career-mode-fully-revamped-features-a-story);
  ComicBook 2K18 career
  (https://comicbook.com/gaming/news/wwe-2k18-career-mode-wrestlemania/);
  WWE.com 2K18 MyCareer details
  (https://www.wwe.com/section/wwe-2k18/article/wwe-2k18-mycareer-mode-details-revealed);
  modes lane §B4 (2K15/2K19/2K20 details).
- **Bannon design:** `createCareer()` / `careerChoosePath()` /
  `careerMorality()` / `careerRespect()` / `careerHubAction()` — own
  name, both paths with their verified perks, morality meter −100..+100,
  respect ledger → custom title at 100 total, hub nodes. **Flagged:**
  Bannon restores BOTH the meter AND the paths — 2K never had both at
  once. The 15-year sim is an optional horizon (Bannon-original port of
  the 2K15 idea).
- **Gaps:** Bannon Story Mode is book-driven, not a MyCareer clone — the
  pull here is the *systems* (hub, morality, branching choices with
  outcomes, 15-year sim), not 2K's fixed stories. 2K26 MyRise file
  inventory NOT verified — check the repo before citing it.

### 2.12 2K Towers — STILL REMOVED (format survives in MyFaction)

- **Last game:** WWE 2K20 (2019); removed 2K22, replaced by MyFaction
  (format survives as MyFaction Towers: World Tour / Weekly Towers, in 2K26).
- **What (verified this lane, 2K20 manual + guides):** endurance tower
  challenges — pick a WWE superstar or your MyPLAYER, climb a gauntlet
  of matches with different challenges, stipulations and player
  modifications; each tower has a unique theme. Types:
  - **Gauntlet Tower:** complete the whole tower in **one session**;
    quitting early or losing **resets progress to zero**.
  - **Steps Tower:** climb one match at a time at your own pace;
    progress saved per floor.
  - **2K Central Towers:** themed towers showcasing the roster or paying
    homage to a match type.
  - **MyPLAYER Towers:** permanent towers + **Daily** (new every day) +
    **Weekly** (longer, new every week) + **PPV-based** (active alongside
    the PPV schedule, star requirement to qualify, exclusive Superstar
    Parts as rewards). Stars count toward PPV / Road to Glory
    qualification.
  - Example: **Roman's Reign** — 16 matches through Reigns' career
    (Shield → Lesnar / Cena / Undertaker), live-action intro from Reigns
    per match.
- **Sources:** 2K20 online manual (PDF)
  (https://cdn.2kgames.com/manuals/wwe2k20/xb1/2KSWIN_WWE2K20_XB1_Online_Manual_5361200_ENG.pdf);
  Magic Game World towers guide
  (https://www.magicgameworld.com/wwe-2k20-wwe-towers-guide/);
  Take-Two 2K20 announcement
  (https://ir.take2games.com/node/26421/pdf).
- **Bannon design:** `createTower()` / `towerAdvance()` — all four types,
  Gauntlet reset-on-loss, Steps persistence, Daily/Weekly/PPV cadence
  fields. Rewards are Bannon progression (unlocks, parts), **NOT**
  VC/loot packs. Daily/Weekly cadence is a scheduled job, not a server.
- **Gaps:** none on the format — the 2K20 manual documents it fully, so
  no 2K19/2K20 files are needed. Tower floor lists are Bannon-original
  (or from the 2K26 MyFaction tower lists, SmackDown Hotel, current to v1.20).

### 2.13 Universe depth — PARTIAL (promos back 2K25; rest STILL REMOVED)

- **Pieces and status:**
  - **Show intros — STILL REMOVED.** Pre-show pyro + music intro at the
    start of every Universe card. Absent 2K24; confirmed NOT returning in
    2K25 by Visual Concepts' Bryan Williams (left the door open "further
    down the line"). Fans: intros "added authenticity and helped the mode
    feel like more than a glorified exhibition mode".
  - **Draft — STILL REMOVED (see unverified claim below).** The draft
    event was removed in the 2K18 Universe remake. 2K12 had a two-week
    draft event. 2K18: "will not feature a Draft System but, as always,
    you can manually reshuffle the rosters at anytime".
  - **Match interference to start rivalries — STILL REMOVED.** Removed
    2K15. 2K23 replaced it with pre-assigned pre/post-match cutscene
    actions (choose handshake → punch, etc.).
  - **Match momentum choice — STILL REMOVED (in 2K22).** No source
    confirms a return in 2K23–26.
  - **Promos — RESTORED 2K25** (multiple types/outcomes/branching
    cutscenes). Wire the 2K26 form; do NOT rebuild.
  - **Story selector — present in 2K26 lineage** (returned 2K23).
- **Sources:** GameRant 2K25 no-show-intros
  (https://gamerant.com/wwe-2k25-no-show-intro-cutscenes-myuniverse-mode/);
  SmackDown Hotel 2K18 page (draft + interference scenarios)
  (https://www.thesmackdownhotel.com/games/wwe-2k18); modes lane §B3.
- **Bannon design:** `showIntro()` (pyro + music, **skippable by
  default** — the fans' own fix for Williams' "tedious" objection) /
  `universeDraft()` (snake draft, faction picks allowed, customisable
  pick allocations per show) / `universeInterfere()` (live run-in /
  attack / distraction during a match → creates/levels a rivalry in
  `BANNON_UNIVERSE.rivalry`, using the 167 UNI_Action registry — NOT a
  pre-assigned cutscene) / `universeMomentum()` (hot / cold / normal
  pre-match pick; values Bannon-original). All four are Bannon-original
  rebuilds — **no 2K26 file exists for any of them**.
- **⚠️ UNVERIFIED 2K26 claim (new this lane, do NOT present as fact):**
  a Feb 2026 Instagram video claims 2K26 Universe restored the draft
  (with cutscenes + faction picks + customisable pick allocations) and
  show intros in **spectator mode only**, with a hint future patches may
  broaden access. Single social source, not verified against the repo.
  The repo must be checked (Universe files / Ringside Report) before
  this lane's "draft STILL REMOVED" line is changed. If true, the Bannon
  draft/intro work becomes a wire-the-2K26-form job, not a rebuild.

### 2.14 Create-A-Titantron — STILL REMOVED as a creator

- **Last game:** WWE '13 (2012); removed in 2K14. (SvR 2010–WWE '13 had it.)
- **What (verified this lane):** build your own entrance video for the big
  screen (Titantron / mini-tron / header / billboard) from clips + effects
  + logos, separate from choosing a preset movie. Historical community
  model: video converted to **AVI 320x320, saved as `.enc`** — the
  Titantron-maker save format; hacked trons used the same `.enc` slot
  (SmackTalks). 2K14 kept only ~6 generic Titantrons and a basic Replay
  (save clips + screenshots).
- **What survives:** 2K24+ lets you *choose* Titantron / banner / stage /
  apron / barricade movies per entrance and toggle movie display; 2K26
  update 1.021 (18 Nov 2026) fixed custom Titantron movies not playing in
  Universe. **Choosing ≠ creating.**
- **Sources:** SmackDown Hotel 2K14 creation suite
  (https://www.thesmackdownhotel.com/wwe2k14/info/more-customization-than-ever);
  SmackTalks Titantrons thread
  (https://smacktalks.org/forums/topic/51100-titantrons/); Fing Monkey
  2K14 review (http://www.fingmonkey.com/2013/11/wwe-2k14.html); modes
  lane §C1.
- **Bannon design:** `createTitantron()` / `titantronAddClip()` /
  `titantronAssign()` — timeline builder: clips (Bannon renders /
  highlight-reel exports / user video) + effects + logos/text + audio
  track, assigned per superstar / per screen (titantron, mini-tron,
  header, billboard, stage). Built on Bannon's branding-image pipeline
  (97/340 branded-ring images done). **Bannon does NOT use `.enc`** —
  that format is documented only as the historical model; Bannon uses its
  own video pipeline.
- **Gaps:** WWE '13 files NOT in hand — the creator UI is Bannon-original.
  Needs the Bannon video/render pipeline (Cape Jones / branding images)
  and the 2K26 movie-selection slot system (in repo).

### 2.15 Custom music / custom soundtracks — STILL REMOVED officially

- **Last game:** WWE 2K14 (2013) officially; removed 2K15 on both gens.
  (2K14 Jukebox also set menu music.)
- **What:** import your own songs as entrance themes (custom soundtracks /
  jukebox), assign any track to any superstar.
- **PC working model (verified in the modes lane):** 2K25/2K26 PC players
  replace tracks inside `music_8.pck` as `.wem` (SmackTalks Sound Editor /
  Discovery Audio Editor). Console: impossible. 2K26 has no built-in
  import (GamerBlurb 2K26 guide).
- **Bannon design:** `importTrack()` / `jukeboxPlaylist()` — **Bannon
  ships its own music import**: user audio file → entrance theme slot /
  jukebox playlist (menus, shows, Titantron audio). Bannon's own tracks +
  user tracks. No licensed-theme store dependency. (Owner direction,
  MEMORY: Bannon is a mod, use the files — the import is Bannon-native,
  not a 2K store purchase.)
- **Gaps:** none on the design — no 2K file needed; needs the audio
  import path and the entrance theme slot system (2K26 entrance system
  in repo).

### 2.16 Commentary depth — STILL REMOVED (era teams + line depth)

- **Last game:** 3-man booth + JR/Lawler Showcase: WWE 2K16 (2015).
  Lawler out of 2K25.
- **What was lost (verified this lane):**
  - **3-man booth (2K16):** Michael Cole + Jerry Lawler + **JBL**,
    first 3-man booth; "thousands of new lines… recorded… in side by
    side studio sessions" for authentic trio interaction.
  - **JR/Lawler (2K16 Steve Austin Showcase only):** Jim Ross returned
    alongside Lawler (JR confirmed out of 2K15); **Joey Styles** on the
    ECW Showcase match.
  - **2K15:** 30+ hours of jointly-recorded Cole + Lawler dialogue
    (first time recorded together).
  - PS3/Xbox 360 versions of 2K16 had only Cole + Lawler outside Showcase.
- **Now:** modern games use the current broadcast team; lines are
  thinner, more generic, not era-matched. **2K26 booth lineup NOT
  verified in this lane — do not cite one.**
- **Sources:** Wikipedia WWE 2K16 (https://en.wikipedia.org/wiki/WWE_2K16);
  WhatCulture 2K16 13 changes
  (https://whatculture.com/gaming/wwe-2k16-13-key-changes-you-need-to-know-about);
  GamesRadar 2K16 reality check
  (https://www.gamesradar.com/wwe-2k16-gives-wrestling-reality-check/).
- **Bannon design:** `commentaryBooth()` / `commentaryLine()` —
  commentary as a **mode-scoped** system, not one global booth: each
  mode/show/era picks its team (3-man, JR/Lawler for Attitude-era
  Showcase, Styles for ECW, `bannon-*` teams for Bannon shows). Line
  banks keyed to events (move, finisher, nearfall, rivalry, intro).
  **The brick refuses without a line bank — no lines are invented, and
  2K's recorded lines are NOT in hand and are not pulled.** Bannon-original
  voices/lines are to be written.
- **Gaps:** line banks do not exist yet (writing job, not a pull job).
  2K26 commentary hooks exist (match-start commentary + ring announcer
  audio fixed in update 1.021). 2K26 audio banks NOT inventoried.

### 2.17 Match Creator (full builder) — STILL REMOVED as a builder

- **Last game (full 3-step builder):** WWE 2K14 (2013), removed next-gen
  2K15. **Correction to the modes lane (new this lane):** Create-A-Match
  (custom rules, saveable) **RETURNED in WWE 2K18** (SmackDown Hotel
  2K18 page: "Match Creator / Create A Match returns in WWE 2K18: this
  addition lets players create a custom set of rules for a match, save
  them and use them in either Play Now or WWE Universe"). The "removed"
  claim applies to the 2K14 builder and to 2K15–17, not to every year
  after. 2K26: per-match rule toggles only ("change match rules in most
  matches" — TheGamer 2K26 guide). **Verify 2K18 Create-A-Match's exact
  scope against the repo before citing it as the full builder.**
- **The 2K14 builder, verbatim (verified this lane, SmackDown Hotel):**
  three-step process — **Environment, Win Conditions, Rules** — save as
  a custom match type.
  - Environment: Post-Match Replay (On/Off); Momentum Bar Charge Speed
    (Slow/Normal/Fast); Interference (On/Off); Ring Type (Standard /
    Steel Cage / Cage Blue / Cage Black / Hell In A Cell / Elimination
    Chamber / Inferno Ring / Extreme Rules).
  - Win Conditions: Pin And Give Up (Both / Pin Only / Submission Only /
    Off); 2 out of 3 Falls; Ironman; Over The Top Rope; K.O.; Last Man
    Standing; Finisher Match; First Blood; Flaming Table (Table only);
    Climb out of Cage (Cage only); Escape Through Door (Cage only).
  - Rules: DQ; Rope Break; Ring Out (No Exiting / No Count / 5 / 10 / 20
    Count); Elimination; Falls Count Anywhere; Time Limit; Object Select
    (Extreme Rules only — up to 4 weapons: chair, kendo stick, guitar,
    baseball bat, sledgehammer).
  - Craftable-only in 2K14: Falls Count Anywhere and First Blood could
    ONLY be crafted via Match Creator (not standalone menu types).
- **Sources:** SmackDown Hotel 2K14 match types
  (https://www.thesmackdownhotel.com/wwe2k14/match-types/); SmackDown
  Hotel 2K18 page (Create-A-Match return)
  (https://www.thesmackdownhotel.com/games/wwe-2k18); modes lane §C8.
- **Bannon design:** `createCustomMatch()` / `validateCustomMatch()` /
  `saveCustomMatch()` — the 2K14 three-step options verbatim; validation
  enforces the 2K14 scoping rules (flaming-table only on tables,
  climb/door only on cages, object-select only on Extreme Rules) and
  refuses incompatible combos; `saveCustomMatch()` returns a
  registry-compatible type object (`id`, `win[]`, `rules`) matching the
  `BANNON_2K26_MATCHTYPES_WIRING.json` shape. The Bannon Match Creator =
  the 33-type 2K26 registry + rule toggles + custom win-condition picker.
- **Gaps:** the single shared blocker for the restored types AND this
  builder is the `MatchCreatorTables.jsfb` decode (73,280 B, Tier 0,
  Batch A1) for per-type rule VALUES. The 2K14 builder UI itself is NOT
  in hand.

### 2.18 Create-A-Video / Highlight Reel — STILL REMOVED

- **Last game:** full Highlight Reel **WWE '13 (2012)** — best-supported
  by this chain (see below), **not pinned by a single source**; do not
  present a later year as fact. 2K14 removed Highlight Reel + Create-A-
  Titantron together and kept only a basic **Replay** (play back + save
  clips + screenshots). Pause-menu replays removed in 2K15 (both gens).
  A 2K16 review notes "The highlight reel is still missing".
- **What:** record/edit match highlights into a reel/video — pick moments
  (finishers, nearfalls, OMGs), trim clips, sequence them, add music /
  title, save + share; pause-menu replay to rewatch a match.
- **Sources:** SmackDown Hotel 2K14 creation suite (Highlight Reel +
  Custom Titantron removed)
  (https://www.thesmackdownhotel.com/wwe2k14/info/more-customization-than-ever);
  Rasslor 2K14 review
  (https://rasslor.blogspot.com/2013/11/review-wwe-2k14.html); GameFAQs
  2K14 boards (https://gamefaqs.gamespot.com/boards/704518-wwe-2k14/67637420);
  modes lane §C10.
- **Bannon design:** `createReel()` / `reelMark()` / `reelAddClip()` /
  `reelExport()` — match recorder marks events (finisher, nearfall, OMG,
  blood, table break, burial, scramble fall, title change); reel builder
  sequences marked clips with trim + title + music (uses the custom-music
  import, §2.15); export to a file + to the offline library (§2.19);
  Titantron clips can come from reels. This is a **replay/capture
  system, not a match system** — it belongs with Bannon's own
  recording/sharing tools.
- **Gaps / verify:** a 2K19 note ("Create a Video mode now allows you to
  use the MyCareer Mode cutscenes") suggests the video tool survived in
  some form into 2K19 — **verify before citing 2K19** as a source. No
  old-game files needed — rebuild.

### 2.19 Offline Community Creations equivalent — CANNOT BE PULLED

- **Status:** live service, not a game feature. Server sunsets: 2K22 Jan
  2024, 2K23 6 Jan 2025, **2K24 31 Mar 2026**, 2K25 31 Mar 2027
  (Switch 2: 31 Mar 2028). When 2K shuts a game's servers (~2 years after
  launch), ALL online functions die: online matches, Community Creations
  (upload/download of superstars, arenas, movesets, stories, logos,
  Titantrons), DLC/VC purchases, and the game is delisted.
- **Bannon design:** `createLibraryEntry()` / `libraryVerify()` /
  `libraryImport()` — **local/offline system ONLY**. Bannon must NOT
  depend on 2K servers. Every creation is a folder with a manifest
  (kind, author, version, sha-256 hash, dependencies); import/export by
  copying the folder; hash-verified on import; versioned so updates do
  not silently overwrite. Covers: superstars, arenas, movesets, stories
  (Story Designer), finishers (Create-A-Finisher), Titantrons, reels,
  tracks, championships, shows. DLC Showcases are content to pull from
  game files, not the store. The brick validates the manifest shape; it
  does not read files (the caller computes the sha-256).
- **Gaps:** the creation library directory + manifest schema adoption
  (this file is the schema draft) still need landing in the repo. No
  server, no account, no store — by design.

## 3. Corrections / new findings vs the prior lanes

1. **Lumberjack last game narrowed:** modes lane said "SvR era, exact
   last year unverified". This lane verifies it in **SvR 2011** (Cena
   RTWM WrestleMania main event) and SvR 2010. Exact last game still
   unpinned, but the floor moved from "SvR era" to "≥ 2011".
2. **Match Creator — 2K18 partial return found:** the modes lane said
   the full builder was removed in 2K15 with only per-match toggles in
   2K26. This lane found Create-A-Match **returned in 2K18** (custom
   rules, saveable, usable in Play Now or Universe). Its exact scope vs
   the 2K14 builder is unverified — do not cite it as the full builder
   until checked.
3. **Universe draft / show intros in 2K26 — UNVERIFIED social claim:**
   a Feb 2026 Instagram video claims 2K26 Universe restored the draft
   (cutscenes, faction picks, customisable allocations) and show intros
   in spectator mode only. Single social source; the repo must be checked
   before the "STILL REMOVED" lines change. Flagged in §2.13, not adopted.
4. **Highlight Reel last year:** best-supported WWE '13 by the removal
   chain (removed in 2K14 with Titantron), not pinned by a single source;
   the 2K19 survival note needs verification. Both flagged, not claimed.
5. **Create-A-Finisher conflict re-confirmed:** TheGamer's 2K20 removal
   claim is best read as an error; weight of sources = 2K15 removal,
   last in 2K14. Do NOT cite 2K20.
6. **MyGM gaps still not itemised:** the SmackDown Hotel comparison
   table was not read line-by-line in this lane either. Only the verified
   gaps in §2.10 are claimed.

## 4. Shared blockers / next steps (owner decides)

1. **Decode `MatchCreatorTables.jsfb`** (73,280 B, Tier 0, Batch A1) —
   unlocks per-type rule values for every restored type at once AND the
   Match Creator builder. Still the single shared blocker.
2. **Live multi-man engine** — Scramble (5 active), Slobber Knocker
   queue, Lumberjack ringside AI all sit on it. Prove 4 live first
   (per the engines brick), then 5/8/30.
3. **Clip-name search in the 2K26 banks** (4,829 clips) for ladder /
   cage / finisher names — the Create-A-Finisher library and the
   pose-tag chain depend on decoded clips.
4. **Decode `UniverseData.jsfb`** — it is MISSING (238 KB), not just
   undecoded; the 167 UNI_Action registry is the Story Designer base
   only until that file is recovered or rebuilt.
5. **Read the SmackDown Hotel MyGM comparison table line-by-line**
   before claiming further SvR-vs-MyGM gaps.
6. **Check the repo for the 2K26 Universe draft/intro claim** (§2.13)
   and for the 2K18 Create-A-Match scope (§2.17) — both change whether
   those items are rebuilds or wire-the-2K26-form jobs.
7. **Acquire (owner's own copies):** WWE '13 (Scramble, Titantron,
   Highlight Reel), WWE 2K14 full files (Story Designer, Finisher,
   Match Creator, First Blood, Slobber Knocker), SvR 2008 (Buried Alive,
   GM Mode), 2K16 PC recomp already in hand covers Showcase-only
   Buried Alive + JR/Lawler commentary.
8. **Writing jobs, not pull jobs:** commentary line banks (Bannon-original),
   Bannon tower floor lists, Bannon Showcase chapter lists (from the OTTR
   books), offline-library landing in the repo.
9. **Owner decisions owed:** First Blood blood-win in Bannon canon
   (§2.3); Slobber Knocker re-gating behind the 21-win unlock or not
   (§2.5 — this lane defaults to NOT gated); Create-A-Finisher damage
   rule (final-clip-only, §2.9); GM ratings formula values (§2.10);
   First Blood severity threshold (§2.3).

## 5. Sources (verbatim URLs used this lane)

- GameFAQs SvR 2008 guide: https://gamefaqs.gamespot.com/ps2/938802-wwe-smackdown-vs-raw-2008/faqs/50829?print=1
- Neoseeker SvR 2007 FAQ: https://faqs.neoseeker.com/Games/PS2/wwe_svr_2007_a.txt
- Slam Wrestling THQ designer interview: https://slamwrestling.net/news/getting-into-the-smackdown-vs-raw-game-with-thqs-designer/
- SmackDown Hotel time-limit page: https://www.thesmackdownhotel.com/match-types/time-limit
- WrestlingNewsSource Scramble rules: https://www.wrestlingnewssource.com/news/8008/Updated-Rules-For-Championship-Scramble-Matches-At-WWE-Unforgiven/
- TheSportster Scramble failure: https://www.thesportster.com/wwe-championship-scramble-was-failure-explained/
- SmackDown Hotel lumberjack page: https://www.thesmackdownhotel.com/match-types/lumberjack-match
- GameSpy SvR 2010 walkthrough: http://ps3.gamespy.com/playstation-3/wwe-smackdown-vs-raw-2010/guide/page_29.html
- Freeola SvR 2011 walkthrough: https://walkthrough.freeola.com/game/101136/ps3/wwe-smackdown-vs-raw-2011.html?page=2
- Wikipedia Lumberjack match: https://en.wikipedia.org/wiki/Lumberjack_match
- Game Informer 2K14 Streak preview: https://gameinformer.com/games/wwe_2k14/b/xbox360/archive/2013/10/14/the-undertaker-s-streak-is-on-the-line-in-new-wwe-2k14-mode--
- Bleacher Report 2K14 review: https://bleacherreport.com/articles/1826250-wwe-2k14-review-impressions-roster-gameplay-videos-creation-suite-and-more
- CheatCC 2K14 unlocks: https://www.cheatcc.com/articles/wwe-2k14-cheats-cheat-codes/
- Neoseeker 2K14 walkthrough: https://www.neoseeker.com/wwe-14/faqs/823985-wwe-2k14-a.html
- 2K14 manual (archive.org): https://archive.org/stream/manualzilla-id-5653871/5653871_djvu.txt
- Bleacher Report First Blood: https://bleacherreport.com/articles/1260915-wwe-10-match-types-that-need-to-make-a-comeback
- TheSportster First Blood: https://www.thesportster.com/wrestling/goofy-gimmick-matches-good-wwe-aew/
- SmackDown Hotel 2K14 match types: https://www.thesmackdownhotel.com/wwe2k14/match-types/
- Simple Wikipedia WWE '12: https://simple.wikipedia.org/wiki/WWE_%2712
- Game Informer WWE '12 review: https://gameinformer.com/games/wwe_12/b/ps3/archive/2011/11/21/review?amp=
- IGN WWE '12 RTWM preview (via SDH): https://www.thesmackdownhotel.com/news/wwe12/new-wwe-12-ign-com-preview-a-new-road-to-wrestlemania-trailer-inside
- GameGrin 2K14 preview: https://www.gamegrin.com/previews/wwe-2k14-preview/?os=20
- Gamicus WWE 2K series: https://gamicus.fandom.com/wiki/WWE_2K_(series)
- WeGotThisCovered 2K14 review: https://wegotthiscovered.com/gaming/wwe-2k14-review/
- GameFAQs 2K14 walkthrough: https://gamefaqs.gamespot.com/ps3/704519-wwe-2k14/faqs/68498?page=3
- KB Technologies 2K14 review: https://kb-technologies.blogspot.com/2013/10/wwe-2k14-review.html
- GameFAQs Story Designer thread: https://gamefaqs.gamespot.com/boards/704518-wwe-2k14/68893805
- Annals of America 2K14 Q&A: https://annalsofamerica.com/who-has-the-highest-overall-in-wwe-2k14/
- GameFAQs SvR 2008 walkthrough: https://gamefaqs.gamespot.com/xbox360/938801-wwe-smackdown-vs-raw-2008/faqs/56007
- SmackDown Hotel MyGM vs SvR GM comparison: https://www.thesmackdownhotel.com/news/wwe2k22/wwe-2k22-mygm-compared-to-gm-mode-in-svr-2006-2007-2008
- SmackDown Hotel 2K26 MyGM guide: https://www.thesmackdownhotel.com/news/wwe2k26/wwe-2k26-mygm-mode-full-guide-all-features-tips-tricks
- Windows Central 2K26 ringside report: https://www.windowscentral.com/gaming/wwe-2k26-has-unleashed-a-mountain-of-new-gameplay-information-and-its-packed-with-changes-and-additions-for-mygm-universe-and-the-creations-suite
- GameSpot 2K18 MyCareer: https://www.gamespot.com/articles/wwe-2k18s-expanded-mycareer-mode-detailed/1100-6453348/
- PlayStation Lifestyle 2K18 career: https://www.playstationlifestyle.net/2017/09/13/wwe-2k18-career-mode-fully-revamped-features-a-story
- ComicBook 2K18 career: https://comicbook.com/gaming/news/wwe-2k18-career-mode-wrestlemania/
- WWE.com 2K18 MyCareer: https://www.wwe.com/section/wwe-2k18/article/wwe-2k18-mycareer-mode-details-revealed
- 2K20 manual (PDF): https://cdn.2kgames.com/manuals/wwe2k20/xb1/2KSWIN_WWE2K20_XB1_Online_Manual_5361200_ENG.pdf
- Magic Game World towers guide: https://www.magicgameworld.com/wwe-2k20-wwe-towers-guide/
- Take-Two 2K20 announcement: https://ir.take2games.com/node/26421/pdf
- GameRant 2K25 no-show-intros: https://gamerant.com/wwe-2k25-no-show-intro-cutscenes-myuniverse-mode/
- SmackDown Hotel 2K18 page: https://www.thesmackdownhotel.com/games/wwe-2k18
- SmackDown Hotel 2K14 creation suite: https://www.thesmackdownhotel.com/wwe2k14/info/more-customization-than-ever
- SmackTalks Titantrons thread: https://smacktalks.org/forums/topic/51100-titantrons/
- Fing Monkey 2K14 review: http://www.fingmonkey.com/2013/11/wwe-2k14.html
- Wikipedia WWE 2K16: https://en.wikipedia.org/wiki/WWE_2K16
- WhatCulture 2K16 13 changes: https://whatculture.com/gaming/wwe-2k16-13-key-changes-you-need-to-know-about
- GamesRadar 2K16 reality check: https://www.gamesradar.com/wwe-2k16-gives-wrestling-reality-check/
- Rasslor 2K14 review: https://rasslor.blogspot.com/2013/11/review-wwe-2k14.html
- GameFAQs 2K14 Titantron thread: https://gamefaqs.gamespot.com/boards/704518-wwe-2k14/67637420
- Prior lanes (workspace): bannon-removed-features.md, bannon-removed-features-modes.md
