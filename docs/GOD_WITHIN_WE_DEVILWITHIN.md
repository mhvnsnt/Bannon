# God Within — WE v1.8.0 + Devil Within Wiring

**Status: v1.1.0 wired — 2026-11-20.** Engine brick `BANNON_GODWITHIN_WE_DW` (v1.1.0) in
`BANNON_v150.html` + `BANNON_v150.src.html`. Data in `assets/data/godwithin/`.
Headless harness: 193/193 pass (`tools/godwithin-we-dw/harness.cjs`).
Gap audit: `tools/godwithin-we-dw/WE_GAP_AUDIT.md` (33 WE gaps + 2 fixes + 14 DW gaps,
all wired in v1.1.0 unless the audit marks them out of scope).

**What this is:** the commercial systems are the FOUNDATION; Bannon's God Within spine
layers on top (Mars ~18:30, layer-don't-replace). Wrestling Empire v1.8.0 and Tekken 5's
Devil Within were studied as design references — **no code was copied from either**.
The WE decompile is commercial code (study/teardown only); the Tekken 5 recomp has no
licence (reference only). Everything in the brick is Bannon's own original code, built
on the modules that already ship.

**Sources (sourcing phase 2, 2026-11-20):**
- WE v1.8.0 decompile: `game-reverse-engineering` repo `teardown/wrestling-empire/`
  (86 .cs files, 212,870 lines; `Characters.cs:10: latestVersion = 1.8f`, `no_chars = 350`).
- Devil Within content: CJ800's GameFAQs FAQ v2.30a + Tekken Wiki + MrPrinceYL recomp docs
  (`tekken5-recomp`, `devilwithin-coop`) + smb123w64gb/Tekken5_Tools.
- Full sourcing record: `godwithin-we-devilwithin/INVENTORY.md` (workdir, not in repo).

## The honest headline: most of WE was already wired

Before this build, the engine already had most of Wrestling Empire's surrounding game,
wired by earlier lanes. This build does NOT redo any of it — it fills the gaps and
layers the WE v1.8.0 + Devil Within systems on top. Evidence is file:line in
`BANNON_v150.html` (muse/web-upgrade, pre-this-PR line numbers).

| WE system | Already wired | Where |
|---|---|---|
| Roam clock, needs, money, travel | `BANNON_LIFE` (clock 2 min/sec, day = 12 real min; $240 start; `goTo` with physical edge-walk exits) | ~49465–50370 |
| NPC schedules | `BANNON_LIFE.whereIs` (time-of-day parts: NIGHT→home, MORNING→work/home, MIDDAY→food/work, AFTERNOON→work/gym, EVENING→food/hang) | ~49694 |
| NPCs as real bodies | `BANNON_LIFE.populate` (up to 6 real Fighter bodies via `new Fighter` → `dressFighter`, despawn on leave) | ~49722 |
| Contracts / negotiations | `BANNON_UNIVERSE` (`demands`/`negotiate`/`bookingBreach`: salary, merchCut, creativeControl, guaranteedWins, length, downside, signBonus; ego/loyalty/rival-interest model) | ~41440–41500 |
| Promos / turns / rivalries | `BANNON_UNIVERSE` (`promoBattle`, `turnHeel`/`turnFace`, rivalry graph, `topFeuds`) | ~41400–41530 |
| Training (per-stat) | `BANNON_LEGACY.train(name, stat)` (6 stats, diminishing returns, 6% injury risk) | ~42754 |
| Training (gym base) | `BANNON_LIFE.train(hours)` (time/energy/physical/morale + RPG XP) | ~49990 |
| Meetings / court | `BANNON_LEGACY` (`rollMeetings`, `rollCourt`) + `BANNON_MDICKIE_LEGACY_MODULE` | ~42704–42848 |
| Dialogue DB | `BANNON_DIALOGUE` + `BANNON_STORY` (rel/align/attitude/turnHeat) | ~41590–41793 |
| Environments | `BANNON_ENVIRONMENTS` (ARENA, BACKSTAGE, PARKING, CITY, JAIL, GYM) + `BANNON_WORLD` (49+ MDickie venues) | ~44036 |
| Props | `BANNON_FULL_PROPS` (MDickie prop catalog) | — |
| Promotions | `BANNON_PROMOTIONS` (16 promotions) | — |
| Roam camera | `updateRoamCamera` (MDickie fixed three-quarter follow cam, default in roam) + `CAM_CFG.mode='broadcast'` override | ~13280–13310 |
| God Within spine | `BANNON_GODWITHIN.start()` (home spawn, proximity TALK/CHALLENGE/LEAVE, LIFE handoff) | ~43647 |
| Open world | `BANNON_GODWITHIN_OPEN_WORLD` (`initiateBrawl`, `startQuestTalk`) | ~44703 |
| WE match engine + promo + moves | PR #140 (native `bannon_we_match.h`, `bannon_we_promo.h`, `assets/data/we/moves.json`) | — |
| WE CPU logic + Atlas | PR #119 | — |
| WE UE wiring | PR #120 | — |

## The six build-plan steps — what this build adds

### Step 1 — Open hub map (locker room → arena → parking lot → street)

**Already there:** the LIFE exit graph + physical travel (`goTo`, edge-walk exits).
**This build adds** (`BANNON_GODWITHIN_WE_DW.hub/goHub`):
- The canonical God Within path through the world: locker room → arena → parking lot →
  street → junction → suburbs → trailer park, resolved through `BANNON_LIFE.places()`.
- **WE v1.8.0 outside world:** 4-way junction, suburbs, trailer park (data; resolves when
  the world builder has those roles, falls back to the nearest STREET place).
- **WE v1.8.0 vehicles:** bicycle (1.5× travel time), car (0.6×), van (0.8×) — travel time
  multiplier applied through `LIFE.goTo`'s `opts.mins`.
- **WE v1.8.0 rentable houses:** suburbs house ($60/week), trailer ($35/week) — paid from
  LIFE money, recorded in the save. Cheaper than a hotel, per the changelog.
- **WE v1.8.0 plane access:** $100, charged when travelling to a TRANSIT/airport place.

### Step 2 — Populated world (NPCs with schedule/attitude)

**Already there:** NPC schedules (`whereIs`), real NPC bodies (`populate`), dialogue DB.
**This build adds:**
- **Template dialogue** (`templateLine`): WE's dialogue model (NEGAFEHECNL.cs) — lines built
  from LIVE universe data (name, promo, title, rating, contract weeks, rivalry heat), not
  fixed scripts. Rides along with `OPEN_WORLD.startQuestTalk` (wrapped, additive): every
  TALK now also says something built from the universe right now.
- **Gossip** (`gossip`): WE's news/gossip model (BFBKLJHKKGE.cs) — live universe news plus
  generated "A fight erupted backstage between X and Y" lines from the rivalry graph.
- **Devil Within team rule** (`startBrawl`, `canHit`): only figures of DIFFERENT teams can
  hit each other (player team 0). Brawl targets get team 1; same-promo, same-allegiance NPCs
  nearby join team 1 as allies. `canHit(a,b)` is exposed for a hit-path guard (v2 — the
  combat lane owns the hit path; this brick sets the flags).

### Step 3 — Daemon core (persona, quests, allegiance, turns escalate the daemon)

**Already there:** universe contracts/promos/rivalries, RPG quest chain, STRONGER momentum.
**This build adds — the Devil gauge as the daemon-core template** (Devil Within §3):
- **Gauge** (0–100): fills from fighting (+1/tick in active combat), taking hits (+8/hit,
  read-only HP probe), and KOs (+20). Full gauge announces "The daemon is ready."
- **Transform** (`transform`): requires a full gauge. Pushes surrounding mobs away (the
  Devil Within transform-as-escape), sets daemon form: **1.5× damage** — PATCHED in v1.1.0
  (see below), **2× Force** on gauntlet kills.
- **The 1.5× damage patch (v1.1.0, audit D-14 — RESOLVED).** v1.0.0 set
  `window.BANNON_DAEMON_DMG_MULT` but nothing read it. The engine's hit path ALREADY applies
  the attacker's `powerMultiplier` — `applyDamage` does
  `if (attacker && attacker.powerMultiplier) dmg *= attacker.powerMultiplier`, and the
  Fighter constructor sets it from the character profile. So the patch touches NO combat
  code: `transform()` saves the player's base `powerMultiplier` and sets it to base × 1.5;
  `revert()` restores the base. `startFight()` rebuilds the fighters array, so the brick
  wraps `startFight` (additive, same pattern as the other wraps) to re-assert the multiplier
  after every rebuild, and the 1s drain tick re-asserts it while transformed.
  `window.BANNON_DAEMON_DMG_MULT` is kept as the public signal for any other lane.
- **Drain:** health AND gauge drain while transformed (~50s of daemon form on a full gauge);
  gauge empty = revert. Manual revert keeps the remaining gauge.
- **Reset per run:** the gauge empties at the start of each gauntlet stage — "burn it on
  the boss," per Devil Within.
- **Contracts in the world** (`contractOffer`/`signContract`): the universe's `negotiate()`
  with the full WE clause set on top — the **15 clauses, corrected in v1.1.0** (signed int
  ids −6..9, verbatim WE text from HJMNFNHBABO.cs). v1 had 12, with Incentive's text wrong,
  an invented `winLossOnlyPay`, Title Push renamed, and No Creative Control (−1) + Win Bonus
  (3) missing. v1.1.0 adds the clause ENGINE: `contractGenerate()` (length 4–48 weeks, pay
  rounded to 100, sign bonus rounded to 1,000), `contractPage()` (5 Title/Value rows +
  ClauseExplain + SignatureLine), `payForWeek()` (Downside Guarantee / Incentive /
  Enhancement Talent / Win Bonus / Favoured Nations pay rules), `canSignRival()` (No Compete
  blocks rival signings — enforced in `signContract`), `canTerminate()` (Iron Clad blocks
  termination), `medicalCover()` (Health Insurance), `titlePushActive()` / `fewerDates()` /
  `extraDatesOk()`. The promoter leads with three; the full set is in the offer data.

### Step 4 — Backstage as space (walkable locker room/office)

**Already there:** LIFE_UI place-aware menu actions, envs, props catalog.
**This build adds** (`rooms`/`interact` + panel):
- **Gym stations** (WE Manual mapping): weights → strength, punchbag → skill/technique,
  climbing wall → agility/speed, track → stamina. Each calls `LIFE.train(hours)` for the
  time/energy/physical base AND `BANNON_LEGACY.train(name, stat)` for the per-stat bump
  (diminishing returns, injury risk), plus the WE health cost (−2 physical). WE stat names
  map to Bannon's: skill → technique, agility → speed.
- **Office:** promoter desk runs a real meeting (`LEGACY.rollMeetings`) and presents a
  contract offer (`contractOffer`).
- **Lockers:** gear/stock listing. **Announce desk:** take the desk at the arena.
- **Panel:** `☰ WE/DW` button in the God Within banner opens the brick's panel (daemon
  gauge + TRANSFORM, room props, gauntlet stages, Evil Symbol count, camera cycler).

