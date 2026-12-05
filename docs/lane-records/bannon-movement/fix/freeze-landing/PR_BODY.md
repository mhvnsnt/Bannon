# Freeze fix: try/catch around Rapier `world.step()` in `BPHYS.step`

**The freeze is reproduced, its mechanism is proven, and this fix is verified.**
The showcase match froze ~11s after the bell (and repro Run 7 froze at bell+18s):
Rapier's `world.step()` starts throwing `recursive use of an object…` every frame,
`Fighter.update` stops entirely, and the fight never resumes.

## Mechanism (PROVEN, Run 15 control)

The game loop runs `BPHYS.step(dt)` first, then `Fighter.update` — with NO
try/catch around `BPHYS.step`. A throw in `world.step()` kills `Fighter.update`
for that frame; if it recurs every frame, the game freezes permanently.
Injecting a deliberate throw into `w.step()` froze the update counter at 166
permanently, with the exact same stack as the real freeze.

## The fix (VERIFIED, Run 15 fix mode)

One line in `BPHYS.step` (line 15773 in both files): wrap `w.step()` in
try/catch. On a throw: count it, log the first 3 (no console spam), drop the
accumulated time debt, break out of the substep loop for this frame. The game
loop then proceeds normally — a persistent Rapier throw becomes dropped physics
frames instead of a permanent freeze.

| Mode | Throws injected | Caught | Update counter over 60s | Result |
|------|----------------|--------|-------------------------|--------|
| control (no try/catch) | 724 | 0 | frozen at 166 | **FROZEN** — mechanism proven |
| fix (try/catch) | 203 | 203 | 186 → 566, fighters kept fighting | **SURVIVED** — fix verified |

The wrapper is a no-op in normal operation (it only activates when a throw
happens), so it cannot break a working game.

## Caveat (honest)

Verified against a DELIBERATE throw injected into `world.step()`, not a
natural freeze — no instrumented run produced one. The fix prevents the freeze
mechanism; if the natural freeze were an infinite loop inside Rapier rather
than a throw, it would not help. The observed evidence (16,536 thrown errors
+ `Fighter.update` stopped) matches the throw mechanism exactly.

The natural trigger is still unidentified (2 freezes in 16 runs, ~12.5%).
Ruled out empirically: self-joints (Rapier drops them gracefully — the
"corrupt joint" theory is dead), rebuild mid-grapple, ring-out/ringToss,
specific moves, throttling, forced contact, low tick rates.

## What this PR changes

- `BANNON_v150.src.html` — 1 line (the `w.step()` call inside `BPHYS.step`)
- `BANNON_v150.html` — the same 1 line, spliced (not rebuilt: the BPHYS
  module is inlined byte-identically into the dist, verified by region diff,
  and a full rebuild would pull in the pre-existing ~2,920 lines of
  src/dist drift that the reconcile lane owns)

Nothing else changes. `node --check` passes on the enclosing script block
and on the patched line alone. No secrets in the change.

## Not in this PR (follow-ups from FREEZE_FIX.md)

- Rapier upgrade from 0.14.0 (long-term fix if this is a solver bug)
- `world.timestep = 1/120` (pre-existing mismatch: BPHYS counts each step
  as 1/120 but Rapier defaults to 1/60 — the world runs 2x bookkeeping)
- World rebuild on persistent throws

Full record: `~/workspace/bannon-movement/fix/FREEZE_FIX.md` +
`FREEZE_INVESTIGATION.md` (Runs 6–15).
