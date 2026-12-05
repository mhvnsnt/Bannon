# Rapier Freeze — Defensive Fix (VERIFIED)

**Date:** 2026-11-22 ~01:30 EST
**Status:** Fix verified in a controlled experiment (Run 15). Ready to apply to the engine source.
**Applies to:** `BANNON_v150.src.html` line 14375 (BPHYS.step), built file line 15759.

---

## The freeze (what it is)

~11.5 s after the bell (showcase run 2) or bell+18 s (repro Run 7), Rapier's
`world.step()` starts throwing `recursive use of an object detected which
would lead to unsafe aliasing in rust` every frame (16,536×), then
`memory access out of bounds` (701×). `Fighter.update` stops entirely
(frozen at 5,312 calls). Fighters freeze mid-pose, hp never changes, no
clips play. The render loop keeps drawing the frozen scene at 50–55 fps.

**Rate:** 2 freezes in 16 runs (~12.5%). Intermittent, early-match, during
AI combat. No instrumented run has frozen, so the exact corrupting call
has NOT been identified.

## The mechanism (PROVEN by Run 15 control)

The game loop (built file line 16301) runs `BPHYS.step(dt)` FIRST, then
`stepGrapple()`, ropes, and `Fighter.update`. There is NO try/catch around
`BPHYS.step`. When `world.step()` throws, the exception propagates up
through the loop, `Fighter.update` never runs for that frame, and if the
throw recurs every frame (a persistent corrupt Rapier state), the game
freezes permanently.

Run 15 control proved this: injecting a deliberate throw into
`world.step()` on every call froze uc at 166 permanently (30 s confirm:
uc 166 → 166), with the EXACT same stack as the real freeze
(`w.step` → `Object.step` (BPHYS.step) → `loop`).

## What the trigger is NOT (all ruled out empirically)

- **Self-joint — DEAD.** Run 14 deliberately created a self-joint
  (body1 === body2, confirmed `self: true` by the wrapper log). 60 s of
  observation: 0 Rapier errors, uc kept advancing (548 at bell+60.8).
  Rapier handles self-joints gracefully (the joint was gone from the set
  by the end — Rapier drops it). The standing "corrupt joint" theory is
  wrong, at least for self-joints.
- **Specific moves** — all 9 deliver types × 3 grip positions cycled (Run 9),
  no freeze.
- **Rebuild mid-grapple** (the prime suspect) — 6× executed, victim + attacker
  (Run 13), no freeze. The grip joint survives rebuilds.
- **Ring-out / ringToss** (never unlinks) — 2× executed (Run 13), no freeze.
- **Throttling, forced contact, low tick rate, AI-vs-AI config** — all ruled
  out (Runs A, B, 10, 11a/b/c). Parallel runs at 0.4–0.9 updates/s did not
  freeze.
- **No self-joints are ever created in normal play** — 3,000+ joint ops
  across instrumented runs, 0 self-creations.

The remaining likely cause is a Rapier 0.14.0 WASM solver edge case
(a rare internal state, not a game-side joint bug). Upgrading Rapier is
the long-term fix; the try/catch below is the immediate defensive fix.

## The fix (VERIFIED by Run 15 fix mode)

Wrap the `w.step()` call inside `BPHYS.step` in try/catch. On a throw:
catch it, count it, log the first 3 (avoid console spam), drop the
accumulated time debt, and break out of the substep loop for this frame.
The game loop then proceeds normally (stepGrapple, ropes, Fighter.update
all run). A persistent Rapier throw becomes dropped physics frames
instead of a permanent freeze.

### Patch — `BANNON_v150.src.html` line 14375 (built file line 15759)

**BEFORE:**
```js
  function step(dt){ const w=window.__bpw; if(!w) return; _acc+=dt; let n=0; while(_acc>1/120 && n<5){ w.step(); _acc-=1/120; n++; } }
```

**AFTER:**
```js
  function step(dt){ const w=window.__bpw; if(!w) return; _acc+=dt; let n=0; while(_acc>1/120 && n<5){ try{ w.step(); }catch(e){ window.__rapierStepErrs=(window.__rapierStepErrs||0)+1; if(window.__rapierStepErrs<=3) console.warn('[BPHYS] world.step threw (caught, frame skipped):', e && e.message); _acc=0; break; } _acc-=1/120; n++; } }
```

### Verification (Run 15, VM, v3 deploy)

| Mode | Throws injected | Caught | uc over 60 s | Result |
|------|----------------|--------|--------------|--------|
| control (no try/catch) | 724 | 0 | frozen at 166 (30 s confirm: 166→166) | **FROZEN** — mechanism proven |
| fix (try/catch) | 203 | 203 | 186 → 566, fighters kept fighting, hp changing | **SURVIVED** — fix verified |

The fix wrapper is a no-op in normal operation (it only activates when
a throw happens), so it cannot break a working game. The fix run's
fighters fought normally for 60 s with the wrapper installed.

**Caveat:** the fix was verified against a DELIBERATE throw (injected
into `world.step()`), not against a natural Rapier freeze — no
instrumented run has produced a natural freeze to test against. The fix
is verified to prevent the freeze MECHANISM (a throw in `world.step()`
killing `Fighter.update`). If the natural freeze has a different
mechanism (e.g., an infinite loop inside Rapier rather than a throw),
the fix will not help — but the observed evidence (16,536 thrown errors
+ `Fighter.update` stopped) matches the throw mechanism exactly.

## Follow-ups (not part of this fix)

1. **Upgrade Rapier** from 0.14.0 to a newer version (0.15+/0.16+/0.17+)
   — the long-term fix if this is a solver bug. Needs API-compat review.
2. **Set `world.timestep = 1/120`** — BPHYS counts each `w.step()` as
   1/120 but Rapier's default timestep is 1/60, so the world runs 2×
   BPHYS's bookkeeping. A real bug (not the freeze cause), worth fixing
   separately.
3. **World rebuild on persistent throws** — if `__rapierStepErrs` climbs
   past a threshold (e.g., 60 consecutive caught throws = ~1 s of dead
   physics), rebuild the world from scratch. More complex, needs care.
4. **Keep the instrumented harness** (`freeze-repro10.cjs` / `freeze-repro13.cjs`)
   — if a natural freeze ever recurs with the fix in place, the joint
   wrapper + enumeration will capture the corrupting call.

## Evidence

- Run 7 repro report: `/home/ubuntu/bannon-movement-probe/repro/freeze-7/freeze_report.json`
- Run 13 (rebuild-mid-grapple + ring-out): `.../repro/freeze-13/freeze_report.json`
- Run 14 (self-joint does NOT freeze): `.../repro/freeze-14/freeze_report.json`
- Run 15 control (mechanism proven): `.../repro/freeze-15-control/freeze_report.json`
- Run 15 fix (fix verified): `.../repro/freeze-15-fix/freeze_report.json`
- Harness files: `~/workspace/bannon-movement/fix/freeze-repro{6,7,8,9,10,13,14,15}.cjs`
- Full investigation record: `~/workspace/bannon-movement/fix/FREEZE_INVESTIGATION.md`
