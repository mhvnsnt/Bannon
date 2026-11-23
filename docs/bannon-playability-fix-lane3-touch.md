# Bannon playability — LANE 3: fight buttons dead on touch (phone PWA)

Date: 2026-11-23 ~08:00 EST. Owner playtest 2026-11-23 ~07:49 EST (live build, phone PWA):
fight buttons do not tap/respond, strikes don't work, can start a grapple (spine buster)
and lift the opponent but CANNOT deliver/finish any move, stuck holding the opponent.
Joystick move works (slowly). Forklift/crane stick works.

## Verdict in one line

**It is NOT a touch-event bug. The buttons are bound, visible, uncovered, and they
fire — the owner's own playtest proves it, because he got INTO the spine buster
through the ○ GRAB button. The taps are being silently swallowed downstream, in
the grapple stage-2 input lock: every attack press returns at the `_liftMinT`
gate while the lift-physics sim runs, and ZONE's deliver call is a silent no-op
during the hold. At the owner's <1 FPS the lock lasts 7–40+ real seconds per
attempt, with zero feedback — which reads exactly as "dead buttons".**

Files examined (line numbers identical in all three — live, sim and animlive
agree on every symbol below):
- Live build, fetched 2026-11-23 ~07:51 EST: `curl http://132.145.194.139/bannon/BANNON_v150.html`
  → 200, 5,614,597 B (stale, matches the known live size).
- Sim engine: `~/workspace/bannon-append-wire/sim/repo/BANNON_v150.html` (6,139,515 B).
- Spliced engine: `~/workspace/bannon-animations-live/BANNON_v150.animlive.html` (6,447,335 B).
- Key-symbol counts are identical across all three (`_liftMinT` 15, `BANNON_LIFTPHYS` 23,
  `stepLift` 3, `grappleStage===2` 5, `_releaseSlam` 18, `querySelectorAll('.act-btn')` 1,
  `function playerAttack` 1), so this diagnosis applies to the live build the owner played.

## 1. The fight-button wiring (it is all there)

Buttons (HTML, sim engine):
- `L2555-2563` — the 6 face buttons, `.action-grid`: `data-btn="block"` (◇ DODGE/REV),
  `"jab"` (□ LIGHT ATK), `"cross"` (✕ HEAVY ATK), `"special"` (★ FINISHER), `"kick"`
  (△ STRIKE+), `"grab"` (○ GRAB). No `btnStrike`/`btnPunch`/etc. ids exist — the
  face buttons are the fight buttons.
- `L2572-2574` — pill buttons `#btnZone` (RB exit/climb/whip/pin), `#btnRun`, `#btnMod`.
- `L2552` — `#joystick`; `L~2553` — `#craneStick` (forklift stick).

Binding — `setupInput()`, `L19180`, called from `init()` at `L20313`:
- `L19319-19333` — `.act-btn`: `touchstart → press` (`{passive:false}`),
  `touchend → release`, plus `mousedown`/`mouseup`. `press` calls `markTouch()`,
  then `playerAttack(kind)` (`block` sets `heldBtns['block']` + `__tryReversal`).
  Same lines in the live file (`L19319`, `L19327`).
- `L19436-19437` — `#btnZone`: `touchstart → fire`, `mousedown → fire`.
- `L19539-19544` — `#btnRun`, `L19555-19560` — `#btnMod`: `touchstart`/`touchend`
  (+ mouse) hold handlers. Taunt cluster `L19514-19524`: `touchstart`/`mousedown`.
- Nothing between the joystick binding (`L19242`) and the act-btn binding can throw
  at bind time (only `addEventListener` calls on elements that exist), so there is no
  "bound the stick, died before the buttons" split. And `GRAB` demonstrably fired on
  the live build — the owner entered the hold through it.

Visibility gate — the buttons are `display:none` until touch is detected, and the
gate demonstrably opens on the owner's phone:
- `L2336` — `.touch .action-grid { display:grid; }`, `L2323` — `.touch #joystick`,
  `L2010` — `.touch #pillBtns`. `markTouch()` (`L19239-19240`) adds `body.touch` on the
  first window `touchstart` (`{once:true, passive:true}`). The joystick works for the
  owner, so `body.touch` is set and the action grid is displayed.

No overlay swallows the taps (checked, not assumed):
- `#mobileControls` (`L1942`): `pointer-events:none`, children (`#joystick`,
  `.action-grid`, `#pillBtns`, `#craneStick`) set `pointer-events:auto`.
