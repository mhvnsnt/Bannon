# Bannon — MATCH NEVER STARTS: entrance → fight gate trace

Date: 2026-11-23. Engine traced: `~/workspace/bannon-audit-live/BANNON_v150.live.html`
(83,977 lines, 5,614,597 B — the file served at the live link).
Method: static trace of the live file only. No console, no live run, no headless
repro was possible from this lane (no browser in this sandbox) — the proof steps
in §7 are written so the parent's browser lane can settle the ranking in one run.

Browser evidence being explained (2026-11-23, 8:32–8:43 EST, live link,
desktop viewport, tapping only): entrance auto-finished within seconds; in the
ring every face button registered a tap but no strike ever landed, no grapple
ever started, nothing was ever lifted or delivered; both wrestlers stayed
separated, floating above the mat in frozen mid-air jump/strut poses; Bannon
drifted slowly after a joystick drag but never stood, walked, or landed; health
bars stayed full; timer stayed "ROUND 1 0:0 ∞" for 5+ minutes plus a 15 s idle
wait; zone label cycled (RING / IRISH WHIP / TOSS / EXIT RING / CORNER CLIMB);
grapple hints ("CRANE STICK = REPOSITION · MOD = CHANGE HOLD · ZONE = DELIVER"
 / "SPINEBUSTER") stayed on screen with no grapple; FINISHER READY visible.
Repeated with QUICK FIGHT → FIGHT (8:41–8:42): same result. The owner on his
phone could at least START a grapple; here nothing starts at all.

Line numbers are live-file lines unless noted.

---

## Verdict up front

**The timer is a red herring; the bell is the crime scene.** The "0:0 ∞"
timer proves `startRound()` RAN — it does not prove the bell rang, and with
the default NO LIMIT it can never tick (see §3). The match is stranded
**between `startRound()` and the bell**: `gameState` is `'fight'` (the HUD
proves it), but `BANNON_PHASE` is holding combat off and never releases it —
or was reset into a state where it can never release it. Every input path
that matters is gated on that one phase flag, and the one escape hatch the
design provides (a strike button breaking out into a pre-bell brawl) is
itself gated on the same phase object, so when the phase is in its dead
state there is no way in from the controls at all.

Ranked causes (§7): **(1)** bell held by `BANNON_PHASE` in a never-ringing
state — either the poll's `running` branch (the only branch with no ceiling)
waiting on a stuck entrance sequence, or the phase reset to IDLE while
`gameState` stayed `'fight'`; **(2)** fighters stuck in a blocking state /
`Fighter.update` throwing every frame (silently caught); **(3)** the frozen
floating look is the GLB native-pose hold + missed foot-snap — the visual
mechanism, downstream of the bell strand, not the gate itself; **(4)**
distance-only failure (4.4 m spawn separation + silent out-of-range GRAB),
a contributor at most, not a 5-minute freeze.

---

## 1. The full gate trace: startFight → bell → combat

### 1.1 `csStart` → `startFight()` (the tap)

- Select-screen FIGHT ▶: `csStart` (L41190) writes `MATCH_SETUP`, hides the
  select screen, calls `startFight()`. No `live:false` check (known F2, not
  this bug). QUICK FIGHT → FIGHT goes through the same call.
- `window.startFight` is **not** the base function. It is a chain of
  wrappers, installed in file order:
  1. **Load gate** (L620–1062, `BANNON_PLAYABILITY`): poller installs the
     wrapper the moment base `startFight` exists (L1062, 250 ms poll,
     400 attempts). The wrapper calls `gateStartFight()` unless
     `shouldGate()` is false (preview build, editor states, sync callers
     `bindEditTarget`/`startBookedMatch` — L840–860).
  2. **Multi-man spawn** (L41244–41276): wraps whatever `window.startFight`
     is at that point; calls the original, then spawns entrants 3+ for
     TRIPLE/FOURWAY/ROYALE.
  3. **WALKOUT arm** (L60773–60814): wraps `startFight`; after the original
     returns it schedules `run(null)` at +500 ms unless the SEQ director
     is running.
  4. Later wrappers (jukebox L42829, voice L43189, story L43353, pad-reset
     L44904, cage L46288, flow/spot/run-in resets L50007–50664, STIP
     L58810) each wrap the previous `window.startFight` and call through.
- **The gate can delay the real start, but it cannot strand it silently.**
  `gateStartFight()` (L862–1010): if no fighters exist it builds a preview
  pair first (L866–878, `__PREVIEW_BUILD`, `gameState` restored after);
  then it polls every 250 ms for `allSettled()` (models bound / failed /
  deliberately procedural). Settled + failed → failure UI with
  retry / placeholder / back (L968–975, and L985–994 on entry). Settled +
  clean → `proceedToFight()` (L1011–1024), which re-enters
  `window.startFight()` with `_passThrough` so the chain drops through to
  the base function. Timeout is 120 s (`GATE_TIMEOUT_MS`, L636), after
  which the failure UI appears — there is no infinite silent wait in the
  gate itself. **The browser got into the ring within seconds, so the gate
  proceeded.** Note the gate calls the base function **twice** per FIGHT
  tap in the cold path (once as a preview build to create the GLB requests,
  once for real via `proceedToFight`) — each real call re-arms the phase
  (see 1.4). Harmless once; it would only matter if something called
  `startFight` repeatedly, and no repeating caller exists in the file
  (checked: every other `startFight()` call site — L17414, L17469, L45488,
  L47171, L52790, L56622, L57114, L67889, L77482 — is a one-shot user flow:
  CAW mannequin, God Within start, booked match, Universe play, career
  entry, postMessage client, show runner).

### 1.2 Base `startFight()` (L17304–17388)

- Rebuilds both fighters (`new Fighter`, L17338–17339). Constructor
  (L4129–4130): P1 at `x=-2.2`, P2 at `x=+2.2`, `z=0`, `state='idle'`,
  `zone='RING'`, `zoneY=0`. **Fighters spawn in the ring, 4.4 m apart,
  already standing.** Any "entrance" is therefore purely presentational:
  the walk moves them out to the stage and back; if the walk never runs,
  they are still in the ring at spawn.
- `applyCharModels` / `applyChosenModels` / `applyForgeMorphs` /
  `dressFighter` (L17354–17360). Procedural tube hidden while a GLB is
  pending (L17364–17366).
- Entrance (L17376–17378): `if (!window.__PREVIEW_BUILD)` →
  `setTimeout(()=>{ if(!window.__PREVIEW_BUILD)
  window.BANNON_ENTRANCE.play(p1); }, 400)`. Note: only P1 is passed; the
  sequencer (1.3) ignores the argument and walks both men itself.
- `gameState='fight'` (L17381), `hideAll()` (L17382).
- `if (!window.__PREVIEW_BUILD) startRound();` (L17387). **The round
  starts synchronously inside `startFight`.** There is no separate
  "match started" event.

