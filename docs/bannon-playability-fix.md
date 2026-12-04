# Bannon — playability fix: why the fight is broken and the concrete fixes

Date: 2026-11-23. Owner playtest 2026-11-23 ~07:49 EST (live build, phone PWA):
loads ~5 min before he can move, <2 FPS often <1 FPS hitting 0; characters move
like Human Fall Flat marionette puppets — no weight, no stepping; he can START a
grapple (spine buster) and lift/carry the opponent with his forklift stick, but
CANNOT deliver/finish any move; strikes do not work; fight buttons do not
tap/respond; he got stuck holding the opponent in a spine buster.

Standing rule applied throughout (owner 2026-11-23, AGENTS.md): **2K26 first,
owner's mechanics on top.** The real 2K26 animation is the base layer for every
move; the owner's physics/mechanics build on top of it, hand in hand. Never
replace the base 2K26 animation with a stand-in, never skip the base layer.

Verdict up front: **it is not one bug. It is five stacked breaks, and the
performance collapse (<1 FPS) multiplies all of them.** The buttons are NOT
broken — the taps are swallowed downstream. The strikes DO start — the hit is
stepped over between frames. The grapple DOES start — the deliver button calls
the wrong function. Locomotion has NO walk cycle at all — the body slides
holding one frozen pose. The forklift-stick carry WORKS and is preserved in
every fix below; delivery must work WITH it, not replace it.

Lane records (all workspace-only, no push/merge/redeploy):
- Lane 1 grapple: `bannon-playability-fix-lane1-grapple.md` (repro test 31/31 PASS)
- Lane 2 strikes: `bannon-playability-fix-lane2-strikes.md`
- Lane 3 touch: `bannon-playability-fix-lane3-touch.md` (real lift-model harness)
- Lane 4 locomotion: `bannon-playability-fix-lane4-locomotion.md`

Line numbers below are the spliced engine
`~/workspace/bannon-animations-live/BANNON_v150.animlive.html` unless marked
"live". Lanes verified the cited symbols are identical in the live build
(5,614,597 B, sha cb20104b…), so every diagnosis applies to the build the
owner played.

## 1. Grapple delivery — five dead-ends on one path (Lane 1)

State machine: `startGrab` (L10481) → stage 1 lockup → `playerAttack` grapple
branch (L15079) picks a position (`GRAPPLE_MATRIX`, L10532; e.g. kick+down →
SPINEBUSTER) → stage 2 lift (`_liftMinT = liftDur`, 0.85 s) → stage 3 carry →
`grappleDeliver(type, aim)` (L10794) builds `_slam` → `poseDeliver` arc →
`_releaseSlam` at mat impact (ph≥0.5, L10992/L11070). The AI path auto-advances
and auto-delivers (L11098–11142). The player gets none of it.

- **D1 (PRIMARY) — the DELIVER button delivers nothing.** `getZoneContext()`
  (L19348) promises `ZONE: DELIVER SLAM` at stage ≥ 2, but the ZONE `fire()`
  handler (L19443–19448) calls `_releaseSlam()` directly. `_slam` is only ever
  built inside `grappleDeliver()` (L10837), which this path never called — so
  `_slam` is null and `_releaseSlam` returns at its guard (L10864) having
  changed nothing. The button even flashes `armed`, so the press looks
  accepted. Keyboard TAB dispatches the same button (L19216), so keyboard
  ZONE is dead the same way. Headless repro executed the real `_releaseSlam`
  on a stuck-carry stub: all fields unchanged.
- **D2 — face-button delivery is swallowed during the lift, no buffer.**
  `playerAttack` stage-2 branch (L15111–15114): a press while `_liftMinT > 0`
  hits a bare `return` — no delivery, no queued intent, no feedback. The
  player must press again after the lift, and nothing on screen says the lift
  is still running. The stage ≥ 3 branch itself is correct (special→signature,
  kick→drop, jab→toss/german, cross→thrust/choke2, grab→signature, all into
  `grappleDeliver`) — it is simply unreachable on a first press.
- **D3 — no escape hatch.** `poseGrab` auto-advance is AI-only
  (`if (!this.isPlayer)`, L11098). `grappleAdvance` (L10627) has ZERO call
  sites. `updateGrappleCarry` does not exist in the base engine. The v128
  stuck-state watchdog never sees a grapple (branch returns first, L14770).
  A non-physics grapple has no passive break. A hold lasts forever.
