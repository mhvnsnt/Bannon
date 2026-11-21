# God Within — WE v1.8.0 + Devil Within Wiring

**Status: v1 wired — 2026-11-20.** Engine brick `BANNON_GODWITHIN_WE_DW` (v1.0.0) in
`BANNON_v150.html` + `BANNON_v150.src.html`. Data in `assets/data/godwithin/`.
Headless harness: 65/65 pass (`godwithin-build/verify/harness.cjs`, workdir only).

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
  Devil Within transform-as-escape), sets daemon form: **1.5× damage** (flag
  `window.BANNON_DAEMON_DMG_MULT` — see Limits), **2× Force** on gauntlet kills.
- **Drain:** health AND gauge drain while transformed (~50s of daemon form on a full gauge);
  gauge empty = revert. Manual revert keeps the remaining gauge.
- **Reset per run:** the gauge empties at the start of each gauntlet stage — "burn it on
  the boss," per Devil Within.
- **Contracts in the world** (`contractOffer`/`signContract`): the universe's `negotiate()`
  with the full WE clause set on top — the 12 clauses the universe layer doesn't have yet
  (Health Insurance, No Compete, Iron Clad, Enhancement Talent, Favoured Nations, Immediate
  Start, Incentive, Overtime, Part Time, Nepotism, win/loss-only pay, champion-booking
  promise). The promoter leads with three; the full set is in the offer data.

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
**This build adds** (`bannon_godwithin_v1`, versioned, `v:1`):
gauge, form, playthroughs, quests done, Evil Symbols found, gauntlet progress
(unlocked stage, best rank per stage, clears), houses rented, vehicle, contracts signed
in-world, daemon heat, camType. Auto-saved on every state change.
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

## The Gauntlet — Devil Within as a playable mode

`startGauntlet(stage, difficulty)` runs a Devil Within stage inside God Within:
5 stages (Laboratory A/B, Egypt A, Blue Ruins A/B) with the real bosses (Modified Gun
Jack, Clone-Heihachi, Ogre, Soul Sphere, Ogre then True Ogre), the real mob tables
(HP/Force per level, FAQ numbers), and the real structure (4 sub-areas + boss + save).

- Mobs spawn as Fighter bodies through the same path `BANNON_LIFE` uses, wearing the DW
  mob colours from the FAQ's appearance table. DW HP (10–24) × 5 = Bannon HP.
- Combo Force uses the real table (5–100+ hits → 10–1,800 Force). Devil-form kills pay 2×.
- Stage 4's boss is an ARENA, not a character (Devil Within has no boss4) — implemented
  as a wave round: the Soul Sphere turns the arena itself on you.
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
- `assets/data/godwithin/we-v180.json` — version proof (1.8.0, 350 chars), the 43 classes
  (10 core + 33 systems), 15 contract clauses, 24 locations, 20 props, training stations,
  roam rules, v1.8.0 changelog, career stats, dialogue/news models, already-wired PRs.

## Limits — what v1 does NOT claim

1. **No Tekken 5 ISO in hand.** Mars's own Tekken 5 USA (SLUS-21059) ISO is still the
   only route to actual Devil Within models/motions. Hunted GitHub + the web 2026-11-20:
   no decrypted TK5DATA2 extract, no Devil Within model rips, no `gym_*` motion converter
   exists publicly. The recomp + Tekken5_Tools (already in hand) are the pipeline for when
   the ISO exists. Until then: mobs/bosses are Bannon-body stand-ins, stages are Bannon
   envs. **This is the one flag for Mars.**
2. **The 1.5× daemon damage is a flag, not a patched hit path.** The brick sets
   `window.BANNON_DAEMON_DMG_MULT` (1.5 transformed / 1 human) and documents it; the
   combat lane needs to read it in the strike path (or a follow-up patches the strike
   method once its name is confirmed). Everything else about the transform works today
   (pushback, drain, 2× Force, gauge, revert).
3. **Rank aspect thresholds are TUNABLE defaults**, not the real Devil Within per-stage S
   standards (the FAQ doesn't publish them). The formula and multiplier table are real.
4. **No live-game verification.** The brick is verified headless (65/65) against stubs
   mirroring the real engine signatures — not yet played in the live game. The panel and
   follow-cam are browser-only surfaces (harness can't exercise DOM/rAF). Live verification
   (play a gauntlet stage, transform, train at each station) is owed before any claim that
   it plays right — and the game currently has a boot failure being fixed on another lane
   (`BOOT FAIL — applyShape, updateWobble`, 2026-11-20 ~19:04), so live verification waits
   for that fix.
5. **WE v1.8.0 zones resolve through LIFE places.** If the world builder doesn't have
   JUNCTION/SUBURBS/TRAILER_PARK roles yet, those hub steps fall back to the nearest STREET
   place. Adding the roles to the world builder is follow-up work.
6. **Dialogue is template + news, not the full 35,625-line engine.** WE's dialogue engine
   is the model; Bannon's layer fills templates from live universe data. Full branching
   meetings live in `BANNON_LEGACY`/`BANNON_STORY` already.

## API (window.BANNON_GODWITHIN_WE_DW)

`VERSION`, `enabled`/`setEnabled`, `save`/`load`/`state`/`resetSave`/`status`,
`gauge`/`form`/`gain`/`transform`/`revert`/`resetRun`,
`hub`/`goHub`/`vehicles`/`vehicle`/`setVehicle`/`houses`/`rent`,
`templateLine`/`gossip`/`startBrawl`/`canHit`,
`rooms`/`interact`/`contractOffer`/`signContract`,
`stages`/`startGauntlet`/`gauntletState`/`endGauntlet`/`rankRun`/`goldFor`/`comboBonus`,
`evilSymbols`/`symbolsFound`/`collectSymbol`,
`camType`/`setCamType`, `panel`/`togglePanel`/`renderPanel`,
`data` (stages, mobs, combo, rankMult, clauses, training, zonesV180, houses, vehicles,
planeCost, hpScale).

Kill switch: `window.BANNON_GODWITHIN_WE_DW_ENABLED = false`.