- `#grappleHUD` (`L2133`), `#subMeter` (`L2080`), `#finisherReady` (`L2160`),
  `#fxCanvas`/`#vignette`/`#scanlines`/`#hitstop-flash`/`#bloodLayer` (`L1824-1831`),
  `#hud` (`L~2090`): all `pointer-events:none`.
- `#craneStick` (`L2326`, `bottom:230px; right:20px; 106px`) sits directly ABOVE the
  action grid (`bottom:90px`, 2 rows × 66px + 8px gap = top edge at 230px from bottom)
  — the two rects touch at the 230px line but do not overlap, in landscape or portrait
  (portrait: grid top at 240px, crane bottom at 260px only while grappling → 20px gap).
- `#tauntCluster` (`L2311`) is top-left (`top:80px; left:24px`). The menu overlay
  (`z-index:100`) is hidden during a fight — again, the joystick works, so nothing
  covers `#mobileControls`.
- The v80 "universal panel touch fix" (`L30280-30440`, `fixAllPanels()` /
  `applyTapEl`) sets `touch-action:manipulation; pointer-events:auto` on the action
  buttons too (`L30329`) — belt-and-suspenders, no interference.

Touch vs keyboard: there is NO separate touch path in the dispatch. Keyboard
`keydown` (`L~19190-19230`, J/K/L/G/SPACE/U) calls `playerAttack(kind)` directly —
the same function, the same gates. A keyboard would be equally dead in the hold.
The task's hypothesis ("handlers bound to mouse events only") is FALSE for this build.

## 2. Where it actually breaks — the grapple stage-2 input lock

The owner got into the hold, then every button died. That is `playerAttack()`,
`L14997`, grapple branch `L15100-15116`:

```js
if (p.grappling){
  if (p.grappleStage===1){
    ...
    p.grappleStage = 2; p.stateTime = 0;
    p._liftMinT = _liftDur;            // L15107, liftDur ~0.55s
    return;
  }
  if (p.grappleStage===2){
    if ((p._liftMinT||0) > 0) return;  // L15113 — EVERY attack kind silently swallowed
    p.grappleStage = 3; p.stateTime = 0; // hoist complete — fall through to deliver
  }
  if (p.grappleStage>=3){ ... p.grappleDeliver(...) ... }
  return;
}
```

### 2a. `_liftMinT` can never count down on its own while the hold lasts

- `Fighter.prototype.update`, `L5055`: `if (this._liftMinT > 0) this._liftMinT -= dt * speedF;`
- BUT the lift-physics wrapper (`L49848-49868`) runs `stepLift(this, dt)` AFTER `_up`,
  and `stepLift`, `L49816`, rewrites the timer every frame while the lift is unreached:

```js
if (a.grappleStage === 2 && !s.reached){
  a.stateTime = s.h * s.liftDur;
  a._liftMinT = Math.max(1e-4, (1 - s.h) * s.liftDur);   // L49816 — erases the decrement
}
```

The update decrement is erased each frame. The gate at `L15113` can only open when
the lift sim sets `s.reached` (`h >= 1`, `L49663`) or a botch outcome fires. There is
NO wall-clock ceiling on the manual player path. (Contrast `execGrappleMove`,
`L49828` `LP.whenHoisted`, which has a 12,000 ms safety ceiling — the player's own
button path has no equivalent.)

### 2b. ZONE = DELIVER is a silent no-op during the hold

Zone `fire`, `L19444-19447`:

```js
if (p.grappling && p.grappleStage >= 2 && typeof p._releaseSlam === 'function'){
  p._releaseSlam();   // <-- does nothing during the hold (see below)
  ...
}
```

`Fighter.prototype._releaseSlam`, `L10863-10865`:

```js
const s=this._slam; this._slamPending=false; this._slam=null;
if(!s || !s.opp) return;   // silent return — no slam, no damage, no state change
```

`_slam` is set ONLY inside `grappleDeliver` (`L~10855`: `this._slam = {...};
this._slamPending = true;`), which is only reachable from stage 3+. So during a
stage-2/3 hold, ZONE calls a function that returns immediately — the only visible
effect is the cosmetic `armed` class for 300 ms. The grapple HUD itself promises
otherwise (`L2579`: `CRANE STICK = REPOSITION · MOD = CHANGE HOLD · ZONE = DELIVER`).
Same for `grappleAdvance` — blocked by the identical condition in its wrapper
(`L49868`: `stage===2 && _liftSim && !reached → return`).

### 2c. The stall exit loops instead of releasing

Headless proof (below) shows weak/tired lifts end in a STALL botch — but the STALL
branch (`L49751`) only resets to stage 1 **while still holding**:

```js
a.grappleStage = 1; a.stateTime = 0; a.stamina -= 18; a._liftMinT = 0;  // grappling stays true
```

So the player loops: press → stage 2 → long dead window → stall → stage 1 → press
again → stage 2… Each cycle costs another dead window, with stamina dropping 18 per
stall, so the next lift is weaker. Other exits are all sim-time too: victim break-free
needs `_gripStrain > GRIP_HOLD` (default 7, `L15902-15904`, `L31979-31984` — ~7+
sim-seconds of holding), and the player's own struggle-mash (`playerAttack L15030-15044`)
only applies when the PLAYER is the grabbed one, not the holder.

### 2d. The frame-rate multiplier (performance lane owns the root cause; this lane states the effect)

Main loop, `L16282-16290`: `frameDt = Math.min(frameDt, LOOP_FRAME_MAX)` with
`LOOP_FRAME_MAX = 0.10` — at <1 FPS, sim time runs at ≤0.10× real time (the file's
own comment at `L16268` says the same). So every sim-time wait above is 10–20×
longer in real time on the owner's phone. Strikes outside the hold suffer the same
stretch (`attackPhase` advances on sim `dt`), which is why "strikes don't work" reads
as dead buttons even when they do fire. This lane's fix must therefore be in
WALL-CLOCK time, not sim time.

## 3. Headless proof (real code, not a re-derivation)

Harness: `~/workspace/bannon-playability-fix-lane3/` — `lift_model_real.js` is the
`LIFTPHYS_MODEL` IIFE extracted VERBATIM from the sim engine (`L49598-49694`,
`BANNON_LIFTPHYS_MODEL_BEGIN..END`); `lift_harness.cjs` / `lift_harness2.cjs` drive
its real `MODEL.step()` at `DT=1/120` and emulate the two `_liftMinT` lines
(`L5055` decrement, `L49816` rewrite) plus the `L15113` gate. `node lift_harness.cjs`:

| Case | Inputs (sr / stam / resist) | Result (sim-time) | Stage-2 gate |
|---|---|---|---|
| A fresh/strong | 1.09 / 1.0 / 0.3 | `reached=true` (struggle) at 0.68 s | opens 0.67 s |
| B weak/resisting | 0.72 / 0.6 / 0.7 | STALL botch at 1.51 s | NEVER (30 s) |
| C tired | 1.0 / 0.35 / 0.6 | STALL botch at 2.27 s | NEVER (30 s) |
| D parity hover | 0.95 / 0.7 / 0.55 | CRASH botch at 3.26 s | NEVER (60 s) |
| E mash-bursts (dynamic resist) | 0.95 / 0.7 / 0.6±0.25 | STALL at 4.2 s | NEVER |
| F mash + stamina drain | 0.95 / 0.7→0.15 / 0.6±0.25 | STALL at 4.2 s | NEVER |
| G parity, 120 s horizon | 0.92 / 0.65 / 0.5 | STALL at 3.1 s | NEVER |

Notes: (1) In cases B–G the gate never opens *before* the botch — the botch is what
ends the cycle, and STALL returns to stage 1 still holding, so the dead window
repeats. (2) I could NOT produce a non-terminating lift with the real model — every
trace ends in reached/botch within 0.7–4.2 sim-seconds — so I do NOT claim a proven
infinite hang. The proven defect is the real-time length of the dead window plus the
missing ceiling, not an infinite loop in the sim. (3) At the owner's <1 FPS, case A
is ≥7 real seconds of dead buttons; cases B–G are 15–42+ real seconds per attempt.

## 4. The concrete fix

New brick, NOT a change to the anim-live kit (see §5). Two small, additive changes
in the engine; no handler rebinding, no input-path redesign, keyboard/mouse untouched
(they share `playerAttack`, so they gain the same escape hatch automatically).

**Fix 1 (core, one line) — make `_liftMinT` monotonic in `stepLift`, sim engine `L49816`:**

```js
// BEFORE:
a._liftMinT = Math.max(1e-4, (1 - s.h) * s.liftDur);
// AFTER:
a._liftMinT = Math.min(a._liftMinT, Math.max(1e-4, (1 - s.h) * s.liftDur));
```

Now the `L5055` decrement can actually stick: the gate opens after at most `liftDur`
of sim time even if the lift never reaches. A stalled lift can no longer re-pin the
timer every frame.

**Fix 2 (phone-proofing, wall-clock ceiling) — in `playerAttack` stage-2 branch,
sim engine `L15110-15116`:**