### Step 5 — Persistence (roam progress saved)

**Already there:** `bannon_universe_v1`, `bannon_life_v1`, `bannon_story_v1`,
`bannon_stats_v1` (mode-scoped).
**This build adds** (`bannon_godwithin_v1`, versioned, `v:2` in v1.1.0):
gauge, form, playthroughs, quests done, Evil Symbols found, gauntlet progress
(unlocked stage, best rank per stage, clears, checkpoints), houses rented, vehicle,
parked vehicles, contracts signed in-world (with clause ids), daemon heat, camType,
spirit, attitude map, permanent Devil flag, StarBlade flag, clear rewards, symbols
exchanged, DW objects, inventory, curtain state, attitude/sleep logs, photos, gestures
used, news seen. Auto-saved on every state change. **v1.1.0 migration:** a v1 save loads
into v2 with every v1 field preserved (`migrateState`, harness-tested); every save also
writes `bannon_godwithin_v1_bak`, and load falls back to the backup if the primary is
unreadable.
- **Evil Symbols:** 40 collectibles, 8 per stage — only on the 2nd playthrough onward
  (per Devil Within). Each gauntlet stage hides 8 at fixed offsets around the stage env;
  walking near one collects it. Full 40-item table (character/item/costume/FAQ location)
  in `assets/data/godwithin/devilwithin.json`.