### 1.3 `BANNON_ENTRANCE.play` → `BANNON_ENTRANCE_SEQ.play` (the director)

- `BANNON_ENTRANCE.play(fighter)` (L43671–43681) is pyro + tron only:
  FX window 6.5 s, `runTimeline` if the character has a saved entrance
  timeline, else `BANNON_TRON.entrance` + `stagePyro` × 2. It moves no
  fighter.
- The SEQ IIFE (L63607–63864) **replaces** `BANNON_ENTRANCE.play` with a
  wrapper (`arm()`, L63836–63852): a real (non-preview) call runs
  `SEQ.play(null)` instead; the original is only a fallback on exception.
  `arm()` retries for up to ~48 s (400 × 120 ms) if the entrance object
  is not ready yet, so the wrap is effectively guaranteed on a loaded page.
- `SEQ.play(order)` (L63785–63835):
  - Guards: `if (running) return false` (never stack sequences);
    `if (__PREVIEW_BUILD) return false`; `if (window.ENTRANCES === false)
    return false` (nothing in the file ever sets `window.ENTRANCES`, so
    this is normally off); needs ≥1 fighter.
  - Order: challenger first, headliner last — `F.slice().reverse()`, so
    P2 walks first, P1 last. `running=true; ST.running=true`.
  - Shows the `SKIP ENTRANCES` chip (`skipAllChip`, L63814–63826; click
    sets `window.__SEQ_SKIP_ALL=true` and calls `WALKOUT.skip()`).
  - For each man in order: men still to come are **held behind the
    curtain** (`hold(o, true)`, L63765–63780: parked at `z = stageZ()-2.5`,
    `zone='FLOOR'`, `zoneY=-0.85`, `_entering=true`, procedural segs +
    model hidden); the walking man is released (`hold(f, false)`,
    restoring his saved position/zone/`_entering` and seg visibility);
    then `await walkOne(f)`.
  - `finally`: release all holds, `restoreLights()`, `dropChip()`
    (removes the SKIP chip), `__SEQ_SKIP_ALL=false`,
    `running=false; ST.running=false`, `announce('RING THE BELL')`.
- `walkOne(f)` (L63733–63759): returns a Promise.
  - `cue(f, kitFor(...))` — titantron / pyro / smoke / lighting.
    **This call is OUTSIDE any try/catch.** If `cue()` throws, the
    Promise executor throws and the promise rejects; `SEQ.play`'s
    `await` then throws, but the `finally` still runs, so `running` is
    still cleared. A `cue()` throw ends the sequence early, it does not
    strand `running=true`.
  - If no `BANNON_WALKOUT.run`: resolves `'nowalkout'` after 1,200 ms.
  - Otherwise sets `f.__onDone = end`, `f.__seqQuiet = true`, calls
    `W.run(f)`, then clears `__onDone`/`__seqQuiet` (run captures
    `__onDone` synchronously into `active.onDone`, so clearing after
    the call is safe).
  - If `W.run(f)` refused (another walk holds the single `active` slot)
    so `f._entering` is false: resolves `'norun'` immediately.
  - Belt: 15,000 ms timeout that calls `end('timeout')`
    unconditionally — a walk can delay the sequence by at most 15 s per
    man, and only skips the man still walking
    (`if (!done && f._entering && W.active && W.active()) W.skip()`).
