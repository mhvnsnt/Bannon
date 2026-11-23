# Bannon playability — LANE 2: strikes do not fire

Date: 2026-11-23. Owner playtest 2026-11-23 ~07:49 EST (live build, phone PWA):
strikes do not work at all — no strike ever lands or plays. Grapple can start
(spine buster lift works). This lane traces the strike path in the real engine
code and names the exact drops. No push / merge / redeploy done here.

Standing rule applied (owner 2026-11-23, AGENTS.md): 2K26 first — the real 2K26
animation is the base layer for every move; the owner's physics/mechanics build
on top. Never replace the base 2K26 animation with a stand-in, never skip it.

## Sources read (line numbers below are the spliced engine unless marked "live")

- `~/workspace/bannon-animations-live/BANNON_v150.animlive.html` (6,447,335 B,
  sha ea566b3e…) — the anim-live spliced engine.
- `~/workspace/bannon-append-wire/sim/repo/BANNON_v150.html` (6,139,515 B,
  sha 8405236a) — the append sim engine (base).
- Live build fetched 2026-11-23 12:52 GMT: `http://132.145.194.139/bannon/BANNON_v150.html`
  — HTTP 200, 5,614,597 B, Last-Modified 2026-11-22 16:49:46 GMT,
  sha256 cb20104b3f5313ac6cca4bdb8cc1bb73f1859137f78256b4b730e61d02698d5c.
  Core line numbers are IDENTICAL in live and spliced for every function cited
  (startAttack 6178, poseAttack dispatch 5389, playAnimClip 34959,
  __resolveMoveClip 56142, clips brick 82373). Differences: live has clips
  brick v1.0.0 (spliced: v1.1.0), live has ZERO hits for `BANNON_ANIM_LIVE`
  and ZERO hits for `4662` (the chop). Live DOES contain playAnimClip (8 hits),
  __resolveMoveClip (15), __studioClip (13), __combatClipFor (6),
  BANNON_CLIPS2K26 (6), STRIKE_MAP (5), hookFbx (2), act-btn (22),
  playerAttack (38).
- Clips manifest (234 rows): `~/workspace/bannon-modded-move-packs/landing/stage/assets/moves/2k26/clips-animit/clips-manifest.json`.
- Seam + shim fragments in `~/workspace/bannon-animations-live/`.

## 1. The strike path, end to end (it is structurally intact — no stub, no missing function)

```
touch .act-btn[data-btn=jab|cross|kick|special]  (live HTML: one button each
      + block, grab; data-btn values verified in the live file)
  -> setupInput() press handler  (bound in init(), line ~20313; touchstart
     {passive:false} + mousedown -> playerAttack(kind))
  -> playerAttack(kind)  line 14997
       - BANNON_PHASE gate: combatActive() false + breakout() false => press eaten
         (same gate as grab; grapple worked, so the gate was open in the playtest)
       - state==='grabbed' => struggle path (returns, no strike)
       - perch/midrope/rebound => dive path (returns)
       - grappling => grapple branch (returns)
       - opp down => grounded branch -> p.startAttack(m)  line ~14985
       - opp in corner => corner branch -> p.startAttack(cm)  line 15218
       - apron split => apron branch -> p.startAttack(am)  line 15234
       - running/rebound => running branch -> p.startAttack(rm)  line 15256
       - else STRIKE_MAP (lines 14898-14902) -> set.find(m=>m.name===want)
         from getMoves(_pKey) (line 3660) -> p.startAttack(m)  line 15355
  -> Fighter.prototype.startAttack(move)  line 6178 (base)
       + wrappers, all fall through for a standing player strike:
         24512 recovery-lock (v133: no lock for player while stamina holds),
         32240 v93 running swap, 32314 brick-54 intent gate,
         35347 brick-55, 39678 input-buffer/punch-buffer, 44039 dirty-tactics
       base sets state='attack', attackData=move, attackPhase=0. NO playAnimClip call.
  -> loop() 16281: frameDt clamped to LOOP_FRAME_MAX=0.10, substepped at
     LOOP_STEP_MAX=0.05; fighters updated per substep with sdt = dt*SIM_PACE
     (SIM_PACE default 1.8) — _loopStep line 16408: f.update(sdt)
  -> Fighter.update -> updateProcedural -> case 'attack': poseAttack(dt)  line 5389
  -> Fighter.prototype.poseAttack(dt)  line 6212
       - hit registration (see Drop 1)
       - clip resolve: __resolveMoveClip -> m.clip -> __studioClip -> studioApplyClipPose
         (see Drop 2); if no clip, procedural kinetic-chain pose below it
       - p >= 1 -> endAttack()  line 6607 -> state='idle'
  -> registerHit(attacker, move)  line 12297 -> applyDamage (only if the hit window fires)
  -> AI strikes use the same path: updateAI (13437) -> f.startAttack(...) (13259, 13299, 13343)
```