- **D4 — delivery was never wired to any animation.** `grappleDeliver`
  (L10794–10857) contains zero references to `BANNON_ANIM_LIVE`, the seam,
  `playAnimClip`, or `ANIM_LIB`. It is purely procedural. The anim-live shim
  patches only `startAttack`; grapple deliveries bypass `startAttack`
  entirely (`playerAttack → grappleDeliver`). The receiver is posed, not
  played (`_gripOpp` L11629 glues victim joints to the grip). No paired
  receiver clip anywhere in the delivery.
- **D5 — there is no 2K26 spinebuster clip to play yet.** The seam's 35 moves
  contain no spinebuster move id at all. Today's spinebuster is procedural
  `liftPoses` + an AKI capture (`AKI_SPINEBUSTER_P1`, L66899) played through
  `STUDIO.clips` — which is empty unless local FBX mocap loads (CDN-only
  FBXLoader left it empty on the APK). Under the 2K26-first rule this is
  stand-in only: the real 2K26 spinebuster must be identified and decoded
  from the remaining 2K26 banks (29 of 78 not yet wired). Do NOT ship the
  procedural/AKI spinebuster as the delivery and call it finished.

### The fix (Lane 1) — new brick in the anim-live kit
`tools/bricks-2k26/anim-live/` (owner-decided folder), e.g. `28x_grapple-deliver.js`,
spliced by extending `splice_anim_live.py` after `ANIM_LIVE`.
- **Fix 1 — ZONE calls the delivery:** in the ZONE `fire()` handler replace
  `p._releaseSlam()` with `p.grappleDeliver('signature', 0)` (position's own
  delivery; SPINEBUSTER → `'slam'`). `_releaseSlam` stays the mid-swing
  release inside `poseDeliver`. Label gate: `getZoneContext()` promises
  `ZONE: DELIVER SLAM` only at stage ≥ 3, shows `ZONE: LIFTING…` at stage 2.
- **Fix 2 — buffer + player auto-advance:** in `playerAttack`'s stage-2 branch
  replace the bare `return` with `p._deliverQueued = { kind, aim }; return;`.
  Wrap `Fighter.prototype.update`: when player, grappling, stage 2 and
  `_liftMinT <= 0`, advance to stage 3 and route any queued press through the
  stage ≥ 3 delivery dispatch. Safety net: no input for 3 s of game time →
  auto-deliver `'signature'` (AI parity). Let the stuck-state watchdog see
  `state==='grab'`.
- **Fix 3 — wire the 2K26 clip into `grappleDeliver`:** wrap it (call the
  original, then add): map `grapplePos` → seam `moveId` (only moves that are
  `decoded` AND have an FK receiver may map); if mapped, call
  `BANNON_ANIM_LIVE.fire(moveId, this, this.grabTarget)` — attacker clip via
  `playAnimClip('MOD_<move-id>')` and receiver clip the same way on the
  victim. Fire-and-forget; the original still runs so `_slam`, damage and
  `_releaseSlam` timing are unchanged. If `fire()` refuses, log + record the
  refusal and keep the procedural delivery — the move still lands, it just
  isn't the 2K26 clip yet. Duration handoff: set `_deliverWin` from the fired
  clip's duration (same 0.45–2.2 s clamp `poseDeliver` already uses). The AKI
  `mocap.DELIVER` branch yields to the 2K26 clip when one fired.