- **What actually walks a fighter** is `BANNON_WALKOUT` (L60469–60847),
  not the dead `startEntrance`/`updateEntrance` state machine (L45379–
  45407, zero callers — confirmed dead, see code-audit #14) and not the
  `BANNON_SHOWTIME.entrance` banner (L56280, zero callers — confirmed
  dead, phone-playtest F3).
  - `run(who, opts)` (L60719–60752): refuses if
    `window.BANNON_ENTRANCE === false`, if `CURRENT_ENV !== 'ARENA'`,
    or if a walk is already `active`. With a `who` it walks that one man
    in the centre lane (`begin(f, 0)`); with no `who` it walks
    `fighters.slice(0, 1)` — **P1 only**. `ST.runs++`,
    `active = { fs:F, t:0 }`, `active.onDone = who.__onDone`,
    `active.quiet` when `__seqQuiet`. Shows the `TAP TO SKIP` chip and
    registers a **capture-phase `pointerdown` listener** (`onSkip`,
    L60700) — **any tap anywhere skips the walk**. Hard ceiling:
    `setTimeout(()=>{ if (active && active === _tok)
    finish('timeout'); }, 12000)`.
  - `begin(f, lane)` (L60599–60618): `_entering=true`,
    `_entryPhase='STAGE'`, `_entryT=0`, composition rolled once per
    wrestler, `x = lane*0.9`, `z = stageZ()` (`-(ARENA_HALF_Z+8.5)`,
    ≈ −10.7 m), `zone='FLOOR'`, `zoneY=-0.85`, `state='walk'`.
  - `step(f, dt)` (L60622–60668), driven by WALKOUT's own rAF loop
    `tick()` (L60754–60770, dt clamped to 0.25 s):
    STAGE (0.9 s, `state='idle'`, INTRO then STAGE segment clip via
    `playSeg`) → RAMP (`z += 3.4*dt`, `state='walk'`, RAMP gait clip
    `playSeg` with phase `k=(z-stageZ)/(edge-stageZ)`) → APRON (waits
    for the eased `_smoothZoneY` to land within 0.05 of 0 before walking
    in, L60647–60652) → RING (walks to `homeSpot(f)`: P1 `(−1.5, 0)`,
    P2 `(+1.5, 0)`, L60566–60571; arrival returns `true`).
    `playSeg` (L60590–60597) applies a segment clip through
    `studioApplyClipPose` **only if the clip is resident in
    `STUDIO.clips`** — otherwise a silent no-op.
  - `finish(why)` (L60682–60697): `active=null`, `release()` each
    fighter (`_entering=false`, `_entryPhase=null`, `zone='RING'`,
    `x/z = homeSpot`, `state='idle'`, L60671–60680), calls
    `active.onDone`, removes the skip listener + chip. "RING THE BELL"
    is announced only if not `quiet` (SEQ walks are quiet; the SEQ
    announces once at the end).
  - **Timing on a fast machine:** STAGE 0.9 s + RAMP ≈ 8 m / 3.4 m/s ≈
    2.4 s + APRON ≈ 0.5 s + RING ≈ 1 s ≈ **5 s per man, ~10 s for both**.
    The 12 s per-walk ceiling and the 15 s SEQ belt are ample on a fast
    machine. **The 12 s ceiling cannot fire early on a fast machine.**
    It bites only on slow machines: `tick()` clamps dt to 0.25 s, so
    below ~4 fps the walk advances slower than wall clock, and the
    ceiling cuts the entrance off part-way — measured in the file's own
    comment at ~1.7 fps, cut off at RAMP (L60757–60762). The desktop
    browser test was smooth, so this is not the desktop strand.
  - **Race worth recording:** the WALKOUT arm fires `run(null)` at
    +500 ms after every `startFight`; the SEQ director starts at +400 ms
    via `ENTRANCE.play`. If the SEQ wrap ever failed to install, the
    arm's `run(null)` would walk **P1 only** and P2 would never leave
    spawn — but the phase would still ring (P2 spawns in-ring, so
    `ringReady()` is true). This race can produce a half-entrance, not a
    never-start.

### 1.4 `startRound()` → `BANNON_PHASE.roundStart()` (the bell hold)

- `startRound()` (L16561–16596):
  - Sets `ROUNDS_TO_WIN` from `MATCH_RULES.rounds` (default SINGLE → 1),
    `roundTimer` = 180 for IRONMAN, else `Infinity` for the default
    NO LIMIT, else the chosen seconds (L16567–16568).
  - Writes the timer element: `textContent = (roundTimer===Infinity) ?
    '∞' : roundTimer` (L16569). **This is the "∞" the browser saw.**
  - `updateRoundPips()` (L16570) — writes `#roundNum` as
    `currentRound + pips`, e.g. `1   ○○ : ○○` (the "0:0" the browser
    read is the two empty pip groups).
  - If finite, creates the 1 s countdown interval (L16572–16585): each
    tick returns unless `gameState==='fight'`, returns unless
    `window.__officialMatch !== false`, then decrements. **With the
    default NO LIMIT no interval is created at all** (L16586).
  - **The bell hold:** `var _held = false; try{ if (window.BANNON_PHASE
    && window.BANNON_PHASE.roundStart) _held =
    !!window.BANNON_PHASE.roundStart(currentRound); }catch(e){ _held =
    false; }` (L16592–16593). `if (!_held) announce('FIGHT', 'ROUND
    '+currentRound)` (L16594–16595). So for round 1 the "FIGHT"
    announcement is **withheld** whenever the phase module exists — the
    bell is the phase's job, not `startRound`'s.
- `BANNON_PHASE.roundStart(round)` (L66132–66144, defined in the IIFE
  L66020–66209, exposed at L66188):
  - Round > 1: sets `S.match='ACTIVE'; S.pres='MATCH';
    S.combat='OFFICIAL'`, returns `false` (announce immediately).
  - Round 1: `t0=now(); sawEntrance=false; presEnd=0; held=round;
    breakouts=0; S.match='ACTIVE'; S.pres='ENTRANCE'; S.combat='NONE'`,
    returns `true` — **"we own the announcement until the bell"**.
  - Constants (L66060–66062): `ARM_MS = 3000` (no entrance started by
    now → no entrance to wait for), `CEIL_MS = 60000` (a bell that never
    rings is unrecoverable), `ANN_MS = 1500` (announcer beat between
    presentation and bell).
- The phase poll (L66147–66186, `setInterval(..., 100)`):
  1. `gs()` reads `gameState` through `new Function('return typeof
     gameState!=="undefined"?gameState:null')()` (L66079). Verified in
     Node that a `new Function` body **can** see a top-level `let`
     (`let gameState='fight'; new Function('return gameState')()` →
     `'fight'`), and there is exactly one `gameState` declaration in
     the file (L3522, `let gameState='menu'`). The read is sound.
  2. **Reset branch:** `if (S.match === 'ACTIVE' && g !== 'fight' &&
     g !== 'pause')` → if `g` is `'winner'`/`'roundend'`,
     `S.match='FINISHED'; S.combat='POST_MATCH'`; otherwise
     `S.match='IDLE'; S.pres='NONE'; S.combat='NONE'`; `held=null`.
     **This is the only way the phase disarms itself mid-match, and it
     is self-sustaining: once `S.match` is `'IDLE'`, every later tick
     exits at step 4 and nothing ever re-arms it except another
     `roundStart()` call.**
  3. Pause/resume: `OFFICIAL` + `'pause'` → `'PAUSED'`;
     `'PAUSED'` + `'fight'` → `'OFFICIAL'`.
  4. `if (S.combat === 'OFFICIAL' || S.combat === 'PAUSED' ||
     S.match !== 'ACTIVE') return;` — the poll does nothing further
     while the phase is idle or the match is official.
  5. `running = seqRunning()` (`BANNON_ENTRANCE_SEQ.stats().running`,
     try/catch → `false`). If running, `sawEntrance = true`.
  6. **Pre-bell brawl branch** (`S.combat === 'PRE_BELL'`): when both
     men are in the ring (`ringReady()`, L66100–66107: both non-interferer
     fighters within `ARENA_HALF+0.25` / `ARENA_HALF_Z+0.25`,
     `y > -0.4`), wait `ANN_MS`, then `ring('ring ready after pre-bell
     brawl')`. Ceiling: `if (t0 && now()-t0 >= CEIL_MS)
     ring('ceiling')`.
  7. **`if (running){ presEnd = 0; return; }` — a normal entrance is
     on screen: wait. THIS BRANCH HAS NO CEILING.** It is the only
     branch in the poll without one. If `seqRunning()` stays `true`
     forever, the bell never rings, no matter how long the match sits.
  8. `if (sawEntrance)`: on first tick after the sequence ends set
     `presEnd`, `S.pres='ANNOUNCEMENT'`; after `ANN_MS`, `ring()` if
     `ringReady()` **or** the 60 s ceiling has passed.
  9. `if (t0 && now()-t0 >= ARM_MS) ring('no entrance started')` —
     3 s after `roundStart`, if no entrance ever started.
  10. `catch(e){ try{ ring('poll error'); }catch(_){} }` — an exception
      in the poll itself rings the bell rather than stranding it.
- `ring(why)` (L66110–66122): no-op if already `'OFFICIAL'`; sets
  `S.pres='MATCH'; S.combat='OFFICIAL'; bellAt=now()`; announces
  `'FIGHT', 'ROUND '+held` if a round was held; dispatches
  `bannon:bell`. **This is the only transition that makes
  `officialMatch()` true.**
- `breakout(reason)` (L66125–66140): the entrance-interruption door.
  Returns `false` if `S.combat==='OFFICIAL'` (already fighting) or if
  **`S.match !== 'ACTIVE'`**; returns `true` if already `'PRE_BELL'`;
  otherwise sets `S.combat='PRE_BELL'; S.pres='CONFRONTATION'`,
  skips the walkout, sets `__SEQ_SKIP_ALL=true`. The clock and rules
  stay off until the bell; only the bodies go live.

### 1.5 The bell → combat → timer

- The game loop computes combat once per frame (L16319–16343):
  `_fight = (gameState==='fight')`; `_combat = _fight` and
  `_official = _fight` by default; if `BANNON_PHASE` exists,
  `_combat = !!BANNON_PHASE.combatActive()`,
  `_official = !!BANNON_PHASE.officialMatch()`;
  `window.__combatLive = _combat; window.__officialMatch = _official`.
  **Failsafe by construction** (file comment L16335–16338): with
  `BANNON_PHASE` absent, erroring, or never armed, `_combat` stays
  `_fight` — the old behaviour. **The failsafe only covers a missing
  phase module. A present-but-never-ringing phase is NOT covered:
  `combatActive()` returns `false` and `_combat` is `false` for as
  long as `S.combat` stays `'NONE'`.**
- `combatActive()` (L66190): `S.combat === 'PRE_BELL' ||
  S.combat === 'OFFICIAL'`. `officialMatch()` (L66193): only
  `'OFFICIAL'`.
- In the loop (L16369–16376): `if (_combat) readPlayerInput(dt)` and
  `if (_combat && f && !f.isPlayer && f.updateAI)` — **the stick and
  the AI are both gated on `_combat`, and on nothing else.** Physics,
  ropes, camera, and the walkout itself run on `_live`/`_fight` and are
  untouched by the bell.
- `for (const f of fighters) f.update(sdt)` runs whenever `_fight`
  (L16410), regardless of `_combat` — poses and zone tracking keep
  running pre-bell; only input and AI are held.
- The round timer interval (finite limits only) ticks only when
  `gameState==='fight'` **and** `window.__officialMatch !== false`
  (L16573–16579). With NO LIMIT there is no interval at all (§3).

### 1.6 What strands where — per step

| Step | Waits on | Can never fire if | Player sees |
|---|---|---|---|
| Gate (`gateStartFight`) | GLB models settling (250 ms poll, 120 s timeout) | Models never settle **and** the failure UI is never answered — but the UI appears at 120 s and the browser was in-ring in seconds | Loading screen, not the ring |
| Base `startFight` | Nothing (synchronous) | A wrapper throws before reaching base — every wrapper is try/catch-guarded and the gate's `proceedToFight` falls back to `_origStartFight` on error (L1020–1023) | Menu / select screen, no HUD |
| `ENTRANCE.play` +400 ms | Nothing | SEQ wrap missing → original pyro/tron only, no walk — but the phase still rings at ARM 3 s | Pyro + tron, fighters standing at spawn |
| SEQ `walkOne` per man | WALKOUT `run`/`finish`, 15 s belt per man | `cue()` throws → sequence ends early (finally still clears `running`); `W.run` refuses → `'norun'`; walk stalls → 12 s walkout ceiling / 15 s SEQ belt | SKIP chip vanishes; walk cut short |
| PHASE poll, `running` branch | `seqRunning()` going false | **`ST.running` stuck true — the only poll branch with no ceiling** (§7, cause 1a) | Entrance chip gone or still up; no bell, ever |
| PHASE poll, reset branch | `gameState` staying `'fight'`/`'pause'` | **Any poll tick with `gameState` ≠ `'fight'`/`'pause'` while `S.match==='ACTIVE'` resets the phase to IDLE — self-sustaining, no re-arm** (§7, cause 1) | Everything below, indefinitely |
| `ring()` | Poll reaching it | Poll dead (interval never registered — would also leave `BANNON_PHASE` undefined, and then the failsafe makes combat live, so this cannot produce the freeze) | — |
| `_combat` true | `S.combat` = `PRE_BELL`/`OFFICIAL` | Phase stuck at `'NONE'` | Stick dead, AI dead, strikes die at the breakout gate (§4) |

---

## 2. The frozen floating poses

### 2.1 What sets height, and what clears it

- Canonical height (procedural root): `Fighter.updateProcedural`
  (L5368): `root.position.set(this.x, RING.floorY + (this.zoneY||0),
  this.z)`; if `airLift`, `root.position.y = RING.floorY + zoneY +
  airLift` (L5377). `zoneY`: RING 0, APRON 0, FLOOR −0.85 (L4168,
  L10293–10309).
- `airLift` is a position, not a velocity. It is set by dives/climbs
  (L12122: 0.75–0.95 launch; L12166: 1.85; L12160: climb lerp), by
  the attack hop (L6413: `sin(p·π)·0.3`), by lifts (L32172–32211), and
  cleared to 0 on landing/getup/reset (L6620, L12081, L12132, L10459).
  It is **not** set by the constructor and **not** set by the entrance
  walk (`begin`/`step` never touch `airLift`). An entrance cannot leave
  `airLift` stuck: nothing in the walk writes it.
- `_smoothZoneY` (L34439–34448, wrapper around `updateProcedural`):
  lerps toward `zoneY` at 6–8/s and adds only the delta
  (`_smoothZoneY − zoneY`) to `root.position.y`. During the ramp walk
  it chases −0.85 and settles in ~0.2 s. It can float a body by at most
  0.85 m and only transiently — it cannot float a fighter for 5 minutes
  in the ring, where target and smoothed value are both 0.
- **The visible body is usually not the procedural root.** For a bound
  GLB, `updateFighterModel(f)` (L18820–18876) positions the model:
  `m.position.set(root.x, _modelY, root.z)` where `_modelY =
  (m.userData.yBase||0) + TUNE.modelYOffset` (L18827, `modelYOffset`
  defaults to 0, L3414) plus a pelvis-follow term **only** while a clip
  is driving, ragdoll, grabbed, down, getup, or falling (L18828).
  In a calm state the model sits at a **fixed** `_modelY` — it does not
  follow the rig's pelvis at all.

### 2.2 What freezes the pose

- **The GLB native-pose hold** (`updateFighterModel`, L18848–18876):
  for a skinned GLB in a "calm" state (`!_clipDriving &&
  !_locomoting` and state not in attack/grab/grabbed/deliver/hurt/
  stumble/down/getup/dive/falling), `GLB_NATIVE_POSE` (default ON)
  **skips the retarget entirely and leaves the model in its own bind
  pose**. `_locomoting` requires `|wantMove|>0.05`, ground speed
  `>0.12`, `running`, or state `'running'` (L18847–18849) — and
  `wantMove` is only ever written by `readPlayerInput`/`move2D`, i.e.
  only when `_combat` is true. **Pre-bell, a GLB fighter is calm
  forever: bind pose forever, no idle sway, no walk cycle, no
  reaction.** That is a frozen pose by design, and it is the only
  mechanism in the file that can hold a pose unchanged for 5+ minutes.
- **The foot-snap that should ground the model** (L18860–18875):
  while in native pose it finds the lowest foot bone and shifts
  `m.position.y` so the boot sits at `floorY + sole (0.10)`. It runs
  only if `boneByName` finds a bone whose name contains `leftfoot` /
  `rightfoot` / `lefttoe` / `righttoe` (or `j_foot_l` / `j_foot_r` /
  `j_toe_l` / `j_toe_r` for 2K rigs). **If the lookup fails, `mfy`
  stays `1e9`, no correction is applied, and the model floats
  permanently at `_modelY = yBase`.** The file's own note (L18833)
  says a 2K bind is a T-pose, not a stance — the bind pose the tester
  called a "jump/strut" pose is whatever the Bannon/Viper GLBs were
  authored with; that is checkable only against the GLB (see §7 proof).
- **A stuck entrance clip pose cannot persist.** `studioApplyClipPose`
  stamps `_clipDriveAt` (L21256); every consumer treats a clip as
  driving only while `performance.now() - _clipDriveAt < 120` ms
  (L5384, L5502, L5680, L18828). `playSeg` is called only from
  `WALKOUT.step()` while a walk is active. The moment the walk stops,
  clip authority expires 120 ms later and `poseGuard` resumes. A
  frozen mid-strut clip pose therefore proves the walk is **still
  stepping with a frozen phase `k`** (RAMP `k` stalls only if `f.z`
  stalls, e.g. the APRON `_climbing` hold at L60647–60652 — but the
  APRON phase calls no `playSeg`, so that cannot freeze a RAMP clip)
  — or, far more likely, the pose the tester saw was never a clip pose
  at all: it was the GLB bind pose under the native-pose hold.
- `startEntrance` / `updateEntrance` (L45379–45407) is dead code
  (zero callers, confirmed — code-audit #14). It sets `z=-500` in the
  old unit system and cannot strand anything. The live walk is
  WALKOUT + SEQ only.
- **"Bannon drifted slowly after a joystick drag":** the joystick
  handlers (`jsStart`/`jsMove`/`jsEnd`, L19250–19272) only write
  `joy.x`/`joy.y`. Nothing moves a fighter from the joystick except
  `readPlayerInput` → `move2D` (1.35 m/s walk, ×1.8 running, L13512–
  13522), which is gated on `_combat`. **With the bell held, a joystick
  drag cannot move the fighter at all.** The slow drift the tester saw
  is therefore *not* stick movement. Candidates inside the file:
  knockback-velocity decay in `Fighter.update` (L5081–5090, `vx`/`vz`
  with `KNOCK_FRIC` decay — needs a prior velocity), the body-separation
  resolver (L16388–16409, only for pairs <0.46 m apart — the pair is
  4.4 m apart, so no), BPHYS stepping (runs on `_live`, L16351–16355),
  or a walkout `step()` still advancing a stale fighter object. The
  drift is a secondary symptom; the discriminator is `f.x`/`f.z` over
  time against `joy.active` (§7).

---

## 3. The timer at 0:0 ∞ for 5+ minutes

- **Confirmed: the round timer only ticks when `gameState==='fight'`.**
  The finite-limit interval (L16572–16585) returns unless
  `gameState==='fight'` and returns unless
  `window.__officialMatch !== false`. It is created only inside
  `startRound()` and only when the limit is finite.
- **Default time limit is NO LIMIT, and ∞ is correct by design.**
  `startRound()` L16567–16569: `roundTimer = Infinity` for the default
  (`MATCH_RULES.time` null/`'INF'`, defaults at L3518), writes `'∞'`
  to `#timer`, creates **no interval**. The timer element can never
  change for the whole match. `updateRoundPips()` writes `#roundNum`
  as `1   ○○ : ○○` — the "0:0" in the browser report is the two empty
  pip groups (no falls won), not a clock.
- **What the timer actually proves:** the browser's "ROUND 1 0:0 ∞"
  proves `startRound()` **ran** — `'∞'` is written only there (L16569)
  (or by the reload-restore path, L20075). It proves the match got as
  far as `startRound()`. It proves nothing about the bell: the bell is
  a phase event, the timer is a `startRound` event, and with NO LIMIT
  there is no ticking clock to "never start". **The failure is not
  "the clock never started" — it is "the bell never rang".** The
  observable that *does* prove the bell never rang is the dead stick +
  dead AI (§1.5, §4), not the timer.
- Corroborating note: `endRound` (L16601) is the only path that clears
  the interval and changes `gameState` to `'roundend'`; with HP full
  and no falls, it never runs — consistent with the frozen display.

---

## 4. Why taps register but nothing happens

### 4.1 The HUD reads position, not the bell — it is live while the match is pre-bell

- **Zone label:** a `setInterval(..., 80)` (L19509–19520) runs
  `window._v77_zoneUpdate()` and sets `#zoneLabel` from
  `getZoneContext()` **whenever `gameState === 'fight'`** — it never
  consults `_combat`, `BANNON_PHASE`, or the bell. `getZoneContext()`
  (L19345–19377) reads only `p.state`, `p.grappling`, `p.grappleStage`,
  `p.zone`, `p.x`, and the opponent's distance/state. The cycling the
  browser saw (RING / IRISH WHIP / TOSS / EXIT RING / CORNER CLIMB) is
  exactly what this function returns as `p.x` crosses
  `ARENA_HALF*0.82` and the 1-D `|opp.x − p.x| < 1.0` threshold. **The
  zone label cycling proves `gameState==='fight'` and a live fighters
  array. It proves nothing about combat being live.** (Note the
  IRISH WHIP branch uses a 1-D x-distance, `Math.hypot(opp.x − p.x)`,
  L19376 — the label can flip without the bodies ever being close in
  2-D.)
- **Grapple HUD** (`#grappleHUD`, L2579 HTML, CSS L2133–2144):
  `opacity:0` by default, `opacity:1` only with class `show`.
  `updateGrapHUD()` (L19381–19391) adds `show` **only if
  `p.grappling && p.grappleStage >= 2`**, and sets the name from
  `GRAPPLE_POSITIONS[p.grapplePos]` (default key `'STANDARD'`; the
  static HTML default text is `SPINEBUSTER`). It removes `show`
  otherwise. It is called from `_v77_zoneUpdate`, i.e. every 80 ms
  while `gameState==='fight'`.
  - **Discrepancy to resolve live:** if the tester truly saw
    "SPINEBUSTER / CRANE STICK = REPOSITION · MOD = CHANGE HOLD ·
    ZONE = DELIVER" rendered on screen, then at that moment
    `p.grappling && p.grappleStage >= 2` was true — a grapple HAD
    reached stage 2 in state, even though no lockup was visible on
    the bodies. That would mean the grapple state machine ran but the
    pose/glue did not (victim never glued, lift never rendered), which
    is a different bug from "no grapple ever started". If instead the
    tester was describing the static label text, the HUD was at
    `opacity:0` and invisible, and the report's "hints stayed on
    screen" is a misreading. The live discriminator is
    `#grappleHUD.classList` + `fighters[0].grappling` /
    `grappleStage` (§7).
- **FINISHER READY** (`#finisherReady`, L2581 HTML, CSS L2160–2179):
  `opacity:0` by default, `opacity:1` only with class `show`.
  `_v77_zoneUpdate` adds `show` only if `p.momentum >= 98`
  (L19397–19401). Momentum starts at 0 (constructor, via profile),
  bleeds 2/s when passive (L5110), and grows only while running
  (`+9/s`, L13512) or from hits/taunts. **Reaching 98 with no combat
  requires sustained full-tilt running — which requires the stick to
  work — so a truly visible FINISHER READY flash is inconsistent with
  a dead stick.** Most likely the tester saw the always-visible
  **FINISHER button** (labelled FINISHER), not the `#finisherReady`
  flash element. Same live discriminator as above
  (`#finisherReady.classList`, `fighters[0].momentum`).
- **Health bars / stamina / momentum bars:** `updateHUD()` (L15361–
  15396) runs every rendered frame while `_fight` — again gated on
  `gameState`, not on the bell. Full bars are consistent with no hits
  landing, which is consistent with everything downstream of the bell.

### 4.2 `playerAttack` is gated on the phase — and the breakout can fail

- Face buttons: `.act-btn` `touchstart`/`mousedown` → `press` →
  `playerAttack(kind)` (L19319–19326). The button's own press animation
  (`armed` class) fires in the handler itself, so **a tap can visibly
  register while doing nothing downstream** — exactly the browser's
  "registered as taps with no error and no lag".
- `playerAttack(kind)` (L14997–15014): early return if `!p ||
  p.ragdoll || p.state==='down'`. Then the entrance gate:
  ```
  if (window.BANNON_PHASE && !window.BANNON_PHASE.combatActive()){
    if (!window.BANNON_PHASE.breakout('player ' + kind)) return;
  }
  ```
  (L15012–15014). The attack proceeds on the same press **only if**
  `breakout()` returns true. `breakout()` returns `false` when
  `S.combat==='OFFICIAL'` (irrelevant — then `combatActive()` is true
  and the gate is skipped) **and when `S.match !== 'ACTIVE'`**.
  So in the dead-phase state (phase IDLE, `gameState='fight'`), **every
  strike tap dies at L15013 with no announce, no shake, no HUD change**
  — before `STRIKE_MAP`, before `startAttack`, before range is even
  considered. This is a *different, earlier* silent death from the
  known ones: GRAB out of range silently returning from `startGrab`
  (phone-playtest F7, range ≤1.6 m, L10481) and the stage-2 lift
  swallow (playability D2, L15111–15114). The browser's "no grapple
  ever started" is explained at this gate alone: `kind==='grab'` never
  reaches `startGrab`.
- **The stick has no breakout path** (phone-playtest F4, confirmed):
  `readPlayerInput` is called only `if (_combat)` (L16373). A strike
  button is the only input that can break out of an entrance; the stick
  cannot. So the observed combination — strike taps "registering" while
  the stick does nothing — is precisely the signature of
  `S.combat==='NONE'` **with** `S.match==='ACTIVE'` (breakout should
  then work) versus `S.match!=='ACTIVE'` (breakout also dead). The
  browser saw both dead, which points at the phase being IDLE, not
  merely pre-bell. If the phase were ACTIVE/pre-bell, the first strike
  tap would have armed `PRE_BELL`, the attack would have played
  (whiffing at 4.4 m, but visibly playing), the stick would have woken
  on the next frame, and the AI would have woken — none of which
  happened over 5+ minutes of tapping.
- Even if the bell HAD rung, the 4.4 m spawn separation is a second,
  independent wall: `startGrab` range ≤1.6 m (L10481), strikes must be
  in range to land (`registerHit`, L12297), and the AI behavior tree
  (`updateAI`, L13437; BT wrappers L36389, L38963, L40454, L70474)
  would have to close the distance first. A live AI closes 4.4 m in
  ~2–3 s at walk speed. The AI never moving is therefore independent
  evidence the bell never rang — not evidence about range.

---

## 5. Version labels, and the "loading move clips" screen

### 5.1 Every label comes from a different layer — the file is a stitched mismatch

| What the browser saw | Source in the live file |
|---|---|
| URL / filename `v150` | Deploy filename only: `BANNON_v150.html`. Nothing in the file stamps 150 as a version. |
| Browser title `FIGHTER v160`, then `v91` | Static `<title>` (L253): `BANNON v151 (combat-freeze fix: angle-wrap infinite loop)`. Runtime writers race: `BANNON_VERSION='v160'` block (L30734) `bumpVersion()` rewrites the title `v\d+` → `v160` and re-runs at 400/1400/3500/7000 ms (L30755); the CODEX block writes `document.title='BANNON — FIGHTER '+ver()` where `ver()` returns `CODEX.version` = `'v91'` (L27644–27646, L25051). Whichever writer runs last wins at that moment — hence the title flipping between v160 and v91. |
| Menu footer `v77` | Static HTML (L2640): `v77 · WWE 2K26 CONTROLS · VISCERAL PRO WRESTLING`. `bumpVersion()`'s div/span sweep (L30744–30750) only rewrites elements whose whole text matches `^v\d{2,3}$` or `^BANNON v\d{2,3}$` — the footer text does not match, so it stays `v77` forever. |
| Build line `BUILD — (unstamped source) · 5 FPS POTATO` | `window.BANNON_BUILD` (L264) parses the literal placeholder `"__BANNON_BUILD__"`; `parseInt` fails → `0` → `paint()` prints `'BUILD — (unstamped source)'` (L48228). The file was never stamped. The FPS suffix is the live frame rate. |
| `ver-badge` (top-right HUD) | Written by at least four blocks: `BANNON v77` (L29180, `fixButtons` +400 ms), `BANNON v78` (L30027), `BANNON v160` (L30739, `bumpVersion`), `BANNON v118` (L38791). Last writer by timing wins. |
| Loading screen `BANNON v77` | Same static footer / badge layer as above, shown while the boot screen is up. |
| `BANNON OFF THE TOP ROPE` | Boot-screen heading text (loading screen), not a version. |

**Conclusion:** the live file is one coherent *file* but not one coherent
*build*: it is dozens of appended bricks, each stamping its own version at
its own time, with no single version authority (`BANNON_VERSION='v160'`
calls itself the "single source of truth" at L30734 while CODEX says
`v91` and the footer says `v77` and the title tag says `v151`). The
disagreement is cosmetic for the match-never-starts question — but it is
the same structural fact that produces the bell bug: independently
appended layers whose hand-offs (here, version writes; there, the
entrance→bell hand-off) race and disagree, with no owner.

### 5.2 The "loading move clips 35%" screen cannot hold the bell

- Boot phases (L2449–2456): `loading move clips` at 58% is ready when
  `typeof STUDIO !== 'undefined' && STUDIO.clips &&
  Object.keys(STUDIO.clips).length > 8`. The bar creeps toward the next
  milestone (never past it) while the condition is unmet (L2465–2471).
  "35%" means the bar had passed the 34% (`building the engine`)
  milestone and was creeping toward 58% — i.e. **`STUDIO.clips` had ≤8
  entries at that moment**.
- The boot screen hides when the engine is up (`typeof window.startFight
  === 'function'`) **and** the document is complete, or at the 75 s
  last-resort ceiling, or on any tap after 20 s (L2478–2488). **It does
  not gate `startFight`, `startRound`, the entrance, or the bell.**
  A stall at 35% is a clip-residency observation, not a match gate.
- Consequences of `STUDIO.clips ≤ 8`: entrance segment clips
  (`TAUNT_ARMS_WIDE`, `LOCO_STRUT`, `LOCO_STALK`, …) are not resident,
  so `playSeg` is a silent no-op and the walk is purely procedural
  (`poseGuard`); taunt clips likewise never play (phone-playtest /
  code-audit #9). It also means the clip-loading path the boot screen
  measures never delivered the library the entrance and taunt systems
  assume. It does **not** explain the bell: the phase poll does not read
  `STUDIO.clips`, and `ring('no entrance started')` fires at 3 s
  precisely when no entrance is running.
- The HTTPS note: the browser hit a "Site is not secure" interstitial
  (http upgraded to https, `ERR_SSL_PROTOCOL_ERROR`). The tester got
  through it and played. No code in the file branches on protocol for
  the bell; treat the interstitial as a deploy-serving issue (the game
  is served over plain http on port 80), not as a cause of the frozen
  match — but note that any asset fetch that *did* fail under the
  upgrade (GLBs, clip JSONs) would show up as unresident clips / failed
  models, i.e. in the gate and in `STUDIO.clips`, not in the phase.

---

## 6. What is ruled OUT (checked, not the cause)

- **The 12 s entrance ceiling firing early on a fast machine.** Walk
  is ~5 s/man at full speed; the ceiling only cuts walks short below
  ~4 fps (file's own measurement). Desktop was smooth.
- **`startEntrance`/`updateEntrance` stranding the walk.** Dead code,
  zero callers (L45379–45407). The live walk is WALKOUT + SEQ.
- **`BANNON_SHOWTIME` entrance/victory banners.** Zero callers
  (L56280, L56309). Dead, not a gate.
- **The load gate holding `startFight` forever.** 120 s timeout +
  failure UI; the browser was in-ring in seconds, and the timer proves
  `startRound` ran.
- **`BANNON_PHASE` missing (failsafe).** If the phase module were
  absent, `_combat` defaults to `_fight` (L16338–16342) and the match
  would be live. The freeze requires the phase to be *present and
  holding*, not absent.
- **Repeated `startFight` re-arming the phase.** No repeating caller
  exists (§1.1). The gate calls base twice per FIGHT tap at most.
- **The round timer.** No-limit ∞ never ticks by design (§3).
- **Low FPS / the owner's phone performance.** Desktop was smooth;
  the state was frozen, not the frame rate. Do not use this report to
  dispute the owner's <1 FPS on his phone — different machine, different
  failure.
- **A stuck entrance clip pose.** Clip authority expires 120 ms after
  the last `studioApplyClipPose` (§2.2). A 5-minute frozen pose is the
  GLB native-pose hold (or a stuck state), not a clip.

---

## 7. Ranked causes, with the proof that settles each

### Cause 1 (most likely) — The bell is held by `BANNON_PHASE` in a state that can never ring

Two sub-variants, same observable:

**1a. The poll waits forever on a stuck sequence.** The poll branch
`if (running){ presEnd = 0; return; }` (L66176) is the only branch with
no ceiling — no ARM, no 60 s ceiling, no poll-error escape (an exception
*inside* that branch would ring via the catch, but a `running` value
that is simply always `true` never throws). `seqRunning()` reads
`BANNON_ENTRANCE_SEQ.stats().running`, i.e. `ST.running`, set `true`
when `SEQ.play()` starts and cleared only in its `finally`. The
`finally` runs when `play()` completes or throws — but `play()` only
completes when every `await walkOne(f)` settles, and `walkOne`
settles only via `end()` (WALKOUT `finish` → `onDone`, the 15 s belt,
`'norun'`, `'error'`, `'nowalkout'`). If `W.run(f)` is accepted
(`f._entering=true`) but neither `finish()` nor the 15 s belt ever
calls `end()` — e.g. the WALKOUT `active` slot was taken over by a
second `run()` (the +500 ms arm firing while SEQ is mid-walk, if its
`stats().running` check read stale), or `active.onDone` was captured
from a different walk — the promise never settles, `play()` never
reaches `finally`, `ST.running` stays `true`, and the poll waits
forever. Evidence for: entrance "auto-finished within seconds" is
also consistent with the SKIP chip being removed by a *different*
finish path while the SEQ promise itself is still pending.

**1b. The phase was reset to IDLE while `gameState` stayed `'fight'`.**
The poll's reset branch (L66152–66158) fires on any tick where
`S.match==='ACTIVE'` and `gs()` is neither `'fight'` nor `'pause'`.
After that, `S.match==='IDLE'`, every tick exits at L66166, the bell
never rings, and — decisively — `breakout()` returns `false`
(`S.match !== 'ACTIVE'`, L66127), so even the strike-button breakout
is dead. This single state explains *every* observation at once:
stick dead, AI dead, all face buttons dying silently at L15013,
HUD alive (gameState-gated only), timer ∞ (startRound ran), fighters
at spawn (walk never moved them or already released them). What is
**not** established from static reading is *which* tick saw a
non-`'fight'` `gameState`: candidates are a transient write during the
multi-wrapper `startFight` handoff (the gate's preview-build restore
writes `gameState = savedGs` at L876/L904/L907; `spawnPreview` writes
`gameState='menu_select'` at L41115 after its `startFight` returns).
No candidate is proven; the live read below settles it.

**Proof (one live run, browser lane):** load the live link, tap
QUICK FIGHT → FIGHT, then sample every 500 ms for 90 s (console):
`gameState`, `BANNON_PHASE.state()`, `window.__combatLive`,
`window.__officialMatch`, `BANNON_ENTRANCE_SEQ.stats()`,
`BANNON_WALKOUT.stats()`, `fighters.map(f => ({state:f.state,
entering:f._entering, phase:f._entryPhase, x:+f.x.toFixed(2),
z:+f.z.toFixed(2), zone:f.zone, airLift:f.airLift,
y:+(f.root&&f.root.position.y).toFixed(2)}))`,
`document.getElementById('timer').textContent`,
`document.getElementById('grappleHUD').className`,
`document.getElementById('finisherReady').className`,
`fighters[0].momentum`, `fighters[0].grappling`,
`fighters[0].grappleStage`, and `BANNON_PHASE.log()` at the end.
Decisive readings:
- `BANNON_PHASE.state()` = `{matchState:'IDLE', combatPhase:'NONE'}`
  with `gameState==='fight'` → **1b proven** (note the `LOG` entries
  for the `match over / left (...)` reset and its timestamp).
- `stats().running===true` for >30 s with `WALKOUT.stats().running`
  false and no `entering` fighter → **1a proven** (SEQ promise never
  settled; then read `BANNON_PHASE.log()` for whether `sawEntrance`
  ever flipped).
- `combatPhase:'OFFICIAL'` with `__combatLive===true` → the bell DID
  ring; the strand is downstream → go to Cause 2.
- `combatPhase:'NONE'`, `matchState:'ACTIVE'`, `running===false`,
  `sawEntrance===false` persisting past 3 s → the ARM_MS path itself
  never fired: the poll interval is dead or `t0` is being reset —
  check `BANNON_PHASE.ARM_MS`/`CEIL_MS` and whether `startRound` is
  being re-called (log `startRound` calls).

**Headless repro (no browser lane needed for the harness, browser
needed for the run):** serve the live file locally, drive it with
Playwright/Puppeteer at desktop viewport: click QUICK FIGHT, wait for
the select screen, click FIGHT, then run the same 500 ms sampler above
for 90 s and dump the trace to JSON. Pass criteria for "reproduced":
`gameState==='fight'` at 90 s AND `__combatLive===false` AND both
fighters' `x/z` unchanged (±0.05 m) from spawn (±2.2, 0) AND
`#timer` still `'∞'`. The repro must use the live file byte-identical
(sha check against the 5,614,597 B copy) — a rebuilt engine proves
nothing about the live build.

### Cause 2 — Fighters stuck in a blocking state, or `Fighter.update` throwing every frame

- The loop wraps each `f.update(sdt)` in try/catch and only logs via
  `window.__logErr` (L16410). If `update()` throws deterministically
  for both fighters (e.g. inside `updateProcedural`/`applyShape`/
  `updateWobble` on a joint or model the desktop GLBs do not have),
  poses freeze at the last good frame, `root.position` never advances,
  and there is no visible error — while the HUD, zone interval, and
  phase poll all keep running. The stuck-state watchdog (L14822–
  14833) frees a stuck non-idle/walk/block state within ~1.25 s, but
  it lives inside `readPlayerInput`, so it cannot run pre-bell; and it
  cannot help if `update()` itself throws before the pose switch.
  Evidence for: frozen poses + smooth rendering + everything else
  alive. Evidence against: `update()` also runs the menu pair and the
  select-screen previews without freezing, and the owner's phone
  reached a grapple (same code path). **Proof:** same live sampler as
  Cause 1, plus `fighters[0].state`, `fighters[1].state`, and the
  contents of `window.__logErr` / any `__announceLog`. If both
  fighters sit in `'climb'`/`'perch'`/`'dive'`/`'studio'` with
  `stateTime` growing past 5 s, or if `__logErr` shows a repeating
  `update:P1:<state>` error, Cause 2 is proven and the throwing line
  is the fix location.

### Cause 3 — The floating frozen look is the GLB native-pose hold + missed foot-snap (visual mechanism, not the gate)

- `updateFighterModel` L18827–18876: calm skinned GLB → no retarget
  → bind pose; `_modelY` fixed at `yBase`; foot-snap skipped when
  foot bones are not found by name. This explains "floating above the
  mat in frozen mid-air jump/strut poses" *given* any upstream freeze
  that keeps the fighters calm (Cause 1 or 2): with `_combat` false,
  `wantMove` stays 0, `_locomoting` stays false, `_calm` stays true,
  and the model never leaves its bind pose or its fixed height.
  **Proof:** live read of `fighters[0].model.position.y` vs
  `RING.floorY`, `fighters[0].model.userData.yBase`,
  `TUNE.modelYOffset`, and whether `boneByName` contains a foot bone
  (`Object.keys(model.userData.boneByName).filter(n =>
  /foot|toe/i.test(n))`). If `model.position.y − RING.floorY` is a
  constant >0.05 m while the procedural `root.position.y` sits at
  `floorY`, and no foot bone matches, Cause 3 is proven as the visual
  mechanism. The fix is then in the model path (bind-pose
  calibration / foot-bone mapping / driving the model while calm),
  **after** the bell strand is fixed — fixing the look alone leaves the
  match unplayable.

### Cause 4 — Distance-only failure (contributor at most)

- Spawn separation is 4.4 m; `startGrab` range is 1.6 m (L10481) with
  a silent `false`; strikes need range to land. If the bell rang, a
  player who never closes distance sees exactly "taps register,
  nothing lands". But a live AI closes 4.4 m in ~2–3 s, and the
  browser's AI never moved in 5+ minutes — so distance cannot be the
  primary cause. It matters only as the *second* wall a fix must also
  clear: after the bell is fixed, confirm the AI approaches and the
  player can close distance, and that out-of-range GRAB gives feedback
  (known F7). **Proof:** in the Cause 1 sampler, if
  `__combatLive===true` and the AI's `x` never moves toward the
  player, the AI approach itself is broken (read
  `fighters[1].wantMove`, `fighters[1].state`, and the BT state).

---

## 8. Fix direction (for the lane that picks this up — no fix attempted here)

1. **Make the bell unstrandable (the actual fix):** the poll's
   `running` branch needs the same ceiling as every other branch —
   ring on `CEIL_MS` even while `seqRunning()` is true (and log which
   man/phase it was stuck on). The reset branch needs a guard: never
   reset an ACTIVE phase to IDLE on a single transient `gameState`
   read — require the non-fight state to persist (e.g. 3 consecutive
   ticks, 300 ms) or require `gameState` to have *left* `'fight'` via a
   real transition, and log the reset with the value seen.
   `breakout()` failing closed when the phase is IDLE should at minimum
   announce/log, not silently return — a dead breakout is
   indistinguishable from a dead button.
2. **Make the freeze visible:** the phase state (`BANNON_PHASE.state()`)
   belongs on the BUILD badge / a debug line, and a match that has sat
   in `gameState==='fight'` with `combatPhase==='NONE'` for >10 s
   should announce it, not sit silent. The 2,137 empty `catch(e){}`
   blocks (code-audit systemic note) are why this class of bug is
   invisible; the match-critical paths (phase poll, `f.update`,
   `SEQ.play`, gate `proceedToFight`) should log instead of swallow.
3. **Then the look (Cause 3):** foot-bone mapping for the live GLBs,
   `_modelY` calibration, and driving the model while calm — after the
   bell is proven, not before.
4. **Do not fix the timer.** ∞ is correct by design for NO LIMIT.
   If a visible "match has started" signal is wanted, it is the bell /
   `officialMatch`, not a ticking number.

## 9. Open questions for the parent / owner (not findings)

- The grapple-HUD discrepancy (§4.1): was "SPINEBUSTER / CRANE STICK
  = REPOSITION…" actually rendered (opacity 1), or was it the static
  HTML text / the FINISHER button being described? The live
  `#grappleHUD.classList` read settles it, and the two answers point at
  different bugs (grapple state without a visible lockup vs. no grapple
  at all).
- The "slow drift" after a joystick drag (§2.2): which of the four
  candidate movers (knockback decay, BPHYS, walkout on a stale object,
  body separation) moved Bannon? The sampler's `x/z` trace against
  `joy.active` settles it.
- Whether the desktop browser test used touch emulation or mouse: the
  face buttons and joystick both have `mousedown` fallbacks, so either
  reaches the handlers — but a mouse-only run cannot speak to the
  phone's touch path, and the phone's <1 FPS failure is a separate
  lane. Do not merge the two.