Evidence the input side works: the owner DID start a grapple, and grab routes
through the same `.act-btn` press handler and the same `playerAttack()` (kind
`'grab'` -> `p.startGrab()`). So a press can reach `playerAttack`. The strike
failure is downstream of input. The separately reported "fight buttons don't
tap/respond on touch" (flaky touch delivery) is NOT proven from static code and
belongs to the playability lane to prove on the phone; this lane does not claim it.

## 2. DROP 1 — landing: the hit window is a containment test, and at the owner's frame rate the phase steps clean over it

`poseAttack` registers the single hit only inside a phase window (lines ~6315-6325):

```js
} else if (p >= 0.42 && p <= 0.58 && !this.hitLanded) {
    this.hitLanded = true;
    ... registerHit(this, m);
}
```

Multi-hit moves (`m.hits[]`) are the same shape with even narrower windows:
`p >= _h.t && p <= _h.t + 0.10`.

Phase advance (lines ~6255-6270, exact formulas):

```js
spd = (0.5 + m.speed/100 * 1.6) * stamF * (m._loaded?0.78:1) * vary.spd * ...
phaseStep = dt * spd * 2.2 * _adr * _crash * (attackPhase>0.55 ? vary.recover*STRIKE.recover : 1)
```

`dt` here is `sdt` = substep dt x SIM_PACE 1.8. At the owner's <2 FPS the loop
clamps every frame to 0.10 s and substeps at 0.05 s, so `sdt = 0.09` per substep
and `phaseStep ≈ 0.198 * spd` per substep. The window is 0.16 wide.

Measured by simulating the exact formulas for all 25 STRIKE_MAP moves
(speeds parsed from the moveset objects in the engine) at vary.spd 0.88 / 1.0 / 1.14:

- At 60 FPS (sdt = 0.030): **25/25 strikes land the window.** The chain works at full rate.
- At the owner's rate (sdt = 0.090): **35/72 land (~49%).** It is a coin flip,
  and the fastest, most-mashed buttons are the worst:
  - FIRE JAB (speed 92): lands 1/3 — samples 0.344/0.687, 0.39/0.781, 0.445/0.89
  - LEO CROSS (74): lands 0/3 — samples 0.293/0.587, 0.333/0.667, 0.38/0.76
  - LOW KICK (74): lands 0/3. PUSH KICK (80): lands 0/3. PISTON JAB (96): 1/3.
  - Slow strikes (speed <= 55) land most of the time; fast strikes systematically whiff.
- With a real 2K26 clip attached, the CLIP_RATE branch (lines ~6245-6270) sets
  `phaseStep = dt * spd / _play` with `_play` clamped to [0.34, 1.50] — for the
  2.3 s chop `_play` = 1.50, steps shrink to ~0.06–0.12, and **all four sampled
  strikes land even at sdt = 0.090**. A real clip fixes landing reliability as
  a side effect — but the crossing fix below is still the correct repair; do not
  rely on clip rate.

On top of the window, `registerHit` (12297) adds its own gates: opponent must be
roughly in front (`dot > 0.35`) and inside reach (1.45 punch / 1.85 kick, scaled
by BANNON_REACH). A strike whose window IS sampled can still whiff on range —
but the window skip alone explains "no strike ever lands" for the buttons the
owner presses most. Note the AI hits the same window, so AI strikes half-whiff
at this frame rate too.

## 3. DROP 2 — animation: NO decoded 2K26 clip ever plays for a button strike

Four separate clip routes exist. Every one is dead or unproven for the 25
STRIKE_MAP strikes:

1. **ANIM_LIB / playAnimClip route — dead.** `window.ANIM_LIB` starts empty
   (line 34854); it is only filled by manual FBX/GLTF import through the
   Brick-53 panel. `playAnimClip(categoryKey)` (34959) silently returns when no
   entry matches (`if(!entry){ return; } // no clip — procedural takes over`).
   `playAnimForAttack` (35039) has **zero callers** in the engine and returns
   immediately unless `fighter.useAnimBridge` is true; the only setter is the
   Brick-53 panel checkbox (35192), default off. The `setState` bridge maps
   `attack: null // handled by playAnimForAttack()` (35013) — handled by a
   function nothing calls.