- **Fix 4 — decode the 2K26 spinebuster + receiver (prerequisite, separate
  decode task):** find it in the remaining 2K26 banks, add to the seam `MOVES`
  with `status:'decoded'`, primary hash + `decoded_clip_hashes`, FK-evidence
  its receiver (same method as CDG2's `44702D8ACFA6B6F9`). Until it lands,
  Fixes 1–2 work with the procedural/AKI fallback — and the record must say
  so honestly. Prove the wire first on an already-decoded grappled-target
  move (e.g. `kyle-fletcher-scoop-slam`).

### The forklift carry — what must be preserved
It lives in three places and the fix keeps all of them; delivery fires FROM
the carried state: (1) input — `readPlayerInput` grapple block (L14770–14820):
at stage ≥ 2, arrows/joy2 drive `craneLift` (pitch) and `craneTwist`, WASD/joy
carry-walk both bodies via `p.move2D` (0.25× at stage 3, stick bends the hold
live); (2) hold posing — `poseGrab` + `_gripOpp` keep the victim glued to the
grip, reading `craneLift`/`craneTwist`; (3) delivery shaping —
`grappleDeliver` → `grappleVariant(posName, craneLift)` picks the finish from
the forklift bend, `_releaseSlam` steers pitch/twist off the same values.
Clip = what you see; `_slam` + `_releaseSlam` = what it does; carry stays
live until the delivery press.

## 2. Strikes — the chain is intact; the hit is stepped over, and no clip plays (Lane 2)

Path traced end to end and structurally intact: touch `.act-btn`
(`data-btn=jab|cross|kick/special`, `setupInput` L19319, `touchstart
{passive:false}` + `mousedown` → `playerAttack(kind)`, L14997) → `STRIKE_MAP`
(L14898) → `Fighter.prototype.startAttack(move)` (L6178, sets
`state='attack'`) → `loop()` substeps → `poseAttack(dt)` (L6212) → hit
registration → `registerHit` (L12297) → `applyDamage`. Evidence the input
side works: the owner DID start a grapple, and grab routes through the same
press handler and the same `playerAttack()`. The strike failure is downstream
of input.

- **DROP 1 — landing: the hit window is a containment test, and at the
  owner's frame rate the phase steps clean over it.** `poseAttack` registers
  the single hit only inside `p >= 0.42 && p <= 0.58 && !this.hitLanded`
  (L6315–6325); multi-hit moves use even narrower windows (`p >= _h.t &&
  p <= _h.t + 0.10`). At <2 FPS the loop clamps frames to 0.10 s and substeps
  at 0.05 s, so `phaseStep ≈ 0.198 * spd` per substep against a 0.16-wide
  window. Simulated with the exact formulas for all 25 STRIKE_MAP moves:
  at 60 FPS 25/25 land; at the owner's rate **35/72 land (~49%)** — and the
  fastest, most-mashed buttons are worst: FIRE JAB 1/3, LEO CROSS 0/3,
  LOW KICK 0/3, PUSH KICK 0/3. AI strikes half-whiff at this rate too. (With
  a real 2K26 clip attached the CLIP_RATE branch shrinks steps and all four
  sampled strikes land even at sdt 0.090 — but the crossing fix is still the
  correct repair; do not rely on clip rate.)
- **DROP 2 — animation: NO decoded 2K26 clip ever plays for a button strike.**
  Four clip routes, all dead for the 25 strikes: (1) ANIM_LIB starts empty
  (L34854), `playAnimClip` (L34959) silently returns, `playAnimForAttack`
  (L35039) has zero callers and needs `useAnimBridge` (default off);
  (2) FBX hook (L39841) fires only for moves with `source:'FBX' + animKey` —
  moveset strikes carry neither field; (3) anim-live seam — `patchStartAttack`
  only intercepts `MOD_` animKeys, `registerAll()`/`fire()` have zero callers
  in the engine (never called at match load), and the 27 seam moves are
  signature/finisher slots, not everyday strikes; (4) STUDIO/combat_clip_map
  route — engine's own measurement: "72 moves fired, 285 clips resident,
  withClip / residentWhenFired were BOTH ZERO. Not one capture played", and
  the map's picks are wrong-shaped anyway (BODY KICK → `DROP_KICK__1_`,
  LOW KICK → `HURRICANE_KICK` — stand-ins, not the 2K26 base layer). The ONLY
  2K26 clip proven live in a match is the chop (motion 4662, clip
  `17926A6CD2694320`, 138 frames, 2.3 s) — and it is NOT in the live build at
  all (live grep for `4662`: 0 hits).
- **DROP 3 — deploy: the mod-pack clip files are 404 on the live server.**
  Probed 2026-11-23: `combat_clip_map.json` 200, clips manifest 200,
  `clip-joint-hashes.json` 200, `move-clip-linkage.json` 200, stock clips
  (chop `17926A6CD2694320`, punch reversal) 200 — but mod clips
  `3F4D42E950B75DE4` (CDG2), `44702D8ACFA6B6F9` (CDG2 receiver),
  `D58757125E448A96` (Rope Walk) are **404**. `loadClipAnim` returns
  `{ok:false, reason:'fetch-failed'}` on 404. Even the anim-live shim,
  deployed as-is, would play ZERO mod moves on live: the 137 mod clip JSONs
  are not on the server. The deploy must include them.