- **Gauntlet rank:** the Devil Within result screen — 7 aspects (clear time, Force, combo
  max, K.O. rate, total damage, boss battle, retry), each ranked, feeding an overall rank.
  Gold = (Force + 5,000) × multiplier — the real formula and the real multiplier table
  (S–D × Easy–Very Hard, 1.0–4.6). **Aspect thresholds are TUNABLE Bannon defaults** (the
  FAQ doesn't publish per-stage S standards — see Limits). Each retry drops one overall rank.

### Step 6 — Follow-cam camType (hard-cam / follow-behind / MDickie roam)

**Already there:** the MDickie roam camera (`updateRoamCamera`) + broadcast override.
**This build adds** (`camType`/`setCamType` + banner `CAM` button):
- `mdickie` (default): the shipped roam camera, untouched.
- `follow`: the Devil Within third-person camera — behind the player, yaw following travel
  direction, distance/height scaling with speed. Implemented as a rAF loop registered after
  the engine's camera work, so it wins the frame. (Ordering assumption documented in code.)
- `hardcam`: the broadcast override (`CAM_CFG.mode='broadcast'`), restored on switch-back.
- **v1.1.0 camera** (BLNKDHIGFAN.cs): `corner` (mode 7 — nearest ceiling-corner position,
  arena ±58 h14, Junction ±50 h50), `random` (a random angle each cut, Nov 2025),
  `photoMode(charId, costume, side, scale)` (PGJOAKANLCN — Photo BG + Photo Overlay,
  170°/190° facing, BG z=750×scale, overlay z=−500×scale; shots saved to the save file),
  `camFocal()` (the hips-anchored focal point), `followCamPushOut()` (+25% distance as the
  camera gets close). The banner CAM button cycles all five types.

## v1.1.0 — what the gap audit finished

The audit (`tools/godwithin-we-dw/WE_GAP_AUDIT.md`) read v1.0.0 against the v1.8.0
decompile's 43 classes and found 33 WE gaps + 2 fixes + 14 DW gaps. v1.1.0 wires them
all (except the ones the audit marks out of scope for this stream — see below).

**WE v1.8.0 systems wired in v1.1.0:**
- **World builder (W-1, W-2):** the full 39-location map (`locations()`, `locationName()`,
  `blocksFor()`, `propsForLocation()`, `roleForLocation()`) — ids/names from World.cs,
  block/object counts measured from the GIMNNPMAKNJ.cs builder cases, plus the block record
  model (4 corners + ground + ceiling + type). Placing 3D blocks is the world builder's job.
- **Contracts engine (W-3):** see Step 3 above — the 15 corrected clauses + generation +
  pay rules + enforcement.
- **Screen-flow (W-4):** the 19-screen registry (`screens()`, `goScreen()`) — Roam, Card,
  Upgrade, Calendar, News, Finances, Titles, Trophies, Database, Atlas, Options, Roster,
  Editor, Meeting, Charts, Map, Save, Next Week, Booking Career — each mapped to the Bannon
  surface that serves it.
- **Camera v2 (W-5):** see Step 6 above.
- **Weapons + vehicles (W-6, W-7):** the ~92-weapon catalog (`weapons()`, `weaponByName()`,
  `weaponStock()`, `pickupWeapon()`) — barbed/bleed, explosives, medical, food that heals;
  vehicles extended with motorcycle/truck/bus + speed (`drive()`, `parkVehicle()`),
  `payPhone()` at the locations that have one.
- **Dialogue (W-8):** the 12 Talking Points categories (`dialogueCategories()`,
  `talkTo()`) — work with/against, end relationship, retire, challenge, praise, insult,
  ask advice, gossip, negotiate, apologise, threaten.
- **News (W-9, W-10):** the 15 headline families + templates (`newsGen()`, `weeklyNews()`,
  `postShow()`) — injury, contracts, titles, betrayal, retirement, death, polls,
  attendance, culture, comeback, apology, hype, feuds, money, events.
- **Gestures (W-11):** the 170-gesture library, grouped (`gestures()`, `gesture()`) —
  taunt, point, pose, respect, insult, prop, costume, emotion, conversation. Taunting
  raises spirit; pointing at an NPC opens Talking Points; costume taunts flag the change.
  Animation playback is the engine's animation system.
- **Furniture + inventory (W-12, W-13):** the 16-piece furniture table (`furniture()`,
  `stackProp()`, `breakProp()`) + the inventory (`inventory()`, `addToInventory()`,
  `removeFromInventory()`).
- **Spirit (W-14):** the yellow meter (`spirit()`, `spiritGain()`/`spiritLoss()`,
  `adrenalineRush()`, `breakdown()`) — carried into matches via the `startFight` wrap
  (+15 momentum at spirit ≥ 75); spirit ≤ 10 triggers a breakdown.
- **Sleep (W-15):** the Manual's Going Home rules (`sleepWE()`, 5am forced-sleep poller) —
  sleep by midnight or lose restore hours, rough sleep << bed, 5am forced sleep.
- **Curtain window (W-16):** AMBER/GREEN clock (`curtainWindow()`, `setCurtain()`,
  `missedCurtain()`, `interfere()`) — miss the window and it costs reputation,
  relationships and earnings unless you're on guaranteed money.
- **Roam money (W-17):** door costs, credit gate, weekly finances (`doorCost()`,
  `creditGate()`, `payDoor()`, `weeklyFinances()`, `cashOnFloor()`, `pocketCash()`).
- **Attitude (W-18):** meetings (`attitude()`, `agree()`, `refuse()`, `bother()`).
- **Career events (W-19):** weekly match + Hall of Fame (`careerEvents()`,
  `weeklyMatch()`, `weeklyMatchResult()`, `hallOfFame()`).
- **Rankings (W-20):** the Database lists (`rankings()`) — strongest, most skillful,
  most agile, toughest, best overall, highest paid, most successful, most popular, title
  history.
- **Match types (W-21):** 21 WE match types (`matchTypes()`) — incl. Most Falls Wins with
  the v1.8.0 Clockwork Carnage intervals rule noted (the rule itself is a PR #140
  follow-up, flagged in the audit).
- **Options + difficulty (W-22):** the options table + difficulty (`options()`,
  `difficulty()`, `setDifficulty()`, `challengeDifficulty()` — continued success below
  Very Hard may challenge you to raise it; refusing costs −1% popularity).
- **Federations (W-23):** the 15 WE feds + 5 weight classes + 7 title types
  (`federations()`, `weightClasses()`, `titleTypes()`, `weightClassFor()`).
- **Card structure (W-24):** slots/rounds/segments + validation (`cardStructure()`,
  `bookCard()`).
- **Audio cues (W-25):** the cue table (`sfx()`) — routes to `BANNON_FX` where a matching
  effect exists; full audio playback is engine-side.
- **Particles + hazards + treatment (W-26):** the particle catalog (`fx()`), the hazard
  table (`hazards()`, `hazardHit()`), medical treatment (`treat()` — Medical Kit +25,
  Syringe +10, restoring health/spirit faster). Damage application is the roam-combat
  lane's execution.
- **v1.8.0 moves addendum (W-28):** the 6 moves PR #140's `moves.json` is missing
  (`movesV180()`, `registerMoves()`, plus `assets/data/godwithin/we-v180-moves.json`) —
  369 Ripcord, 370 Taste Of Danger (rear), 442 Devil's Horn, 669 Short Arm, 670 Taste Of
  Danger (front), 671 Short Arm Clothesline — with the ripcord/front-special rule.
- **Actor slots + interference (W-29):** the slot model + interference agendas
  (`actorSlots()`, `interference()`).
- **Body parts (W-32) + costume rules (W-33):** the catalog as data for the CAW lane
  (`bodyParts()`, `costumeRules()`, `changeCostume()`) — no editor built here; the CAW
  lane owns character creation.
- **Guide (W-31):** the 12 guide pages (`guide()`).

**Devil Within systems wired in v1.1.0:**
- **Moves (D-1):** the Jin (19) + Devil Jin (21) tables with damage (`dwMoves()`,
  `dwMove()`), gauge-spending specials (`hellfireBlast()`, `infernalDestruction()` —
  25/50 gauge, Bannon defaults; the FAQ says you must fill the gauge to use them).
- **Clear-game rewards + stage unlocks (D-2):** Stage Select, 1,000,000 gold, Devil Jin
  in roam, Cathedral/Final Stage/Final Stage 2 (`clearRewards()`, `stageUnlocks()`),
  permanent Devil Jin on a Medium clear (no drain, 1.5× damage, NO 2× Force, can't
  revert — the DW rule, enforced).
- **Symbol exchange (D-3):** all 40 Evil Symbols exchange for their Tekken 5
  customization item + 5,000 gold (`symbolRewards()`, `exchangeSymbol()`).
- **Objects (D-4):** the 12 DW object types (`dwObjects()`, `spawnDwObjects()`,
  `dwInteract()`) — crates, energy, access controls, floor switches, hover carts,
  pendulums, stone tiles, cracks, doors, Evil Symbols.
- **Checkpoints + retry + save rooms (D-5):** checkpoints recorded on each sub-area
  clear (`recordCheckpoint()`, `checkpoint()`, `retryStage()`, `saveRoom()`) — retry
  resumes at the checkpoint; save rooms disabled in Stage Select mode.
- **Two-phase stage 5 + Soul Sphere (D-6):** METAMO — Ogre falls, True Ogre rises with a
  fresh HP bar + transform pushback; the Soul Sphere is destructible components (core +
  4 crystals + 2 satellites + barrier, `soulSphereHit()`) — the stage clears when the
  core is destroyed.
- **Variants + difficulty (D-7):** mob variants (standard/speed/tricky/power, weighted by
  stage + mob nature) + difficulty scaling (Easy 0.75× / Medium 1× / Hard 1.25× / Very
  Hard 1.5× HP + damage — Bannon defaults).
- **Loot (D-8):** gold scaled by level + life S/M drops + blue/red energy (`lootDrop()`).
  Life L is never chosen as loot and never placed — effectively unused, per the FAQ.
- **Rank thresholds retuned (D-9):** `rankThresholds()` — still Bannon defaults (the FAQ
  doesn't publish per-stage S standards), now tuned from the FAQ's guidance.
- **Model seam (D-10):** every mob + boss mapped to its internal name, char-profile index
  and texture offset (`modelFor()`, `setModelOverride()`) — the clean swap for the real
  Tekken 5 models when the ISO lands.
- **Story (D-11):** the interludes (`story()`) — prologue, interludes 1–2 and the ending
  verbatim from the FAQ; interludes 3–4 are Bannon-written bridging text, labelled as such.
- **Controls (D-12):** the DW control table + lock-on cycling (`dwControls()`,
  `cycleLockOn()`).
- **StarBlade (D-13):** the hidden spaceship in Stage 4-2, room 1 (`starblade()`) —
  blast the wall as Devil Jin, jump the tiles, collect the ship, beat Stage 4.
- **1.5× damage (D-14):** RESOLVED — see Step 3 above.

**Out of scope for this stream (per the audit):** the v1.8.0 zone ROLES in the world
builder (world-builder lane — LIFE exposes no place-registration API); the Clockwork
Carnage intervals rule (PR #140 follow-up); the character creator (CAW lane); hazard
damage application + move animation (roam-combat lane); live audio playback (engine).

`startGauntlet(stage, difficulty)` runs a Devil Within stage inside God Within:
5 stages (Laboratory A/B, Egypt A, Blue Ruins A/B) with the real bosses (Modified Gun
Jack, Clone-Heihachi, Ogre, Soul Sphere, Ogre then True Ogre), the real mob tables
(HP/Force per level, FAQ numbers), and the real structure (4 sub-areas + boss + save).

- Mobs spawn as Fighter bodies through the same path `BANNON_LIFE` uses, wearing the DW
  mob colours from the FAQ's appearance table. DW HP (10–24) × 5 = Bannon HP. v1.1.0 adds
  mob variants (standard/speed/tricky/power, weighted by stage + mob nature) and difficulty
  scaling (Easy 0.75× / Medium 1× / Hard 1.25× / Very Hard 1.5× HP + damage).
- Combo Force uses the real table (5–100+ hits → 10–1,800 Force). Devil-form kills pay 2×
  (except in permanent Devil form — the DW rule). Loot: gold scaled by level + life S/M
  drops + blue/red energy.
- Stage 4's boss is an ARENA, not a character (Devil Within has no boss4) — v1.1.0 makes
  it destructible components: core + 4 crystals + 2 satellites + barrier. Break the
  crystals to drop the barrier, then destroy the core; the stage clears when the core falls.
- Stage 5 is TWO fights (v1.1.0): Ogre, then — METAMO — True Ogre with a fresh HP bar.
- Checkpoints (v1.1.0): recorded on each sub-area clear; retry resumes there. Save rooms
  (disabled in Stage Select mode). Clear-game rewards: Stage Select, 1,000,000 gold,
  Devil Jin in roam, Cathedral/Final Stage/Final Stage 2. Permanent Devil Jin on a Medium
  clear. Evil Symbols exchange for their customization item + 5,000 gold. StarBlade hides
  in Stage 4-2, room 1.
- Stage clear → result screen (rank + gold) → next stage unlocks → RPG XP + LIFE gold.
- **Stand-ins, labelled as such:** mobs and bosses are Bannon Fighter bodies wearing DW
  names/stats/colours; stage envs map to Bannon envs (lab→ARENA, lab B→BACKSTAGE,
  Egypt→CITY, Blue A→JAIL, Blue B→GYM). Real Devil Within models and geometry need the
  Tekken 5 ISO — see Gaps.

## Bug fixed along the way

`BANNON_GODWITHIN_OPEN_WORLD`'s TALK (QUEST) and BRAWL buttons called
`BANNON_GODWITHIN.nearestNPC()` — but `nearestNPC` was never exported from
`BANNON_GODWITHIN`, so both buttons silently did nothing (guarded by `if(...)`).
Fix: export it (`return { start, stop, talk, challenge, isActive:()=>active, nearestNPC }`,
mirrored in both HTML files). One word; both buttons now work.

## Data files

- `assets/data/godwithin/devilwithin.json` — Jin (19 table rows) + Devil Jin (21 rows)
  moves with damage, Devil gauge rules, combo bonus table, 5 stages + bosses, 30 mob
  rows (HP/FP per level), rank multipliers + formula, all 40 Evil Symbols, unlockables,
  story beats, engine facts (TK5DATA2, BDPK, teams, shared input path, camera), cut content.
  v1.1.0 adds: boss profiles, variants, difficulty scaling, the model seam (D-10), rank
  thresholds, Soul Sphere components, stage-5 two-phase, clear rewards, checkpoints,
  symbol exchange rules.
- `assets/data/godwithin/we-v180.json` — version proof (1.8.0, 350 chars), the 43 classes
  (10 core + 33 systems), 15 contract clauses (corrected), **39 locations** (was 24 names),
  20 props, training stations, roam rules, v1.8.0 changelog, career stats, dialogue/news
  models, already-wired PRs. v1.1.0 adds: the full location table (blocks/objects/props/
  LIFE roles), the block model, 92 weapons, 16 furniture pieces, 170 gestures, headline
  families + templates, dialogue categories, screens, match types, options, card structure,
  guide, camera model, federations/weight classes/title types, audio cues, particles,
  hazards, body parts, costume rules, door costs, roam-rules v1.1.0, actor slots.
- `assets/data/godwithin/we-v180-moves.json` (NEW v1.1.0) — the 6 v1.8.0 moves PR #140's
  `moves.json` is missing (369 Ripcord, 370 Taste Of Danger rear, 442 Devil's Horn,
  669 Short Arm, 670 Taste Of Danger front, 671 Short Arm Clothesline) + the
  ripcord/front-special rule.
- `tools/godwithin-we-dw/WE_GAP_AUDIT.md` (NEW v1.1.0) — the full gap audit: what v1.0.0
  missed, what v1.1.0 wired, what's out of scope and why.

## Limits — what v1.1.0 does NOT claim

1. **No Tekken 5 ISO in hand.** Mars's own Tekken 5 USA (SLUS-21059) ISO is still the
   only route to actual Devil Within models/motions. Hunted GitHub + the web 2026-11-20:
   no decrypted TK5DATA2 extract, no Devil Within model rips, no `gym_*` motion converter
   exists publicly. The recomp + Tekken5_Tools (already in hand) are the pipeline for when
   the ISO exists. Until then: mobs/bosses are Bannon-body stand-ins, stages are Bannon
   envs. The model seam (D-10) is ready — `setModelOverride()` swaps a stand-in for a real
   model without touching the gauntlet. **This is the one flag for Mars.**
2. ~~**The 1.5× daemon damage is a flag, not a patched hit path.**~~ **RESOLVED in v1.1.0**
   — the transform now sets the player's `powerMultiplier` to base × 1.5, which the
   engine's `applyDamage` already applies. No combat code was touched. See Step 3.
3. **Rank aspect thresholds are TUNABLE defaults**, not the real Devil Within per-stage S
   standards (the FAQ doesn't publish them). The formula and multiplier table are real.
   v1.1.0 retuned the defaults from the FAQ's guidance — see `rankThresholds()`.
4. **No live-game verification.** The brick is verified headless (193/193) against stubs
   mirroring the real engine signatures — not yet played in the live game. The panel,
   follow-cam, photo mode and gauntlet play need a live browser play-through once the game
   boots cleanly (a boot failure `BOOT FAIL — applyShape, updateWobble` was being fixed on
   another lane as of 2026-11-20 ~19:04).
5. **WE v1.8.0 zones resolve through LIFE places.** If the world builder doesn't have
   JUNCTION/SUBURBS/TRAILER_PARK roles yet, those hub steps fall back to the nearest STREET
   place. Adding the roles to the world builder is follow-up work (LIFE exposes no
   place-registration API).
6. **Dialogue is template + news + the 12 Talking Points categories, not the full
   35,625-line engine.** WE's dialogue engine is the model; Bannon's layer fills templates
   from live universe data. Full branching meetings live in `BANNON_LEGACY`/`BANNON_STORY`
   already.

## API (window.BANNON_GODWITHIN_WE_DW)

**v1.0.0 (all kept):** `VERSION`, `enabled`/`setEnabled`, `save`/`load`/`state`/`resetSave`/`status`,
`gauge`/`form`/`gain`/`transform`/`revert`/`resetRun`,
`hub`/`goHub`/`vehicles`/`vehicle`/`setVehicle`/`houses`/`rent`,
`templateLine`/`gossip`/`startBrawl`/`canHit`,
`rooms`/`interact`/`contractOffer`/`signContract`,
`stages`/`startGauntlet`/`gauntletState`/`endGauntlet`/`rankRun`/`goldFor`/`comboBonus`,
`evilSymbols`/`symbolsFound`/`collectSymbol`,
`camType`/`setCamType`, `panel`/`togglePanel`/`renderPanel`.

**v1.1.0 — world + contracts + screens:** `locations`/`locationName`/`locationById`/
`blocksFor`/`propsForLocation`/`roleForLocation`/`v180Locations`,
`clauseById`/`clauseByKey`/`contractGenerate`/`contractPage`/`activeClauses`/`hasClause`/
`payForWeek`/`canSignRival`/`canTerminate`/`medicalCover`/`titlePushActive`/`fewerDates`/
`extraDatesOk`, `screens`/`goScreen`/`rankings`/`matchTypes`/`options`/`difficulty`/
`setDifficulty`/`challengeDifficulty`/`cardStructure`/`bookCard`/`guide`,
`daemonMult`/`applyDaemonMult`/`restoreDaemonMult`.

**v1.1.0 — camera + weapons + furniture:** `camModes`/`camFocal`/`followCamPushOut`/
`cornerCamPos`/`photoMode`/`photos`, `weapons`/`weaponByName`/`weaponStock`/`pickupWeapon`/
`drive`/`parkVehicle`/`parkedVehicles`/`payPhone`, `furniture`/`stackProp`/`breakProp`/
`inventory`/`addToInventory`/`removeFromInventory`.

**v1.1.0 — roam life:** `dialogueCategories`/`talkTo`/`dialogue`,
`headlineFamilies`/`newsGen`/`weeklyNews`/`postShow`, `gestures`/`gesture`,
`spirit`/`spiritGain`/`spiritLoss`/`adrenalineRush`/`breakdown`, `sleepWE`/
`startSleepPoller`/`stopSleepPoller`, `curtainWindow`/`setCurtain`/`missedCurtain`/
`interfere`, `doorCost`/`pocketCash`/`creditGate`/`payDoor`/`weeklyFinances`/`cashOnFloor`,
`attitude`/`attitudeChange`/`agree`/`refuse`/`bother`, `careerEvents`/`weeklyMatch`/
`weeklyMatchResult`/`hallOfFame`.

**v1.1.0 — federations + fx + moves:** `federations`/`weightClasses`/`titleTypes`/
`weightClassFor`, `sfx`/`fx`/`hazards`/`hazardHit`/`treat`, `movesV180`/`registerMoves`,
`actorSlots`/`interference`, `bodyParts`/`costumeRules`/`changeCostume`.

**v1.1.0 — Devil Within:** `rankThresholds`, `spawnMob`/`spawnBoss`/`bossProfile`/
`modelFor`/`setModelOverride`, `lootDrop`, `retryStage`/`saveRoom`/`checkpoint`/
`recordCheckpoint`, `symbolRewards`/`exchangeSymbol`, `dwMoves`/`dwMove`/`hellfireBlast`/
`infernalDestruction`, `clearRewards`/`stageUnlocks`, `dwObjects`/`spawnDwObjects`/
`dwInteract`/`soulSphereHit`, `story`/`dwControls`/`cycleLockOn`/`starblade`.

`data` (v1 tables + v1.1.0: locations, blockModel, screens, matchTypes, options, card,
guide, camModes, weapons, furniture, dialogue, headlines, gestures, federations,
weightClasses, titleTypes, sfx, particles, hazards, movesV180, bodyParts, costumeRules,
doorCosts, bosses, variants, difficulty, modelSeam, dwMoves, symbolRewards, dwObjects,
dwControls, dwStory).

Kill switch: `window.BANNON_GODWITHIN_WE_DW_ENABLED = false`.