2. **FBX hook route — cannot fire for moveset strikes.** The moveset-creator
   `hookFbx` (39841) fires `playAnimClip` only if
   `mv.source==='FBX' && mv.animKey`. Moveset strikes carry neither field —
   e.g. FIRE JAB (3558) is a plain stat object:
   `{ name:"FIRE JAB", cat:"STRIKE", limb:"LEFT JAB", traj:"STRAIGHT",
     height:"HIGH", power:30, speed:92, style:"BOXING", follow:"RESET STANCE" }`.
   No `clip`, no `animKey`, no `source` on any of the 25.
3. **Anim-live seam route — never invoked for button strikes, and it does not
   cover them.** The shim's `patchStartAttack` intercepts only
   `mv.animKey` starting `MOD_` or `mv.modMoveId`; nothing in `playerAttack`
   ever sets either on a strike. `BANNON_ANIM_LIVE.registerAll()` /
   `.fire()` have **zero callers** in the engine — only the headless test calls
   them. `registerAll` is never called at match load. And the 27 seam moves are
   signature/finisher-slot mod moves (suplexes, powerbombs, Rainmaker family),
   not the 25 everyday button strikes. Even after the anim-live deploy, pressing
   jab still goes through the procedural pose + STUDIO path, not a 2K26 clip.
4. **STUDIO / combat_clip_map route — unproven post-fix, and wrong-shaped.**
   `__resolveMoveClip` (56142) -> `__combatClipFor` (50850, fetches
   `assets/moves/combat_clip_map.json` — live, HTTP 200) -> `__studioClip`
   (17912) -> `studioApplyClipPose`. The engine's own measurement
   (lines 17905-17908): "72 moves fired, __combatClipFor resolved a name for
   them, 285 clips were resident, and withClip / residentWhenFired were BOTH
   ZERO. Not one capture played." That measurement predates the KEY-form
   resolver fix; **no post-fix measurement exists in the code**. The prefetch
   (`BANNON_PREFETCH_COMBAT`) only arms when NOT fighting, and the lazy
   `loadClipFor` inside `poseAttack` (6344) loads the clip AFTER the move has
   already played ("next rep plays the real mocap"). And the map's picks are
   wrong-shaped for the moves — live `combat_clip_map.json` (130 entries):
   FIRE JAB -> `ALTERNATINGFOREARMS`, LEO CROSS -> `COMBO_PUNCH`,
   BODY KICK -> `DROP_KICK__1_`, HEAD KICK -> `DROP_KICK`,
   LOW KICK -> `HURRICANE_KICK`, SUPERMAN PUNCH -> `ILLEGAL_ELBOW_PUNCH`.
   A body kick mapped to a dropkick is a stand-in, not the 2K26 base layer —
   per the owner's rule it must NOT be treated as the fix.

The clips brick itself (v1.1.0, line 82373) is explicit: it "never touches
loadClipFor or STUDIO.clips, so an unretargeted clip can never reach a match by
accident" — its 234 landed clips can only reach a match through the anim-live
shim's `buildThreeClip` -> ANIM_LIB path.

The ONLY 2K26 clip proven live in a match is the chop: motion 4662,
'Reach - Chop', clip `17926A6CD2694320` (138 frames, 2.3 s) — `clipCatalog()`
line 88189: `liveInMatch: [{ clip: 4662, name: 'Reach - Chop', note: 'only
2K26 clip proven live in a match' }]`. Locomotion holds a real 2K26 stance from
frame 0 of it (line 83942). That proof record is NOT in the live build at all
(live grep for `4662`: 0 hits).

So what the owner sees on a strike press is, at best, the procedural
kinetic-chain pose for 2–3 rendered frames at 1 FPS — and half the time not
even the hit. Nothing that reads as a 2K26 strike ever plays.

## 4. DROP 3 — deploy: the mod-pack clip files are 404 on the live server

Live-server probes (2026-11-23):

| URL under `/bannon/` | Result |
|---|---|
| `assets/moves/combat_clip_map.json` | 200 (16,215 B) |
| `assets/moves/2k26/clips-animit/clips-manifest.json` | 200 (35,662 B) |
| `assets/moves/2k26/clip-joint-hashes.json` | 200 |
| `assets/moves/2k26/move-clip-linkage.json` | 200 (3,500,441 B) |
| `assets/moves/2k26/clips-animit/17926A6CD2694320.json` (chop, stock) | 200 (479,180 B) |
| `assets/moves/2k26/clips-animit/5D8F564640B81344.json` (punch reversal, stock) | 200 (531,133 B) |
| `assets/moves/2k26/clips-animit/3F4D42E950B75DE4.json` (Coup De Grace 2, mod) | **404** |
| `assets/moves/2k26/clips-animit/44702D8ACFA6B6F9.json` (CDG2 receiver, mod) | **404** |
| `assets/moves/2k26/clips-animit/D58757125E448A96.json` (Rope Walk, mod) | **404** |