```js
if (p.grappleStage===2){
  // Wall-clock escape hatch: sim time crawls at <1 FPS, so a sim-time gate can eat
  // inputs for tens of real seconds. Never swallow a press for more than ~2.5 real s.
  p._liftWallT0 = p._liftWallT0 || performance.now();
  if ((p._liftMinT||0) > 0 && performance.now() - p._liftWallT0 < 2500) return; // still hoisting: silent no longer — see feedback below
  p._liftMinT = 0; p._liftWallT0 = 0;
  p.grappleStage = 3; p.stateTime = 0; // fall through to deliver on the same press
}
```

(Set `_liftWallT0` when stage 2 is entered at `L15107`; clear it wherever
`grappleStage` leaves 2 / `_liftMinT` is reset.)

**Fix 3 (never a silent tap) — same branch + Zone `fire` (`L19444`):**
- A swallowed stage-2 press must give immediate feedback (announce `LIFTING…` /
  button `armed` flash) so a tap is never indistinguishable from a dead button.
- Zone during a hold with no `_slam` must NOT call `_releaseSlam()` and return
  silently: if the lift has reached or the wall-clock ceiling passed, force stage 3
  and `grappleDeliver('signature', aim)`; otherwise show the real state
  (`ZONE: STILL LIFTING`) instead of the false `ZONE: DELIVER` label.

Deliberately NOT changed: the lift sim itself, the STALL→stage-1 behaviour, the
`.touch` display gate, any button binding, the forklift/crane stick (owner: it works,
keep it).

## 5. Merge-job bucket

**New brick: `tools/bricks-2k26/touch-deliver/`** (name suggestion; content = Fix 1–3
above as one spliced fragment + the headless test). NOT inside
`tools/bricks-2k26/anim-live/` — that kit is the clips/seam chain (RECORD.md); this
is input/grapple logic, a different brick with a different owner-visible symptom.
It should ride the **same merge job / deploy as the anim-live kit** (one engine file,
one phone check): land the brick in the repo, splice into the same engine build, and
prove both on the same live phone pass. If the merge job is already scoped to
anim-live only, this is the first follow-up bucket — but it must not wait for a
separate deploy cycle, because the owner cannot deliver a move until it lands.

## 6. How it is proven

Headless first (no phone needed):
1. Extend `~/workspace/bannon-playability-fix-lane3/lift_harness.cjs` with the Fix-1
   `Math.min` rewrite and assert the stage-2 gate opens within `liftDur` sim-seconds
   in ALL cases A–G above (currently NEVER in B–G — the test must flip).
2. Add a wall-clock case: drive the harness at simulated 1 FPS (`frameDt = 0.10`,
   as the live loop does) and assert the Fix-2 ceiling opens the gate within 2.5
   real seconds.
3. Simulated-touch test on the real file, reusing the repo's existing pattern
   (`tools/harness/phone_play.cjs` drives the real on-screen joystick by touch):
   dispatch `touchstart` on each `.act-btn` and `#btnZone` in a live match state and
   assert `playerAttack` / the Zone deliver path is entered (not just that the handler
   ran) — in neutral, in stage 1, and in a stage-2 hold. Keyboard/mouse regression:
   same assertions via `keydown` J/K/L/G/SPACE and synthetic `mousedown`.

Live phone proof (owner, PWA, after deploy — DONE only when this is seen):
1. In a live match, tap each of the 6 face buttons + ZONE/RUN/MOD: every tap produces
   immediate visible feedback (button flash + action or an honest `LIFTING…` state).
2. Spine buster: GRAB → position → hoist → press ZONE (or ★): the slam delivers
   within ~2.5 real seconds of the press, every time, fresh or tired.
3. Strikes outside the hold land on tap (subject to the performance lane's FPS fix
   for how fast they read on screen).
4. Keyboard/mouse on desktop unchanged (same `playerAttack` path).

## 7. What this lane is NOT claiming

- Not a touch-event, pointer-events, CSS, or binding bug — all three were checked
  against the live file and cleared (§1).
- Not a proven infinite hang in the lift sim — every headless trace terminated in
  0.7–4.2 sim-seconds; the defect is the real-time dead window + no ceiling (§3).
- Not the FPS fix — the <1 FPS root cause belongs to the performance lane; this
  fix only guarantees the buttons answer in wall-clock time even while FPS is bad.
- The live build is still stale (5,614,597 B); none of this is live until the
  deploy blocker in `~/workspace/bannon-animations-live/RECORD.md` is cleared.