- **What exists vs what is missing (do not invent clips).** Decoded 2K26
  stock, strike-relevant: chop 4662; clotheslines 11704/18152/11706 (5/10/3
  clips); running forearm 54 (5); corner elbows 132/133 (4/4); grounded kick
  130 (4); reversals 40/825/23–27. Mod-pack strike-ish: Rainmaker 1–5,
  Raintrigger 1–2, Remigiri, Threetrigger, Overwatch, CX '02, Resident Evil,
  Gourdbuster + Knee Strike 2, Helluva Kick/Blue Thunder Bomb Combo — all
  signature/finisher slots. **MISSING: no decoded 2K26 clip exists for ANY of
  the 25 everyday button strikes** — no plain jab, cross, hook, uppercut,
  body/head/low kick, knee, or elbow clip is in the landed set (11,372
  clip-map rows census; 5,890 banks not yet extracted; 29 of 78 banks
  undecoded). The 8 defs-only mod moves stay refused, as today.

### The fix (Lane 2)
- **Fix 1 — hit-window crossing detection (immediate, engine patch).** In
  `poseAttack` (L6212–6330), record `prevPhase` before the phase advances and
  change containment to crossing: single hit `if (!this.hitLanded &&
  prevPhase < 0.42 && p >= 0.42)`; multi-hit `if (!this._hitFlags[_hi] &&
  prevPhase < _h.t && p >= _h.t)`. One fire per contact, same as today at
  60 FPS; at any frame rate the contact can no longer be stepped over. Keep
  the range/facing gates inside `registerHit` untouched. This is the fix that
  makes strikes LAND. It does not change what plays. New small brick
  (e.g. `BANNON_STRIKE_WINDOW`) in the anim-live kit.
- **Fix 2 — route real 2K26 strike clips through the anim-live seam
  (ANIM_LIVE v1.1).** Extend the shim: `registerStrikeClips()` — same
  `buildThreeClip` path, registering landed stock strike motions in ANIM_LIB
  under `STRIKE_` keys (chop 4662, clotheslines, running forearm 54, corner
  elbows 132/133, grounded kick 130; attacker-only, no FK receiver evidenced
  for them). Wire the existing `playerAttack` branches to carry the clip
  (corner → chop, running → clothesline, apron → 54, corner elbows → 132/133,
  grounded kick → 130). **Call `registerAll()` + `registerStrikeClips()` at
  match load** (hook into `startFight`/`startRound`) — today nothing calls
  them, and without this Fix 2 is dead on arrival. REFUSE where no clip
  exists: the 25 plain button strikes keep the procedural pose + Fix 1 until
  their 2K26 clips are extracted. Never a chop standing in for a jab.