The clips brick fetches `assets/moves/2k26/clips-animit/<HASH>.json`
(`loadClipAnim`, line 82512) and returns `{ok:false, reason:'fetch-failed'}` on
404. So even the anim-live shim, deployed as-is, would play ZERO mod moves on
live: the 137 mod clip JSONs are not on the server. Stock clip JSONs ARE there.
The deploy must include the mod clip JSONs (RECORD.md already lists them as
part of the deploy; this probe confirms why).

## 5. What exists vs what is missing (do not invent clips)

Decoded 2K26, landed in the 234-row manifest (53 motions). Stock strike-relevant:

| Motion | Move | Clips | Usable for |
|---|---|---|---|
| 4662 | Reach - Chop | 1 | corner chop |
| 11704 / 18152 / 11706 | Sliding Clothesline 1 / 2, Kneeling Clothesline | 5 / 10 / 3 | running lariat |
| 54 | Running Forearm vs Apron | 5 | apron / running forearm |
| 132 / 133 | Corner Front Breaker - Right Elbow to Head / Rear Kneeling Breaker - Back Elbow to Gut | 4 / 4 | corner elbows |
| 130 | Supine Upper Breaker - Kick to Head | 4 | grounded kick |
| 40 / 825 / 23–27 | Punch reversal, Kick Reversal - Holding Foot, Ground Reversals | 6 / 16 / 5 | reversals (NOT button strikes) |
| 65535 | Entrance 8407 body | 1 | entrance, not combat |

Mod-pack strike-ish, decoded in the seam (27 total; the rest are
suplexes/powerbombs/slams/dives): Rainmaker / Rainmaker 2–5 (lariat),
Raintrigger / Raintrigger 2 (knee), Remigiri, Threetrigger, Overwatch,
CX '02, Resident Evil, Gourdbuster + Knee Strike 2, Helluva Kick/Blue Thunder
Bomb Combo. These are signature/finisher slots, not button strikes. FK-paired
receiver exists for ONE move only: Coup De Grace 2 (+ Rope Walk, same receiver
44702D8ACFA6B6F9) — `FK_RECEIVERS` in the seam fragment.

Defs-only (8, refused, never faked): middle-rope-bomaye, military-press-gts,
project-angle, sacred-silence, saiba-express, sandie-driver-3,
standing-lawn-dart, switchblade-combo.

**MISSING — no decoded 2K26 clip exists for ANY of the 25 everyday button
strikes.** No plain jab, cross, hook, uppercut, body/head/low kick, knee, or
elbow clip is in the landed set. `clipCatalog()` (88189): 11,372 clip-map rows
census; 5,890 banks not yet extracted; 29 of 78 banks undecoded per RECORD.md.
The 25 button strikes need an extraction batch before they can have a 2K26
base layer. Until then the honest behavior is: procedural pose + working hit
registration (Fix 1), and a real 2K26 clip only where one truly exists
(Fix 2) — never a chop standing in for a jab, never a STUDIO baked clip
standing in for a 2K26 kick.

Note the shape of the opportunity: `playerAttack` ALREADY has the branches
whose positions match the stock clips that DO exist — corner (15164-15218),
running/rebound (15236-15256), grounded (15136-15194), apron (15221-15234).
The fix wires real clips into those existing branches; it does not invent new
moves.

## 6. The concrete fix

### Fix 1 — hit-window crossing detection (immediate, engine patch)

File: `BANNON_v150.html`, `Fighter.prototype.poseAttack`, lines ~6212-6330
(the hit-registration block after the phase advance).

Change the containment tests to crossing tests. Record `prevPhase` before
`this.attackPhase` advances, then:

```js
// single hit: was `p >= 0.42 && p <= 0.58 && !this.hitLanded`
if (!this.hitLanded && prevPhase < 0.42 && p >= 0.42) { this.hitLanded = true; ... registerHit(this, m); }
// multi-hit: was `p >= _h.t && p <= _h.t + 0.10 && !this._hitFlags[_hi]`
if (!this._hitFlags[_hi] && prevPhase < _h.t && p >= _h.t) { ... }
```

One fire per contact, same as today at 60 FPS (a 0.42 crossing happens exactly
once per swing); at any frame rate the contact can no longer be stepped over.
Keep the range/facing gates inside `registerHit` untouched. This is the fix
that makes strikes LAND. It does not change what plays.

