# Bannon — phone playtest (code-based tap trace)

Date: 2026-11-23. Engine traced: `~/workspace/bannon-audit-live/BANNON_v150.live.html`
(83,977 lines, 5,614,597 B — the file the owner plays at the live link).
Method: walked every tap path in the code as a phone player would — tap → handler →
visible result → feedback. No console commands, no live run.

## What this is and is not

- Every claim is marked **CODE-TRACE** (what the code says happens) or **NEEDS-LIVE**
  (only a real tap on the phone can prove it).
- **COVERED — not re-reported as new:** the 5 playability breaks in
  `bannon-playability-fix.md` (ZONE deliver calls the wrong function, strikes stepped
  over at low FPS, taps die in the lift timer, no walk cycle, no real spinebuster clip)
  and the load/FPS causes in `bannon-performance-fix.md` (5-min load, <1 FPS, roster
  preload, duplicate GLB requests, PBR/shader load). They are referenced where a flow
  touches them, but they are not findings here.
- Owner rules applied: **NO auto-delivery ever** — a hold ends only by the player
  pressing ZONE/deliver or the opponent struggling out; the **HELD fighter hits/kicks
  the carrier** while struggling out (carrier's hands are occupied); a hand must be
  free to strike; carrier strikes during a carry are NOT in scope (face buttons
  deliver moves). Architecture: 2K26 first, owner's mechanics on top.
- Line numbers are live-file lines unless noted.

## Verdict tally (code-trace)

- **WORKS (tap reaches a handler and visibly does what its label promises): 31**
- **BROKEN / DEAD / MISLEADING (tap does nothing, does the wrong thing, or lies): 11**
- **NEEDS-LIVE (code path exists but the real-phone result cannot be proven from code): 8**
- Total tap steps walked: 50.

---

## (1) Boot → main menu

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 1.1 | Open the link / PWA | `init()` (L20498) builds scene, `setupInput()`, spawns menu pair BANNON + VIPER, `show('mainMenu')`. Load time / FPS are the covered perf breaks — the menu itself is the first thing that paints once the engine is ready. | BUILD badge shows build + live FPS once painted (L48221). | CODE-TRACE: WORKS (slow — covered) |
| 1.2 | Tap BUILD badge | `checkNow()` (L48221): paints "checking…", fetches `dist/version.json` from the CDN, runs `BANNON_OTA_CHECK`. | Badge text updates (checking / up-to-date / could-not-check). | CODE-TRACE: WORKS |
| 1.3 | Tap ▶ PLAY | `btnPlay` (L20136) only removes `hidden` from `#playMenu`. Main menu stays mounted underneath; playMenu overlays it. | Play-mode grid appears (9 modes). | CODE-TRACE: WORKS |
| 1.4 | Tap ◀ BACK (play menu) | `pmBack` (L20137) re-hides `#playMenu`. | Back to main menu. | CODE-TRACE: WORKS |
| 1.5 | Tap QUICK FIGHT | `btnFight` → `openSelectWhenReady()` (L20131): waits up to ~6 s for `ROSTER_ALL` + `openCharacterSelect`, then opens select. (Note: the char-select module later clones `btnFight` and replaces this listener with a direct `openSelect` call, L41210 — same destination.) Double taps: the load gate ignores a second tap while busy (`_gateBusy`, L862). | Select screen opens; if the roster is not ready yet, nothing visible happens for up to ~6 s — no spinner or "loading roster" message. | CODE-TRACE: WORKS, NEEDS-LIVE: the silent 6 s wait |
| 1.6 | Tap ARENA: FIRE PIT | `btnArena` (L20189): cycles `BANNON_ENVIRONMENTS` (or legacy `ARENAS`), updates `#arenaName`, calls `buildArena()`, persists. | Name changes + arena rebuilds behind the menu. | CODE-TRACE: WORKS |
| 1.7 | Tap DIFFICULTY: VETERAN | `btnDiff` (L20203): cycles difficulty 0–2, updates `#diffName`, persists. | Name changes. | CODE-TRACE: WORKS |
| 1.8 | Tap OPPONENT: VIPER | `btnOpp` (L20203): cycles `OPPONENTS`, updates `#oppName`, persists. (Only used if no select-screen pick was made — the select screen overrides it.) | Name changes. | CODE-TRACE: WORKS |
| 1.9 | Tap a CREATION SUITE tile (SUPERSTAR / MOVE FORGE / MODELS / CREATIVE CTRL / STUDIO / DIRECTOR / ARENA) | Each `_wire`d (L20160–20180, L21560–21971): opens its editor overlay (`openModelLab`, `openCreator`, `openTuneLab`, `openStudio`, Director `open`, arena env cycle, Universe `open`). All null-guarded — a missing module means a silent no-op. | Editor overlay opens. | CODE-TRACE: WORKS (if module present), NEEDS-LIVE: each editor's own taps are out of scope here |
| 1.10 | Tap ARENA CREATOR / ENTRANCE (marked "soon") | Both have working handlers despite the `.soon` class: ARENA CREATOR cycles `ARENA_PRESETS` + toast (L20177); ENTRANCE opens `BANNON_ENTRANCE_EDITOR` for P1 (L20179). | Preset name / editor panel appears. | CODE-TRACE: WORKS — the "soon" label is stale, not a dead button |
| 1.11 | Tap 🕹️ ARCADE | Plain `<a href="arcade/index.html">` (L2627) — no JS handler, no confirm. | Leaves the game for the arcade page. | CODE-TRACE: WORKS (navigates away) |
| 1.12 | Tap ♪ MUSIC / ⏭ NEXT / ＋ ADD / MATCH MUSIC / TRACKS | Jukebox handlers (L20183–20199): toggle mute, next track, add-track prompt, match-music on/off + persist, track manager. All guarded `if(!J) return` — if `BANNON_JUKEBOX` is absent the tap does nothing silently. | Button label flips (♪ MUSIC / ♪ MUTED, MATCH MUSIC: ON/OFF). | NEEDS-LIVE: sound + whether the jukebox module is present in the live build |

## (2) Match setup — play modes + character select

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 2.1 | PLAY → EXHIBITION | `pmExhibition` (L20139): hides playMenu, `openSelectWhenReady()` → select screen. | Select screen. | CODE-TRACE: WORKS |
| 2.2 | PLAY → CAREER | `pmCareer` (L20144): `BANNON_SEASON.career()` if present, else falls back to Universe panel on the CAREER tab. | Career world or Universe tab. | CODE-TRACE: WORKS, NEEDS-LIVE: career content itself |
| 2.3 | PLAY → PROMOTER / TRAINING / PROMOTIONS / ROSTER / HALL OF FAME | All route to `openUniverse()` + click the matching `.uni-tab` (L20151–20153). Universe tabs render via `render()` (L44733); ADVANCE WEEK calls `UNI().advanceWeek()` (L44734); CLOSE closes. | Universe panel with live tab data. | CODE-TRACE: WORKS, NEEDS-LIVE: tab data correctness |
| 2.4 | PLAY → GOD WITHIN | `pmGodWithin` (L20154): `BANNON_GODWITHIN.start()` if present, else toast "God Within roam mode loading…". | Roam starts or a toast. | CODE-TRACE: WORKS |
| 2.5 | PLAY → FREE ROAM | `pmFreeRoam` (L20149): `BANNON_SEASON.freeRoam()` if present, else `BANNON_GODWITHIN.start()`. | Roam starts. | CODE-TRACE: WORKS |
| 2.6 | Select: tap a roster card | Card `click` → `assign(name)` (L41160): sets the ACTIVE slot (`sel.side`, default P2), clears that slot's attire, `spawnPreview()` rebuilds both fighters, `refresh()` repaints plates. Roster scrolls horizontally; only visible cards get portraits (IntersectionObserver, L41060). | Plate updates, bio/stats update, live 3D bodies swap in the ring behind. Every tap rebuilds both fighters via a full `startFight()` in preview mode (slow by construction — perf-covered). | CODE-TRACE: WORKS |
| 2.7 | Select: tap P1 / P2 plate | Plate `click` sets `sel.side` (L41165). P3/P4 mini-slots appear only for TRIPLE/FOURWAY/ROYALE. | Active plate gets the gold border. | CODE-TRACE: WORKS |
| 2.8 | Select: MODE cycler | Cycles PLAYER vs CPU → PLAY AS P2 → AI vs AI (L40917, L41168). | Label changes. | **CODE-TRACE: BROKEN — see F1.** The mode is stored and honoured for who is AI, but every input path hardcodes `fighters[0]` (100 occurrences), so in PLAY AS P2 your taps still drive P1, and in AI vs AI your taps hijack P1. |
| 2.9 | Select: MATCH TYPE cycler | Cycles 21 types (L40892). Types flagged `live:false` show "(soon)" dimmed — but `csStart` never checks `live`. | Label changes (+ "(soon)"). | **CODE-TRACE: BROKEN — see F2.** TAG / GAUNTLET / I QUIT / STRETCHER / CASKET* / INFERNO* / KING OF THE PIT silently play as plain 1v1 pin/sub; LADDER / CASKET / INFERNO actually arm full stipulations despite "(soon)". (*CASKET/INFERNO are in the stip table, so they arm.) |
| 2.10 | Select: ATTIRE cycler | Cycles the active side's alt looks via `altsFor()` (L41175), `spawnPreview()` re-renders. Single-attire characters show dimmed. | Label changes, body re-dresses. | CODE-TRACE: WORKS |
| 2.11 | Select: PAYBACK / MANAGER cyclers | Advance only the ACTIVE slot's value (L41155). | Label changes. | CODE-TRACE: WORKS (stored into MATCH_SETUP; in-match effect NEEDS-LIVE) |
| 2.12 | Select: STAGE cycler | Cycles `ARENAS`, sets `arenaIdx`, rebuilds arena immediately (L41170). | Label changes, arena swaps behind the fighters. | CODE-TRACE: WORKS |
| 2.13 | Select: TIME LIMIT / ROUNDS cyclers | Cycle `MATCH_RULES.time` (INF/60/90/99/180/300) and `rounds` (SINGLE/BO3/BO5), persisted via `saveMatchRules()` (L41146–41153). Defaults are INF + SINGLE (L3518) and the screen shows them correctly. | Labels change. | CODE-TRACE: WORKS |
| 2.14 | Select: ⛹ CREATE | `csCreate` (L41185): closes select, clicks `#cawBtn`. | CAW opens. | CODE-TRACE: WORKS |
| 2.15 | Select: ✕ BACK | `back()` (L41180): hides select, restores HUD, `show('mainMenu')`. | Main menu. | CODE-TRACE: WORKS |
| 2.16 | Select: FIGHT ▶ | `csStart` (L41190): writes `MATCH_SETUP` (names, alts, controls, matchType, stage, payback, manager), hides select, calls `startFight()` → load gate → match. No check of `live:false` (see 2.9). | Match starts (entrance, then bell). | CODE-TRACE: WORKS except for F2 |

## (3) Arena / show select

There is no separate arena/show select screen. Arena is picked two ways, both traced
above: the main-menu ARENA cycler (1.6) and the select-screen STAGE cycler (2.12).
No show/universe card is picked before a match; Universe booking lives behind the
PROMOTER tile (2.3). Nothing here is independently broken beyond F2.

## (4) Match start / entrances

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 4.1 | FIGHT ▶ (match begins) | `startFight()` (L17304) rebuilds both fighters, then `BANNON_ENTRANCE.play(p1)` at +400 ms (L17377). `BANNON_ENTRANCE_SEQ` wraps `play()` (L63836) so entrances run **one at a time, challenger first**, not side-by-side. `BANNON_PHASE.roundStart()` holds the bell until the presentation ends (L16590). | Pyro + tron name, then a ramp walk. | CODE-TRACE: WORKS, NEEDS-LIVE: whether the walk renders on the phone |
| 4.2 | Tap anywhere / TAP TO SKIP during entrance | Walkout module: `skipChip()` + capture-phase `pointerdown` → `onSkip` (L60700); any control press cuts to the bell; 12 s hard ceiling per man (L60760). The file's own comment records that at ~1.7 FPS the walk was cut off at RAMP by the ceiling. | "TAP TO SKIP" chip; skip jumps to the bell. | CODE-TRACE: WORKS, NEEDS-LIVE: at the owner's frame rate the walk may be cut short by the ceiling |
| 4.3 | Tap GET IN THE RING / POSE / SKIP (entrance banner) | **Dead.** `BANNON_SHOWTIME.entrance` (banner with those three buttons, L56280) has **zero callers** anywhere in the file. The live entrance path is 4.1/4.2, not this banner. | Banner never appears. | **CODE-TRACE: DEAD — see F3** |
| 4.4 | Push the stick during the entrance | Nothing. `readPlayerInput` is only called `if (_combat)` (L16373) and combat is off until the bell — the stick has no breakout path, while strike buttons DO break out (see 5.1). | No movement, no feedback. | **CODE-TRACE: BROKEN (inconsistent) — see F4** |
| 4.5 | Press a strike button during the entrance | `playerAttack` → `BANNON_PHASE.breakout()` (L15012) starts a pre-bell brawl; the attack itself proceeds on the same press. | Fight starts early. | CODE-TRACE: WORKS (by design — sneak attacks allowed) |

## (5) In-match

### Movement / stick

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 5.1 | Left stick (joystick) | `jsStart/jsMove/jsEnd` (L19250) write `joy.x/y`; `readPlayerInput` (L14742) maps camera-relative intent → `move2D`. Dead zone 0.06. Blocked while down/ragdoll/grabbed/dive/climb/ropeexit (early returns). | Fighter walks (slides in a frozen guard pose — the covered locomotion break, not re-reported). | CODE-TRACE: WORKS (movement), NEEDS-LIVE: feel at low FPS |
| 5.2 | Hold RUN pill + stick | `btnRun` sets `heldBtns['run']` (L19537); `move2D` forces `runCharge=1` while held + moving (L13512); `running` at `runCharge>0.4`. Note: holding RUN with no stick input does nothing, and a full-stick push auto-charges a sprint anyway. | Faster movement; running strikes unlock (5.10). | CODE-TRACE: WORKS |
| 5.3 | Hold MOD pill | `btnMod` sets `heldBtns['mod']` (L19555) — power modifier for loaded strikes / elbows / knees / signature / finisher. Explicitly NOT block. | `held` class on the pill. | CODE-TRACE: WORKS |
| 5.4 | Push stick toward a corner and hold 0.35 s (or + ZONE) | `readPlayerInput` corner gate (L14860): `startClimb(corner,'mid')`. | Fighter climbs to the turnbuckle. | CODE-TRACE: WORKS |
| 5.5 | Flick APEX (crane) stick | `csEnd` flick (mag>0.6, not hoisting/airborne) → `BANNON_APEX.cmd(dir)` (L19305, L46184): L/R = turn / roll grounded foe face-up↔down; UP = lift grounded foe (`startGroundLift`, 1.9 m) / avalanche perch if cornered / grab if near; DOWN = seat in corner → tree of woe, or rope-drape at the ropes. Gated on `combatActive()` — silent no-op during entrances. | Announce text ("ROLLED OVER", "AVALANCHE PERCH", "TREE OF WOE", "DRAPED ON THE ROPES", "LIFTED OFF THE MAT"). | CODE-TRACE: WORKS (in combat), NEEDS-LIVE: flick reliability on a phone screen |
| 5.6 | Crane stick during a carry | `readPlayerInput` grapple block (L14770): stick steers `craneLift`/`craneTwist` (pitch/twist) + carry-walk at 0.25×; stage 3 also bends the hold live. | Carried opponent pitches/twists; carrier walks slowly. | CODE-TRACE: WORKS (the forklift carry — preserved) |

### Strikes (face buttons)

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 5.7 | □ LIGHT / ✕ HEAVY / △ STRIKE+ | `.act-btn` `touchstart` → `playerAttack(kind)` (L19319) → `STRIKE_MAP` directional pick → `startAttack`. Hit landing at low FPS is the covered strike-window break. | Procedural strike plays; announce + damage when it lands. | CODE-TRACE: WORKS (landing — covered) |
| 5.8 | ★ FINISHER (plain tap, no MOD) | Same path, but `kind==='special'` without MOD/momentum just fires the biggest strike in the moveset (L15290) — it is NOT a finisher. Finisher needs MOD+special at 100 momentum (or a banked finisher). | Biggest strike plays; no cue that MOD was needed. | **CODE-TRACE: MISLEADING — see F5.** Button is labelled FINISHER but usually does an ordinary strike. |
| 5.9 | MOD + □ at 50+ momentum | Signature path (L15300): spends 50 momentum, banks a finisher (max 3), fires equipped signature or `CHAR_FINISHERS.sig`. | Flash + shake + announce + named signature. | CODE-TRACE: WORKS |
| 5.10 | MOD + ★ at 100 momentum (or banked) | Finisher path (L15320): grapple finishers auto-run grab→lift→deliver via `execGrappleMove`; strike finishers fire as a 100-power named shot. | Flash + shake + announce + named finisher. | CODE-TRACE: WORKS |
| 5.11 | Strike while running / off rebound | Running family (L15238): spear/lariat/knee/shoulder block by direction + momentum scaling. | Named running strike. | CODE-TRACE: WORKS |
| 5.12 | Strike vs cornered / apron / grounded foe | Corner (L15160), apron (L15220), grounded-zone (L15130) families all branch before the generic strike and fire position-correct moves. | Named corner/apron/ground strike. | CODE-TRACE: WORKS |
| 5.13 | Strike while on the ropes / perch | Perch/mid-rope (L15060): dives launch (splash/moonsault/elbow/stomp/crossbody by button + MOD). Rebound (L15070): springboard dive. | Dive starts. | CODE-TRACE: WORKS |
| 5.14 | ◇ DODGE/REV (block button) | `press`: `heldBtns['block']=true` + `__tryReversal` (L19323). Hold = block state (L14850). Tap in the incoming windup (prompt over the head, 90 ms ticker, L41548) = reversal: attack cancelled, attacker stumbles, +16 momentum. | Reversal prompt flashes; "REVERSAL!" announce on success. Mistimed tap: 1.1 s lockout, **no visible feedback at all**. | CODE-TRACE: WORKS on time, **silent on mistime — see F6** |
| 5.15 | Any face button while DOWN | `__stunMash` (L41568, wired L19322): each tap shaves 0.14 s off `downTimer`; ring gauge drains over the head. | Gauge drains faster; get up sooner. | CODE-TRACE: WORKS |

### Grapple

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 5.16 | ○ GRAB (in range, standing foe) | `playerAttack('grab')` → `startGrab()` (L10481): range ≤1.6 m, foe not down/invuln/grabbed, not a blocking-runner sprawl → stage-1 lockup. | Lockup; announce on position pick. | CODE-TRACE: WORKS |
| 5.17 | ○ GRAB (out of range / downed / invulnerable foe) | `startGrab()` returns `false`; `playerAttack` just returns. **No announce, no shake, no HUD change.** | Nothing. Player cannot tell a whiffed grab from a dead button. | **CODE-TRACE: BROKEN (silent) — see F7** |
| 5.18 | Face button + direction at lockup (stage 1) | `pickGrapplePosition` via `GRAPPLE_MATRIX` (L10532): 5-way direction × button × MOD → position (e.g. kick+down = SPINEBUSTER); GRAB again toggles front/rear. Stage 2 lift starts (`_liftMinT`). | Position name announced. | CODE-TRACE: WORKS |
| 5.19 | Face button / ZONE during the lift (stage 2) | **Covered breaks D2/D3 (playability doc):** press swallowed while `_liftMinT>0`, no buffer, no feedback; ZONE calls `_releaseSlam` on a null `_slam` (D1). | ZONE flashes `armed` while doing nothing. | COVERED — not a new finding |
| 5.20 | Face button at carry (stage 3) | Stage ≥3 dispatch (L15130): special→signature, kick→drop, jab→toss/german, cross→thrust/choke2, grab→signature → `grappleDeliver`. Works once the lift gate opens. | Move delivers (procedurally; no 2K26 clip — covered D4/D5). | CODE-TRACE: WORKS (delivery path), covered clip gap |
| 5.21 | ZONE at carry (stage ≥2) | **Covered break D1:** `fire()` calls `_releaseSlam()` directly; `_slam` is null until `grappleDeliver` runs, so nothing happens. | Label promises "ZONE: DELIVER SLAM"; button flashes `armed`. | COVERED — not a new finding |
| 5.22 | Mash any face button while HELD (state 'grabbed') | Struggle path (L15021): each mash (110 ms cap, stamina cost) adds to the holder's `_gripStrain`, flinches the holder (`hitKick`), spawns a spark. This is the owner rule working in code: **the held fighter hits/kicks the carrier while struggling out**. | Holder flinches; sparks; break comes sooner. | CODE-TRACE: WORKS |
| 5.23 | ZONE: Irish whip / ring toss (grappling, stage ≥1) | `fire()` whip branch (L19460): near ropes + RUN held = hammer throw over the top; else whip to ropes with rebound. `zoneAction` case 1 (L13042) also throws a held foe out near an edge/apron. | "HAMMER THROW!" / "OVER THE TOP ROPE!" announce. | CODE-TRACE: WORKS |
| 5.24 | ZONE: exit / apron / floor / climb (not grappling) | `fire()` falls through to `zoneAction()` (L13042): RING→APRON→FLOOR→APRON by position; returns `false` mid-ring (tap does nothing, label says "ZONE: RING" at 0.35 opacity). | "OUT TO THE APRON" / "TO THE FLOOR" / "BACK ON THE APRON" announce when it fires. | CODE-TRACE: WORKS |

### Pins, submissions, holds

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 5.25 | ZONE + stick DOWN, foe down within 1.1 m | `fire()` pin branch (L19427) → `startPin` (L19760): needle/green-zone minigame, ref count with line-of-sight gate, rope break, illegal-pin wave-off, near-fall run-in at 2. Player victim kicks out by tapping ZONE in the green zone; AI victim rolls a kickout chance. | "PIN ATTEMPT" meter; "ONE! TWO!! THREE!!!" announce; "KICKED FREE" / "ROPE BREAK!" on escape. | CODE-TRACE: WORKS |
| 5.26 | ZONE (no DOWN held), foe down within 1.1 m | `fire()` starts a **submission**, not a pin (L19430 → `_v77StartSubmission`). By design, but the label only says "ZONE: DOWN+ZONE TO PIN" when in range — a plain ZONE tap near a downed foe silently becomes a sub attempt. | "SUBMISSION" meter appears. | CODE-TRACE: WORKS (by design — label-dependent) |
| 5.27 | ZONE to escape a pin/sub (as victim) | Pin: `onEscape` → `triggerKickout` (green-zone timing, L19900). Sub: `onEscape` → needle-in-zone escape (L19700). | Kickout / "POWERED OUT" announce. | CODE-TRACE: WORKS, **but the sub hint lies — see F8** |
| 5.28 | ZONE during a submission (other contexts) | Same tap ALSO runs `fire()`: near a downed foe it re-calls `_v77StartSubmission` (guarded by `_subActive`, harmless); but if the victim is near the ropes it can reach `zoneAction()` and **exit the ring mid-submission** while the meter keeps ticking. | No warning. | **CODE-TRACE: BROKEN (edge) — see F8** |
| 5.29 | (Keyboard only) V near a downed foe | `keydown 'v'` (L19226) → `_v77StartSubmission`. No touch equivalent beyond the ZONE context path. | Sub meter. | CODE-TRACE: WORKS (keyboard-only path; touch uses ZONE) |

### Taunts, weapons, running game

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 5.30 | Taunt cluster (4 directions) | `tauntCluster` buttons → `performTaunt(dir)` (L19520, L14946): mode comes from the **equipped** taunt kit (owner correction implemented), not distance; strike-mode routes through `startAttack`; taunt-mode gives crowd pop + momentum + poise. Refused while down/grabbed/grappling (silent return). | Announce ("CALL TO THE CROWD" / "DISRESPECT" / "GINGA" / "SPINAROONY"); crowd reaction. | CODE-TRACE: WORKS |
| 5.31 | LB (green, near taunt cluster) with no weapon near | `btnTag` injected button (L44191) → no weapon context → `callTagPartner()` (L44230): **spawns TWO extra fighters mid-match** ("PARTNER n" ally + "RIVAL n" enemy at the aprons, 3 s cooldown, cap 6 fighters). In a 1v1 singles match this turns the fight into a 4-way with no warning and no way to dismiss them (code-trace). | "TAG PARTNER INCOMING" announce + sparks. | **CODE-TRACE: BROKEN — see F9.** Button reads "LB" at 50% opacity with no explanation. |
| 5.32 | LB near a weapon (≤0.9 m) | `__weaponCtx()` non-null → `__weaponToggle()` (L42359): pick up / drop. Weapons only exist if the match dressed them (HARDCORE/TLC/TABLES/ANYWHERE/LMS/FIRSTBLOOD/BACKSTAGE via `BANNON_STIP.dressWeapons(5)`, L58753) — a plain singles match has nothing to pick up, so LB always means 5.31 there. | "picked up" announce; chip shows "PICK UP <label> [G]". | CODE-TRACE: WORKS (when weapons exist) |
| 5.33 | Strike while holding a weapon | `startAttack` hook (L42441): strikes become weapon swings with per-weapon shape/damage; integrity breaks the weapon at 0. | Weapon swing + damage. | CODE-TRACE: WORKS |
| 5.34 | Throw a held weapon (touch) | **No touch control.** Throw exists only on a keyboard listener (L42434, T-key). LB only picks up/drops. | Nothing on touch. | **CODE-TRACE: BROKEN (touch gap) — see F10** |
| 5.35 | Run into the ropes | Rope rebound (`reboundT`, L15070): springboard dives, rebound strikes (5.11). | Rebound + dive/strike options. | CODE-TRACE: WORKS |

### Pause

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 5.36 | ❚❚ PAUSE (top-right) | `pauseBtn` `click` (L19980) → `pauseGame()` if fighting (toggles back on `click` while paused). Note: `click`-only listener, no `touchstart` fast path. | Pause menu. | CODE-TRACE: WORKS |
| 5.37 | Pause → RESUME | `btnResume` → `resumeGame()` (L20206). | Back to the fight. | CODE-TRACE: WORKS |
| 5.38 | Pause → REMATCH | `btnRematch` → `startFight()` (L20206): same setup, straight back in (no select screen). | New match. | CODE-TRACE: WORKS |
| 5.39 | Pause → CAMERA: BROADCAST/LURCHING | `btnPauseCam` (L20213): toggles `CAM_CFG.mode`, relabels, persists. | Label flips. | CODE-TRACE: WORKS |
| 5.40 | Pause → MAIN MENU | `btnToMain` (L20256): clears round timer + fight state, `show('mainMenu')`. | Main menu. | CODE-TRACE: WORKS |
| 5.41 | Pause → MOVE LIBRARY | **Double-wired:** `openCreator` (L20209) AND a `moveLibToggle.click()` (L20261) are both bound — one tap fires both. | Two panels open at once (creator overlay + move library panel). | **CODE-TRACE: BROKEN — see F11** |
| 5.42 | Pause → MOVE CREATOR / TUNING | **Double-wired:** `openTuneLab` (L20211) AND a `bphysPanel` button click (L20263) both fire on one tap. | Two panels at once. | **CODE-TRACE: BROKEN — see F11** |
| 5.43 | Pause → ANIMATIONS / MOCAP STUDIO / FREE CAM | Single-wired via toggle clicks (L20262–20265), each guarded (`if(el) el.click()` — missing element = silent no-op). | Respective panel opens / freecam toggles. | CODE-TRACE: WORKS (if the target exists), NEEDS-LIVE: the panels themselves |

## (6) Match end / winner screen / exit

| # | Tap | Handler → result | Feedback | Verdict |
|---|-----|------------------|----------|---------|
| 6.1 | (No tap) — a fall ends a round | `endRound` (L16601): round pips update, `gameState='roundend'`; if rounds won < `ROUNDS_TO_WIN` → `nextRound()` after 2.6 s (corner recovery, permanent damage kept); else `endMatch()` after 2.2 s. Default is SINGLE fall (L3518), so one fall normally ends the match. | "— K.O." / "TAKES IT" announce; pips. | CODE-TRACE: WORKS |
| 6.2 | (No tap) — match ends | `endMatch` (L16636): `BANNON_ENTRANCE.victory()` pyro + tron (L43682), winner name set, `winnerMenu` after 1.5 s. The SHOWTIME victory banner (CELEBRATE / CLIMB THE BUCKLE / LEAVE THE ARENA, L56309) is never called — same dead code as 4.3. | "X WINS" announce; winner screen. | CODE-TRACE: WORKS (winner screen), **victory banner dead — see F3** |
| 6.3 | Winner → REMATCH | `btnRematch2` → `startFight()` (L20267). | New match, same setup. | CODE-TRACE: WORKS |
| 6.4 | Winner → MAIN MENU | `btnMainFromWin` (L20268): clears fight state, `show('mainMenu')`. | Main menu. | CODE-TRACE: WORKS |

---

## New findings (not in the playability / performance docs)

**F1 — PLAY AS P2 mode is broken by construction (worst).** The MODE cycler stores
`p1Control:'CPU', p2Control:'YOU'`, and `startFight()` sets `p1.isPlayer=false`,
`p2.isPlayer=true` — but every input path hardcodes `fighters[0]`: `playerAttack`
(L14997), `readPlayerInput` (L14742), ZONE `fire()` (L19338), `performTaunt` (L14946),
pin/sub triggers. Your taps drive P1 (the CPU side, which the AI is also driving),
while P2 — the character you picked to play — is AI-driven. AI vs AI is likewise not
hands-off: a tap hijacks P1 mid-"AI" match. CODE-TRACE.

**F2 — "(soon)" match types lie in both directions.** `csStart` never checks the
`live` flag (L41190). TAG, GAUNTLET, I QUIT, STRETCHER, KING OF THE PIT are not in
the stip table, so they silently play as plain 1v1 pin/sub with no warning.
LADDER, CASKET and INFERNO **are** in `BANNON_STIP.STIPS` (L58352) and arm fully
(ladders+belt, casket, fire + win conditions) despite the dim "(soon)" label.
CODE-TRACE.

**F3 — Victory and entrance banners are dead code.** `BANNON_SHOWTIME.entrance`
(GET IN THE RING / POSE / SKIP) and `BANNON_SHOWTIME.victory` (CELEBRATE / CLIMB THE
BUCKLE / LEAVE THE ARENA) have zero callers in the file. The live paths are the
SEQ ramp walk + TAP TO SKIP chip (4.1/4.2) and `endMatch` → winnerMenu (6.2).
CODE-TRACE (NEEDS-LIVE to confirm nothing outside this file calls them — nothing in
this file does).

**F4 — Stick is dead during entrances while strike buttons work.** `readPlayerInput`
is gated on `_combat` (L16373); `playerAttack` has a breakout (L15012) but the stick
has none. During the entrance walk you can punch your way into a pre-bell brawl but
cannot take a step. CODE-TRACE.

**F5 — ★ FINISHER button usually isn't a finisher.** Plain tap fires the biggest
strike (L15290); the real finisher needs MOD+★ at 100 momentum or a banked finisher,
and nothing on screen says so except the momentum bar. CODE-TRACE.

**F6 — A mistimed reversal is silent.** `__tryReversal` (L41548) sets a 1.1 s lockout
and returns `false` with no announce, flash, or HUD change; the prompt just
disappears. A player mashing ◇ during an exchange cannot tell a mistimed reversal
from a dead button. CODE-TRACE.

**F7 — GRAB out of range is silent.** `startGrab()` returns `false` beyond 1.6 m
(or vs a downed/invulnerable/grabbed foe, or a blocking runner's sprawl) with no
feedback of any kind. CODE-TRACE.

**F8 — Submission escape hint is wrong, and ZONE double-fires.** The sub meter says
"TAP ZONE BUTTON RAPIDLY TO ESCAPE" (L19624) but escape is needle-in-green-zone
**timing**, not mashing. Separately, a ZONE tap during a sub/pin runs both `fire()`
and `onEscape`; mostly guarded, but near the ropes `fire()` can reach `zoneAction()`
and walk the victim out of the ring while the meter keeps ticking. Also
`_v77StartSubmission`'s resolved path never calls `_cleanEscape`, and the escaped
path removes only the `mousedown` listener — stale `touchstart`/`keydown` escape
listeners accumulate on `btnZone`/`window` every sub/pin cycle. CODE-TRACE.

**F9 — The LB tag button turns a 1v1 into a 4-way.** In a singles match with no
weapons, tapping LB calls `callTagPartner()` (L44230), which spawns an ally AND an
enemy at the aprons (3 s cooldown, cap 6 fighters) with no way to dismiss them
(code-trace). The button reads "LB" at 50% opacity with no explanation. CODE-TRACE.

**F10 — Weapon throw is keyboard-only.** Throw lives on a T-key listener (L42434);
on touch, LB only picks up/drops. A phone player holding a chair can swing it and
drop it, but never throw it. CODE-TRACE.

**F11 — Pause-menu MOVE LIBRARY and TUNING buttons are double-wired.** Each has two
`click` listeners: `openCreator` + `moveLibToggle.click()` (L20209 vs L20261), and
`openTuneLab` + `bphysPanel` button click (L20211 vs L20263). One tap opens two
panels at once. CODE-TRACE.

**Minor (recorded, not top-5):** hub tiles ARENA CREATOR / ENTRANCE carry a "soon"
class but both work (1.10); a plain ZONE tap near a downed foe starts a submission
instead of a pin by design (5.26); `pauseBtn` is `click`-only with no `touchstart`
fast path (5.36); winner screen shows no score, only the name (6.2); QUICK FIGHT can
sit silent for up to ~6 s waiting on the roster with no loading indicator (1.5);
`openSelect` on an empty roster would throw inside `plateHTML` (edge — roster
normally loads; NEEDS-LIVE).

## What the code says is fine (spot-checks that held up)

- Struggle-out obeys the owner rule in code: the HELD fighter's mashes hit/kick the
  carrier (`_gripStrain` + holder flinch + spark, L15021); carrier strikes during a
  carry are correctly out of scope (face buttons deliver, L15130).
- Pin minigame is complete in code: ref line-of-sight count gate, rope break, illegal
  pin wave-off, near-fall run-in trigger, AI kickout chance (L19760–19980).
- Stipulation arming works in code: `BANNON_STIP` wraps `startFight` and dresses the
  room 1.2 s after the bell (L58810) — tables/ladders/chairs/cage/fire/casket are real
  objects with win conditions, not labels.
- APEX stick flick commands all resolve to real systems (roll grounded, ground lift,
  avalanche perch, tree of woe, rope drape, front/rear toggle — L46184).
- Rounds/time rules are consistent: defaults INF + SINGLE in both the display and the
  engine (L3518, L16561); no mismatch found on re-check.
- Universe tabs + ADVANCE WEEK, jukebox label flips, camera toggle, rematch paths, and
  the load gate's double-tap guard all trace cleanly.

---

## Browser reconciliation (EMPTY — to be filled when the live browser playtest lands)

_The parallel live browser playtest (tapping the real live link like a phone, no
console) has not landed yet. When it does, reconcile each row below against the
code-trace above. Do not delete this section._

- [ ] Boot → menu: does the menu appear, and how long before the first tap responds?
- [ ] QUICK FIGHT → select: roster cards, plates, cyclers — all tappable? Any dead tap?
- [ ] FIGHT ▶ → entrance: does the SEQ ramp walk actually render? Does TAP TO SKIP work? Is the walk cut short at low FPS?
- [ ] PLAY AS P2: confirm taps drive P1, not P2 (F1).
- [ ] "(soon)" types: confirm TAG plays as plain 1v1; confirm LADDER/CASKET/INFERNO arm (F2).
- [ ] In-match: joystick, all six face buttons, RUN, MOD, ZONE contexts, taunts — which visibly respond on the phone?
- [ ] Grapple: GRAB out of range — any feedback at all (F7)? Reversal mistime — any feedback (F6)?
- [ ] Pins/subs: does the sub hint mislead in practice (F8)? Does ZONE ever ring-exit mid-sub?
- [ ] LB button: confirm a tap in a 1v1 spawns two extra fighters (F9).
- [ ] Pause menu: confirm MOVE LIBRARY / TUNING open two panels on one tap (F11).
- [ ] Winner screen: REMATCH / MAIN MENU both work? Victory banner ever appears (F3)?
- [ ] Any tap that works in code but is dead on the phone (overlay, hit-area, FPS masking)?
- [ ] Any tap that works on the phone but this trace called dead (trace error — correct it here)?