- **Fix 3 — deploy the files the wire needs (same merge job's file list):**
  the spliced engine (live is stale: clips brick v1.0.0, no anim-live) + the
  137 mod clip JSONs under `/bannon/assets/moves/2k26/clips-animit/`.
  Follow-up, NOT this fix: extract the plain jab/cross/hook/uppercut/kick
  2K26 clips (5,890 banks unextracted) so the 25 button strikes get a real
  base layer.

## 3. Fight buttons — NOT a touch bug; the taps die in the grapple lock (Lane 3)

Checked against the live file and cleared: the 6 face buttons
(`.action-grid`, L2555–2563: block/jab/cross/special/kick/grab) are bound in
`setupInput()` (L19180, called from `init()` L20313) with `touchstart →
press ({passive:false})`, `touchend → release`, plus mouse. `#btnZone`
(L19436–19437), `#btnRun`, `#btnMod`, taunt cluster all bound. The buttons
are `display:none` until touch is detected, but the gate demonstrably opens
(the joystick works, so `body.touch` is set). No overlay swallows taps
(`#mobileControls` children `pointer-events:auto`, HUD/fx layers
`pointer-events:none`, crane stick rect touches but does not overlap the
action grid). The v80 universal panel touch fix also applies. There is NO
separate touch dispatch path — keyboard calls the same `playerAttack()`.
**The owner's own playtest proves the buttons fire: he got INTO the spine
buster through the ○ GRAB button.**

- **The real break — the stage-2 input lock.** `playerAttack` grapple branch
  (L15100–15116): at stage 2, every attack press hits
  `if ((p._liftMinT||0) > 0) return;` (L15113) — silently swallowed. And
  `_liftMinT` can never count down on its own: `Fighter.update` (L5055)
  decrements it, but the lift-physics wrapper (L49848–49868) runs `stepLift`
  after, and `stepLift` (L49816) **rewrites the timer every frame while the
  lift is unreached**: `a._liftMinT = Math.max(1e-4, (1 - s.h) * s.liftDur)`
  — erasing the decrement. The gate can only open when the lift sim sets
  `s.reached` or a botch fires. No wall-clock ceiling on the manual player
  path (contrast `execGrappleMove`'s 12,000 ms safety ceiling, L49828).
- **ZONE is a silent no-op during the hold** (same D1 as Lane 1):
  `fire` (L19444–19447) calls `_releaseSlam()`, which returns immediately
  when `_slam` is null (L10863–10865) — `_slam` is only set inside
  `grappleDeliver`, reachable only from stage 3+. Only visible effect is a
  cosmetic `armed` class for 300 ms, while the HUD promises
  `ZONE = DELIVER`.
- **The stall exit loops instead of releasing.** Headless proof (real
  `LIFTPHYS_MODEL` extracted verbatim, L49598–49694, driven at DT=1/120):
  fresh/strong lift reaches at 0.68 sim-s (gate opens 0.67 s); weak/resisting
  STALLs at 1.51 s, tired STALLs at 2.27 s, parity CRASHes at 3.26 s — gate
  NEVER opens in any weak case. STALL only resets to stage 1 **while still
  holding** (L49751: `grappleStage = 1; stamina -= 18`), so the player loops
  press → stage 2 → dead window → stall → stage 1, each cycle costing
  stamina. At the owner's <1 FPS, sim time runs at ≤0.10× real time
  (`LOOP_FRAME_MAX = 0.10`, L16282–16290), so case A is ≥7 real seconds of
  dead buttons and cases B–G are 15–42+ real seconds per attempt — which
  reads exactly as "dead buttons". (Lane 3 could NOT produce a
  non-terminating lift — every trace ends in 0.7–4.2 sim-seconds — so the
  proven defect is the real-time dead window + missing ceiling, not an
  infinite hang.)

### The fix (Lane 3) — new brick, same merge/deploy as the anim-live kit
**`tools/bricks-2k26/touch-deliver/`** — NOT inside `tools/bricks-2k26/anim-live/`
(that kit is the clips/seam chain; this is input/grapple logic). It rides the
same merge job and phone check as the animation work, because the owner
cannot deliver a move until it lands. (Lane 1's D1/D2/D3 fixes and Lane 3's
fixes below are the same repairs from two angles — implement once, in this
brick, with Lane 1's clip-wiring wrap living in the anim-live kit.)
- **Fix 1 (core, one line) — make `_liftMinT` monotonic in `stepLift`
  (L49816):** `a._liftMinT = Math.min(a._liftMinT, Math.max(1e-4,
  (1 - s.h) * s.liftDur));` Now the L5055 decrement can stick: the gate
  opens after at most `liftDur` of sim time even if the lift never reaches.
- **Fix 2 (phone-proofing, wall-clock ceiling) — in `playerAttack` stage-2
  branch (L15110–15116):** stamp `_liftWallT0` when stage 2 is entered;
  `if ((p._liftMinT||0) > 0 && performance.now() - p._liftWallT0 < 2500)
  return;` — never swallow a press for more than ~2.5 real seconds; then
  force `_liftMinT = 0`, stage 3, fall through to deliver on the same press.
  (Sim time crawls at <1 FPS, so a sim-time gate can eat inputs for tens of
  real seconds — the ceiling must be wall-clock.)
- **Fix 3 (never a silent tap) — same branch + Zone `fire` (L19444):** a
  swallowed stage-2 press gives immediate feedback (announce `LIFTING…` /
  button `armed` flash). Zone during a hold with no `_slam` must NOT call
  `_releaseSlam()` and return silently: if the lift has reached or the
  wall-clock ceiling passed, force stage 3 and `grappleDeliver('signature',
  aim)`; otherwise show the real state (`ZONE: STILL LIFTING`) instead of
  the false `ZONE: DELIVER` label. Deliberately NOT changed: the lift sim
  itself, STALL→stage-1 behaviour, the `.touch` display gate, any button
  binding, the forklift/crane stick.

## 4. Locomotion — no walk cycle exists; the body slides holding one frozen pose (Lane 4)

- **Position is a scalar integrator, not root motion.**
  `Fighter.prototype.move2D(ix, iz, dt)` (L13481) integrates two plain
  numbers `this.x`, `this.z` at a constant 1.35 m/s (×1.8 running). `running`
  is a boolean flag; there is **no 'run' state** — a running fighter's state
  stays `'walk'`. No velocity, no acceleration, no gravity, no ground
  reaction. `root.position.y` is always floor + zoneY (+ airLift).
- **Pose while moving is the guard stance, frame-0-like.** `updateProcedural`
  dispatch (L5387): `case 'walk': if(!_clipDriving) this.poseGuard(dt,
  true)`. There is no `poseIdle` anywhere. `poseGuard` (L5675) pins the body
  to fixed literals: pelvis (−0.02, 0.88), chest (0.08, 1.28), head (0.04,
  1.63), hands at chin. The walking branch advances `walkPhase` by a sine
  oscillator (hip sway/dip, spine yaw, arm swing) — BUT the arms only swing
  when the opponent is far away (`_guardWant = (oppD < 2.6) ? 1 : 0`, L5880–
  5920): in a fight the opponent is almost always inside 2.6 m, so the hands
  stay at the chin with only a 0.05 m sideways sway. That is exactly the
  owner's "no arm sway above the waist".
- **Foot planting is procedural and oscillator-driven.** `solveFootIK`
  (L5938) has a real world-lock (planted foot's world-X anchor captured,
  stride 0.46 m, stance 0.62, swing lift 0.17 m, footfall camShake on plant)
  — but the feet are driven by `walkPhase`, a free-running oscillator, not
  by a clip and not by ground contact. Layers after `poseGuard` keep writing
  (stance drop 0.085, per-joint springs half-life 0.065 s idle/walk,
  `solveLimbIK`, foot-anchor clamp, hand-clamp re-pinning hands to guard
  when |pos.z| > 0.31) — a clip that stamps joint targets is one writer
  among many; the springs smear it.
- **Physics chases the pose, never leads it.** `ACTIVE_RAG` defaults false
  (L3485). Rapier drives rigid-body motors TOWARD the animated targets.
  There is no weight source anywhere in the loop: no mass, no
  ground-reaction force, no root motion, no captured gait.
- **The two clip paths that look like they should fix this — neither does.**
  (a) Brick 53 / ANIM_LIB / `playAnimClip` (L34959): dead on the fighters
  the owner plays — `ANIM_LIB` starts empty, `_b53_initMixer` returns early
  `if(!this.model) return`, and `this.model` is NEVER set by the Fighter
  constructor (the live body is the procedural `root` Group + `seg` meshes).
  The state→category auto-play bridge (L35003–35035) wraps a
  `Fighter.prototype.setState` that does not exist (only the wrapper itself
  defines it, L35006); state is assigned directly, so the bridge never fires
  even if enabled. (b) `BANNON_STATECLIP` (L65793–66010): the one path that
  DOES drive locomotion clips — catalogue `IDLE: [BOX_IDLE,
  GEN_IDLE_STANCE, GEN_GUARD_HIGH, ACTION_IDLE_TO_STANDING_IDLE]`, `WALK:
  [GEN_WALK_FWD]`, `RUN: [GEN_RUN_FWD]` — but the GEN_ clips are
  MoMask-generated 17-bone stand-ins, NOT 2K26, and residency in a real match
  is unproven (clips come from `STUDIO.clips` via `assets/moves/clips/core.json`
  + `loadClipFor`; if a clip is not resident, `clipFor` returns null and the
  procedural guard stands, silently). Its loop gate (`loops()`, ≤45° closure)
  already rejected `ACTION_IDLE_TO_STANDING_IDLE` (338.8°).
- **Inventory — NO verified 2K26 walk/run/idle clip exists.** The flagged
  0x1F79 is NOT a walk: the 2K26 clip with that hash tail
  (`F3C1559342931F79`, motion 26008, 311 frames @ 60 fps = 5.18 s, 64 tracks)
  is a long sequence with translation ranges up to ~183 units — not a gait
  loop. (Likely an ID collision: VPW2 `0x1F79` is a different, 16-frame
  fragment.) The motion-id→move-name join is still unresolved; only chop
  4662 is proven live. 2K19: no decoded locomotion found. VPW2: 6,291
  converted, candidates exist (12 strong idle, 16 plausible walks, 20
  run-loop entries — but 0x2011–0x2018 carry identical stats, i.e. ONE motion
  repeated across slots; all still `?`, never rendered) — and VPW2 clips are
  position-poses only with NO rotations and NO root motion (OM-x/z dropped
  at conversion), so they cannot play on the rigs until the IK retarget build
  lands (+ root-motion re-conversion). VPW2 is phase 2, not the first source.

### The fix (Lane 4) — new brick `BANNON_LOCOMOTION` in the anim-live kit
`tools/bricks-2k26/anim-live/`, same splice pattern as `BANNON_ANIM_LIVE`.
1. **Identify the real 2K26 locomotion motions.** Resolve the
   motion-id→move-name join for the MotionArea banks, or scan the 959 decoded
   clips for the loop signature (duration 0.8–2.0 s, net travel consistent
   with speed, first≈last pose closure ≤ 45° — the same `loops()` gate
   STATE_CLIP already uses). Pick ONE walk, ONE run, ONE idle. Land in
   `assets/moves/2k26/clips-animit/` + manifest refresh. Explicitly NOT
   `F3C1559342931F79`/26008 and NOT the GEN_ MoMask clips.
2. **Reuse the proven anim-live conversion** (`buildThreeClip`: `convertQ`
   D-conjugated about X, `convertT` (x,−y,−z) cm→m, skip `'vector'`, skip
   `J_Opponent/J_Cam1/J_Dock`, skip `J_Root` position — root motion = group).
   Register the three clips in `ANIM_LIB` as categories `WALK`/`RUN`/`IDLE`
   (taxonomy keys already exist, L34675–34678), pre-built at match load.
3. **Root motion drives the group; the clip drives the body.** Extract the
   `J_Root` translation track separately; per frame, apply the clip's J_Root
   delta to the fighter's `x/z` (the scalars `move2D` writes) instead of the
   flat 1.35/×1.8 integrator. `move2D` becomes intent + speed input; the
   clip's stride sets the actual displacement — distance-matched, so feet
   cannot skate. Hips-driven movement: pelvis height/bob and lateral sway
   come from the clip's pelvis track, NOT the `hipDrop`/`hipSway` sine.
   The oscillator stands down while a loco clip drives.
4. **Wire it through STATE_CLIP's `stamp()` path** (L65920–65965): replace
   its `CAT` catalogue (L65841–65843) with the real 2K26 clip names once
   resident in `STUDIO.clips`, keeping its loop gate, per-fighter
   deterministic pick, and `stats()` counters as the proof channel.
   `studioApplyClipPose` (L21245) already writes `J` targets and stamps
   `_clipDriveAt` — that 120 ms authority window is the mechanism, keep it.
   Do NOT wire through Brick 53's `setState` bridge (no `setState` exists)
   or `playAnimClip` for procedural fighters (no `this.model`).
   Gate the layers that fight the clip, only while a loco clip drives:
   `solveFootIK` takes foot targets FROM the clip's foot tracks (planted
   foot keeps the world-lock anchor logic, anchor from the clip plant);
   the hand-clamp block (~5660) must not re-pin hands to guard during
   stride; the stance-drop block stays (the on-top weight layer).
   Footfall/`_stepDip`/camShake fire from the clip's plant→swing
   transitions. Idle↔walk↔run blending keeps `_blendDurFor` (walk↔idle
   0.10/0.09 s) and the 45° closure gate; run is a speed state of the same
   walk path (`running` flag, state stays `'walk'`).
5. **Weight (on top of the 2K26 base):** keep the existing procedural layers
   as the on-top layer — stance drop (0.085), foot world-lock, hip dip per
   footfall, `_stepDip`, footfall camShake — but drive their TIMING from the
   clip (foot plant events), not the oscillator. Do not add new physics
   first; Rapier stays a follower until the base gait reads right.

## 5. What lands where (merge-job buckets)

| Fix | Bucket | File(s) |
|---|---|---|
| Grapple deliver: ZONE fix, buffer + auto-advance, clip wire (Lane 1 Fixes 1–3) | Anim-live kit `tools/bricks-2k26/anim-live/` | New brick (e.g. `28x_grapple-deliver.js`), spliced by `splice_anim_live.py` after `ANIM_LIVE` |
| Input lock: monotonic `_liftMinT`, wall-clock ceiling, never-silent tap (Lane 3 Fixes 1–3) | **New brick `tools/bricks-2k26/touch-deliver/`** | One spliced fragment + headless test; rides the SAME merge job + phone check as the anim-live kit |
| Strikes: hit-window crossing (Lane 2 Fix 1) | Anim-live kit | New small brick (e.g. `BANNON_STRIKE_WINDOW`) |
| Strikes: real 2K26 strike clips via seam, ANIM_LIVE v1.1 (Lane 2 Fix 2) | Anim-live kit | Extension of `BANNON_ANIM_LIVE` (`registerStrikeClips()` + match-load call) |
| Locomotion: `BANNON_LOCOMOTION` (Lane 4) | Anim-live kit | New brick alongside `BANNON_ANIM_LIVE`; STATE_CLIP `CAT` catalogue edit (L65841–65843) + `core.json` residency |
| Spinebuster decode + seam entry (Lane 1 Fix 4) | Anim-live kit (seam data update) | Separate decode task; wire proven first on `kyle-fletcher-scoop-slam` |
| Plain jab/cross/kick 2K26 extraction (Lane 2 follow-up) | Extraction batch (not this fix) | 5,890 banks unextracted; 25 button strikes keep procedural pose + Fix 1 until then |
| Deploy files (Lane 2 Fix 3) | Same merge job's file list | Spliced engine + 137 mod clip JSONs under `/bannon/assets/moves/2k26/clips-animit/` (live 404s them today) |

Lane 1's D1/D2/D3 fixes and Lane 3's Fixes 1–3 are the same repairs seen
from two angles — implement ONCE (in the touch-deliver brick for the
input/lock half, in the anim-live kit for the clip-wire half), not twice.

## 6. Proof (headless first, then live — done means visible in the live build)

Headless (extend `~/workspace/bannon-animations-live/test_anim_live_chain.cjs`,
do not replace it; Lane 1's `test_grapple_lane1.cjs` 31/31 and Lane 3's
`lift_harness.cjs` stay as regression tests, their checks flipped to fix
assertions):
- ZONE-fire in the carried state calls `grappleDeliver('signature')` and the
  fighter leaves `state='grab'` for `state='deliver'`.
- A press during the lift is buffered and delivers once `_liftMinT` hits 0;
  no-input hold auto-delivers within the timeout; stage-2 gate opens within
  `liftDur` sim-seconds in all lift cases A–G; at simulated 1 FPS the
  wall-clock ceiling opens the gate within 2.5 real seconds.
- Drive the real `poseAttack` phase math at sdt = 0.090 for all 25 STRIKE_MAP
  moves: `registerHit` fires 25/25 (baseline without the fix is 35/72).
- `registerStrikeClips()` registers the 5 stock strike motions in ANIM_LIB;
  chop plays via `playAnimClip` attacker-side. Refusal: plain jab with no
  decoded clip, and all 8 defs-only moves, produce no clip entry and no fake
  playback.
- `fire('kyle-fletcher-scoop-slam', attacker, receiver)` plays attacker AND
  receiver; `fire('<spinebuster-id>')` refuses until the decode lands.
- `BANNON_LOCOMOTION` brick loads; `buildThreeClip` builds WALK/RUN/IDLE;
  `stamp()` selects them by state/running and `stats().appliedBy` counts
  them; J_Root-delta → `x/z` moves the group exactly the clip's travel per
  cycle (no skate).

Live-match proof (phone, at the live link, after deploy — DONE only when seen):
- Spine buster: GRAB → position → hoist → carry with the forklift stick
  (walk + pitch/twist) → press ZONE ("DELIVER SLAM") → the spinebuster
  lands, opponent goes down, attacker recovers to idle; repeat with a face
  button pressed *during* the lift (buffered delivery) and with no further
  input (auto-delivery). Every tap produces immediate visible feedback.
- Jab / cross / kick each land damage (HP moves, announce + hit-stop +
  reaction visible) at the owner's frame rate, not just at 60 FPS. Corner
  chop plays the 2K26 chop; running lariat plays a 2K26 clothesline.
- Walk/run/idle read as real 2K26 gait with weight and stepping, not a slide.
  Record video; the owner must be able to see it at the live link.

## 7. Dependencies owned by other lanes (not fixed here)

- **Performance / FPS (separate lane running).** At <1 FPS the lift timer runs
  at 1/5–1/10 real speed (Lane 1) and sim time at ≤0.10× real time (Lane 3),
  which is why the swallowed press felt permanent and why strikes read as
  dead. The fixes above are designed not to depend on frame rate (buffering,
  wall-clock ceiling, crossing detection), but the *feel* still needs the
  performance fix. The ~5 min load is also the performance lane's.
- **2K26 spinebuster decode (Lane 1 Fix 4)** and **plain strike extraction
  (Lane 2 follow-up)** are decode tasks that gate the "real clip" half of
  the grapple/strike fixes, not the "it delivers / it lands" half.
- **VPW2 IK retarget + root-motion re-conversion** gates ANY VPW2 locomotion
  (Lane 4 phase 2). Do not block the 2K26 locomotion fix on it.
- **STATE_CLIP residency measurement** (`BANNON_STATECLIP.stats()` in a live
  match: are `GEN_WALK_FWD`/`BOX_IDLE` resident and applied at all?) — open
  measurement owed; decides whether the owner ever saw the existing
  STATE_CLIP path.
- Touch-button flakiness as a separate claim is CLOSED by Lane 3: the wiring
  is proven and the playtest itself proves taps reach `playerAttack`. Do not
  re-diagnose it as a touch bug.