### Fix 2 — route real 2K26 strike clips through the anim-live seam (ANIM_LIVE v1.1)

File: the anim-live shim (`_frag_BANNON_ANIM_LIVE.js` / `BANNON_ANIM_LIVE.html`),
same seam pattern as the 27 mod moves (resolve -> `buildThreeClip` ->
`playAnimClip`), extended, not replaced:

1. `registerStrikeClips()` — same `buildThreeClip` path, registering the
   landed stock strike motions in ANIM_LIB under `STRIKE_` keys:
   chop 4662 -> `17926A6CD2694320`; clotheslines 11704 / 18152 / 11706;
   running forearm 54; corner elbows 132 / 133; grounded kick 130.
   Attacker-only (these are solo strikes; no receiver is FK-evidenced for them).
2. Wire the existing `playerAttack` branches to carry the clip: when the corner
   branch builds `'KNIFE-EDGE CHOP · CORNER'`, attach the chop clip hash;
   running branch `'RUNNING LARIAT'` -> clothesline hash; apron running
   forearm -> 54; corner elbow variants -> 132/133; grounded kick -> 130.
   The shim's `patchStartAttack` (or a `playerAttack`-level resolver — same
   file) plays it via `playAnimClip` when the hash is present, exactly like
   `MOD_` moves today.
3. **Call `registerAll()` + `registerStrikeClips()` at match load.** Today
   nothing calls them — hook into `startFight`/`startRound` (or the first
   `_loopStep` in `fight` state). Without this the registration never happens
   and Fix 2 is dead on arrival, same as the current shim.
4. REFUSE where no clip exists: the 25 plain button strikes keep the
   procedural pose + Fix 1 hit registration until their 2K26 clips are
   extracted. No mapping a jab to the chop, no STUDIO baked clip as a stand-in.
   The 8 defs-only mod moves stay refused, as today.

### Fix 3 — deploy the files the wire needs (same merge job's file list)

- The spliced engine (live is stale: clips brick v1.0.0, no anim-live).
- The 137 mod clip JSONs under `/bannon/assets/moves/2k26/clips-animit/`
  (live 404s them today; stock clips are already 200).
- Follow-up, NOT this lane: extract the plain jab/cross/hook/uppercut/kick
  2K26 clips (5,890 banks unextracted) so the 25 button strikes get a real
  base layer.

## 7. How it is proven

Headless first (extend `test_anim_live_chain.cjs`, same node-vm pattern as the
anim-live chain test):

- Drive the real `poseAttack` phase math at sdt = 0.090 for all 25 STRIKE_MAP
  moves and assert `registerHit` fires 25/25 (crossing detection). Baseline
  without the fix is 35/72 — the test must fail before, pass after.
- Assert `registerStrikeClips()` registers the 5 stock strike motions in
  ANIM_LIB and `fire()`/the patched `startAttack` plays the chop via
  `playAnimClip` attacker-side.
- Assert refusal: a plain jab with no decoded clip, and all 8 defs-only moves,
  produce no clip entry and no fake playback (procedural pose + hit only).

Then live-match proof (phone, at the live link, after deploy):

- In a real match, jab / cross / kick each land damage (HP moves, announce +
  hit-stop + reaction visible) at the owner's frame rate, not just at 60 FPS.
- Corner chop plays the 2K26 chop; running lariat plays a 2K26 clothesline.
  Record FPS alongside — the proof is only valid at the frame rate the owner
  actually plays at.

## 8. Merge-job bucket

**Anim-live kit: `tools/bricks-2k26/anim-live/`** — the owner's Q4 decision
(all animations go to main; the kit folder is `tools/bricks-2k26/anim-live/`).
Both fixes land there, no new top-level location:

- Fix 1 as a new small brick in that kit (a `poseAttack` patch brick in the
  same pattern as the other patch bricks, e.g. `BANNON_STRIKE_WINDOW`).
- Fix 2 as ANIM_LIVE v1.1 (extension of the existing shim in the same kit).
- Fix 3 (mod clip JSONs) rides the same merge job's file list.

The plain jab/cross/kick 2K26 extraction is a follow-up extraction batch, not
part of this lane's bucket.

## 9. Open items for other lanes (not this lane's findings)

- Touch-button flakiness ("fight buttons don't tap/respond on touch") — the
  dispatch exists in live and grab proves a press can reach `playerAttack`;
  proving touch delivery on the phone is the playability lane's job.
- 0 FPS stalls and the ~5 min load — performance lane; at 0 FPS no strike
  code runs at all, which is a different failure from the two drops above.
- Grapple delivery failing after the lift — separate lane (delivery path);
  noted only because the owner reported it alongside strikes.
