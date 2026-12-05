# Physics freeze — investigation (2026-11-22, movement lane)

## The defect (showcase lane, TEST_REPORT.md)
~11.5 s after the bell, on fighter contact: Rapier throws
`recursive use of an object detected which would lead to unsafe aliasing
in rust` (16,536x) then `memory access out of bounds` (701x).
`Fighter.update` stops entirely (frozen at 5,312 calls). Fighters freeze
mid-pose, hp never changes, no clips play. Render loop keeps drawing the
frozen scene at 50-55 fps. Run with NO contact: ZERO errors.
Evidence: ~/workspace/bannon-showcase-match/docs_showcase/TEST_REPORT.md,
evidence/showcase_report.json (17,237 pageErrors), evidence_finish/.

## Error timeline (from showcase_report.json)
- "recursive use" first at t=108.7s, ~520-550 per 10s (~53/s, ~1/frame),
  through t=422.8s. "memory access out of bounds" starts t=422.8s (same
  moment recursive stops), 701x through t=437.2s.
- Probes: TOXIN frozen (x=-2.169, z=-0.495, hp=9343.3, state attack)
  identically from t=112.6 to t=436.7.

## Code analysis (v3 deploy /var/www/bannon-v3/BANNON_v150.html)
- The engine has NO Rapier query/forEach calls (no intersectionPairs,
  contactPairs, castRay, forEachCollider). Rapier usage = world.step +
  body methods (setLinvel/applyImpulse/translation/linvel) + joint
  create/remove.
- The game loop calls `window.BPHYS.step(...)` with NO try/catch
  (~line 16301). BPHYS.step runs w.step() (up to 5 substeps at 1/120).
  The ropes brick wraps w.step (applySprings before, recoverRopes
  after — both try/catch-wrapped; the REAL step is NOT wrapped).
- Fighter.update IS try/catch-wrapped at its call site (line 16360),
  so its throws are caught (logged via __logErr, not pageErrors).
- stepGrapple (called unwrapped after BPHYS.step) only calls Rapier
  via _dropLink (all try/catch-wrapped). _breakGrip = _dropLink + plain
  JS. physStrike / visceralImpact / launchSlam: all Rapier calls
  individually try/catch-wrapped + outer try/catch. coupleRopes
  (winning def): try/catch-wrapped, NO Rapier calls (pure verlet).
  updateRopes: pure JS. updateFX / updateArenaAnim: no Rapier calls.
- CONCLUSION: the ONLY unwrapped per-frame Rapier call is world.step().
  The throw is INSIDE the Rapier step => the world's joint set holds a
  corrupt joint (one whose two body handles resolve to the SAME body,
  so the solver borrows it twice). The step throws on the first substep
  each frame (~1/frame), the exception kills the rest of update()
  (Fighter.update never reached => counter frozen), the render loop
  (separate) keeps drawing. Fits ALL the evidence.
- Joint creation sites: buildKD J() (15534), buildAR Jj() (15644),
  linkGrab (15795) — all use DISTINCT segment pairs (no self-joint at
  creation). So a valid joint must become corrupt LATER (handle reuse
  after a body removal is the prime suspect — stepAR rebuilds the
  ragdoll (dropAR + buildAR) when pelvis-to-anim > 1.4 m, which a
  grapple drag can trigger mid-hold; the _links entry then holds stale
  joint wrappers whose handles Rapier may reuse for new joints).
- linkGrab itself is try/catch-wrapped (a throw there is a console
  warning, NOT a pageError) — it cannot be the per-frame thrower.

## Repro attempts (VM, v3 deploy, pageerror WITH STACK)
- freeze-repro.cjs (#1): default Bannon vs Viper, teleport together
  0.5m post-bell, AI live, 120s. NO-REPRO: 0 errors, fighters drifted
  to 1.94m (f1 whiffing attacks from range), uc kept rising.
- freeze-repro2.cjs (#2): same + re-teleport every 5s (0.3m) + direct
  BPHYS.linkGrab(f0,f1) post-bell. NO-REPRO: linkGrab->true (joints
  created cleanly, dropped by stepGrapple within ~15s — states not
  grappling), 180s point-blank contact + strikes landing, 0 errors.
  => Contact + grapple + strikes (Bannon/Viper) does NOT reproduce it.
- freeze-repro3.cjs (#3): FAITHFUL showcase — Locomotive scaffold +
  BANNON_SHOWCASE_MATCH.play({demo:true}), AI vs AI, arena BUC, ring
  2k/led-apron (GLB trimesh ring), crowd 2k. NO-REPRO: 0 errors, 180s
  of real combat (incl. a knockdown + getup), uc kept rising. The AI
  never closed to grapple range on its own (dist 1.9-2.6m).
- freeze-repro4.cjs (#4): #3 + Slow 4G (375 KB/s, 100ms) + CPU 2x
  throttling (CDP). NO-REPRO: 0 errors. Bell at play+32s (matches the
  showcase's run-3 timing — throttling worked). Fighters stayed
  3.38-3.48m apart (AI never closed). Throttling alone doesn't do it.
- freeze-repro5.cjs (#5): #3 + FORCED sustained contact (re-teleport
  to 0.3m every 5s, AI live). RUNNING (VM pid 1106938).
- SHOWCASE PROBE DETAIL (t=112.6, 4s after first error): TOXIN state
  attack, x=-2.169, z=-0.495, hp 9343.3, hasModel=false (procedural);
  LOCOMOTIVE state stumble, x=-1.31, z=-0.349, hp 11941, hasModel=
  false. Dist ~0.87m. The freeze hit during a STRIKE + STUMBLE
  reaction, NOT a grapple (no grab/grabbed states). updateCalls frozen
  at 5312 from the first probe through the last (t=436.7).

## Refuted hypotheses
- Mid-match model-load rebuild: freeze at +11.5s, models load ~+120s.
- Rope joints: the ropes brick has NO createImpulseJoint (springs are
  force-based, not joints). Rope chains cannot corrupt the joint set.
- Two worlds / world swap: __bpw is never reset (single assignment);
  only one `new RAPIER.World`. No world-swap aliasing.
- Mid-match ring rebuild: fitToRing() is MANUAL-ONLY (panel button
  onclick) — never called automatically. No mid-match rebuildRing.
- linkGrab as the thrower: linkGrab is try/catch-wrapped (its throws
  are console warnings, not pageErrors) AND repro #2 called it
  directly (linkGrab->true, clean create + clean drop, 0 errors).
- Facepaint / perf bricks: no Rapier calls at all.
- Throttling alone: repro #4 (throttled) was NO-REPRO (no contact).

## Repro #5 — NO-REPRO (2026-11-22 ~04:18Z)
`freeze-repro5.cjs`: #3 (faithful showcase, Toxin vs Locomotive, AI vs AI)
+ FORCED sustained contact (re-teleport to 0.3 m every 5 s, AI live).
VM run, 297 s total. MENU 85.1 s, BELL 98.9 s (play+8 s), STAGE 104 s.
Samples: f0 attack / f1 stumble → **f1 grabbed with link=true at t=156 s
(a real grapple link active)**, dist held 0.3–0.4 m throughout. Final:
`{"verdict":"NO-REPRO","frozen":false,"totalErrs":0,"errCounts":{},
"firstErrorT":null}` — updateCalls kept rising (uc=674 at t=297 s), hp
changing, 180 s of forced point-blank contact with strikes + a real
grapple, ZERO Rapier errors. Local copies: `repro/freeze-5/`
(log.txt + freeze_report.json).

## Standing conclusion (after #5 — all 5 repros NO-REPRO)
The throw is inside world.step() (the only unwrapped per-frame Rapier
call) — the world's joint set holds a corrupt joint. HOW a valid joint
becomes corrupt is still unproven from code reading: all joint creators
use distinct pairs, all removals are via removeRigidBody (auto-cleanup)
or _dropLink's caught removeImpulseJoint. **The freeze does NOT
reproduce from contact + grapple + strikes alone** (5/5 NO-REPRO across
Bannon/Viper and Toxin/Locomotive, throttled and unthrottled, natural
and forced contact, direct linkGrab and AI grapples). The trigger is
more specific — candidates: a particular move/clip completing (a throw
or finisher), the procedural-placeholder + Slow 4G model-load race
(models load ~+120 s under throttling, after the freeze at +11.5 s —
timing argues against it), or a state my runs never reached (rope
bounce, ring-out, a specific AI decision). **Next step: force specific
moves (cycle grapples/throws via direct calls) or re-run with the exact
showcase timing. Do NOT declare the freeze fixed without a repro.**

## PR #273 startGrab wrap bug — FIXED (2026-11-22 ~04:20Z)
The pull-in coordinator flagged it; fixed on the #273 branch.
`src/modules/BANNON_ACTIVERAGDOLL.js` `wrapGrabs()` assumed a defender
argument: `Fighter.prototype.startGrab = function(d){ dockReceiver(this,
d); ... }`. But the engine's `startGrab`/`startGroundLift` take NO
arguments (v3 engine lines 10477/10513) — they resolve the defender via
`this.opponent()` and every call site passes zero args — so `d` was
ALWAYS undefined and dockReceiver silently no-op'd (its `!d` guard):
**the whole grapple-docking feature was dead on arrival.** Same bug in
the watchdog re-wrap. Fix (commit `bc9c6933` on `muse/weapons-physics`,
verified byte-identical on origin): resolve the defender via
`this.opponent()` in a `_dockTarget(a, maxDist)` helper, guarded by the
range check (1.6 m grab / 1.9 m lift) + attacker/defender state checks
so a FAILED grab does not teleport the receiver for nothing; the lift
wrap targets the DOWNED opponent (startGrab rejects them). Verified:
`node --check` clean, 7/7 guard-logic checks pass (in-range/out-of-range/
no-opponent/grappling/downed/invuln/no-opponent-method).

## Freeze-repro follow-up (2026-11-21 23:23 – 2026-11-22 01:30 EST)

### REPRODUCED — Run 7 (freeze-repro7.cjs, move cycling, unthrottled)
991× `recursive use of an object…`, first error bell+18 s (bell 45.8 s,
play+4 s). uc frozen at 32. NO scripted move ever executed (all 3 grab
attempts failed — f0 in `attack`, AI-controlled) — the freeze happened
during pure AI combat. f1 was on the APRON at t=57.4 s. Stack: `w.step`
(engine 68463, ropes wrapper) → `Object.step` (BPHYS.step, 15759) →
`loop` (16301), through Rapier 0.14.0 WASM [1747]/[1749]/[554].
Report: `/home/ubuntu/bannon-movement-probe/repro/freeze-7/freeze_report.json`.

### Freeze rate: 2 in 16 runs (~12.5%)
Showcase run 2 + Run 7 froze. 14 no-repros: movement lane #1–#5,
Runs A/B (exact showcase, throttled + forced contact), Runs 8/9
(instrumented move cycling), Run 10 (AI-vs-AI instrumented),
Runs 11a/b/c (3 parallel AI-vs-AI), Run 13 (rebuild-mid-grapple +
ring-out), Run 14 (self-joint).

### Ruled OUT as triggers (all empirical)
- Specific moves: all 9 deliver types × 3 grip positions (Run 9).
- Throttling alone, forced contact alone (Runs A/B).
- AR rebuilds without a grapple (Run 9: 5 forced rebuilds).
- **Rebuild DURING a grapple** (the prime suspect): 6× executed,
  victim + attacker (Run 13) — grip joint survives rebuilds, no freeze.
- **Ring-out / ringToss** (never unlinks): 2× executed (Run 13), no freeze.
- AI-vs-AI config (Run 10), low tick rates (11a/b/c at 0.4–0.9/s).
- **Self-joint — DEAD.** Run 14 deliberately created a self-joint
  (body1 === body2, confirmed by wrapper log). 60 s: 0 Rapier errors,
  uc advanced to 548. Rapier drops self-joints gracefully. The standing
  "corrupt joint" theory is wrong for self-joints. No self-joints are
  ever created in normal play (3,000+ joint ops, 0 self-creations).

### Mechanism PROVEN — Run 15 control
The game loop (built 16301) runs `BPHYS.step(dt)` first, then
`stepGrapple`, ropes, `Fighter.update` — NO try/catch around
`BPHYS.step`. A throw in `world.step()` kills `Fighter.update` for
that frame; if it recurs every frame, the game freezes permanently.
Run 15 control (deliberate throw injected into `w.step()` every call):
uc froze at 166 permanently (30 s confirm 166→166), 724 throws, 0
caught, with the EXACT same stack as the real freeze.

### FIX VERIFIED — Run 15 fix mode
A try/catch around `BPHYS.step` (mimicking the engine patch): 203
throws injected, 203 caught, 0 Rapier errors, uc advanced 186→566,
fighters kept fighting. The game SURVIVES a persistent Rapier throw.
Patch: see `FREEZE_FIX.md` (BANNON_v150.src.html line 14375, built 15759).
Caveat: verified against a DELIBERATE throw, not a natural freeze
(no instrumented run produced one). The fix prevents the freeze
MECHANISM; if the natural freeze is an infinite loop inside Rapier
rather than a throw, it won't help — but the observed evidence
(16,536 thrown errors + `Fighter.update` stopped) matches the throw
mechanism exactly.

### Instrumentation (for any future freeze)
- Joint wrapper: shadows `w.createImpulseJoint`, logs every create
  with body handles + caller stack, detects self-joints by object
  identity (handles are denormal f64 bit patterns — never compare
  them). Cap 800 ops.
- Enumeration: `world.impulseJoints.forEach` (`.raw` is the raw field,
  NOT `.rawSet`; `world.forEachImpulseJoint` does NOT exist in 0.14.0).
- Install polls for `__bpw` (Run 11a's single-attempt install failed
  with 'no-world-yet' under parallel load).
- Harness files: `freeze-repro{6,7,8,9,10,13,14,15}.cjs`.

### Other findings
- Timestep mismatch (pre-existing): Rapier default timestep 1/60,
  BPHYS counts each `w.step()` as 1/120 — the world runs 2× BPHYS's
  bookkeeping. Worth fixing separately (set `world.timestep = 1/120`).
- Non-ragdoll `down` state has no getup path (base defect, also noted
  by the Toxin lane as "rollup pin + no-exit down").
- `_releaseSlam` ringToss branch never calls `unlink()` — stepGrapple
  cleans the stale entry next frame (<1-frame staleness, not corrupting).
- CHOKESLAM-position delivers consistently fail to release within 20 s
  (slamPending stuck) — separate grapple bug.

## Next steps
1. **Apply the FREEZE_FIX.md patch** to `BANNON_v150.src.html` (line
   14375) and rebuild/deploy. The fix is verified; the freeze mechanism
   is proven. The natural trigger remains unidentified (~12.5% rate,
   no instrumented run has frozen) — the fix is defensive, not a root
   cause fix.
2. Long-term: upgrade Rapier from 0.14.0 (likely a solver edge case);
   set `world.timestep = 1/120`; consider world rebuild on persistent
   caught throws (see FREEZE_FIX.md follow-ups).
3. Keep the instrumented harness — if a natural freeze ever recurs
   with the fix in place, the joint wrapper will capture the
   corrupting call.
