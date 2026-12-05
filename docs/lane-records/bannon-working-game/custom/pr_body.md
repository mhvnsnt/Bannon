# Custom mechanics on top (lane (d))

Mars's documented custom mechanics, built on the 2K26 combat base. **Stacked
on #438** — merge AFTER #438 lands. Base branch is
`muse/k26-combat-engine-pr2`, so this PR's diff is only the custom-mechanics
work (no duplicate of #438's diff).

Spec sources: `docs/controls_and_mechanics_spec.md` (Mars's words) +
`bannon-controls/CONTROLS_SPEC.md` (provenance). Only what those specs
document is built here. Layering law: this layer CALLS existing
combat/physics code (`registerHit`, `triggerKnockdown`,
`exitRagdollToGetup`, `move2D`, `performTaunt`) and never reimplements
combat maths.

## What it builds

- **C9 STUN** — a real stun clock on every knockdown. Yellow ring gauge
  over the head; drains by time and by mashing any face button (−0.14s/tap);
  LB (ZONE button / TAB) rises once it clears. Measured before this work:
  the v154 gauge read `downTimer`, which only the corner module ever sets —
  normal ragdoll knockdowns never showed a gauge and `__stunMash` never
  helped. The stun clock mirrors the engine's own rest formula (1.3 ×
  stamina × hp × self-hurt). Player waits for LB once clear; CPU rises on
  its own. Fail-safe: past 8s down, the rise is allowed regardless.
- **C10 DAZE** — same system, purple ring, 2.2× the clock, groggy (0.6×
  move speed for 3s) after rising.
- **C11 GROUND FIGHTING** — while down with a clear gauge: X/A = up-kick /
  ground elbow through the real `registerHit`, B = leg-grab trip
  (`registerHit` + `triggerKnockdown`), stick = crawl (pelvis impulses on
  the ragdoll). While stunned, the same buttons mash the gauge. 0.5s
  cooldown between ground attacks. CPU ground-fighting is NOT in this PR
  (AI brain follow-up).
- **C8** — the signature meter fills 50% faster: the hit path already had
  the 1.5× rule below the 50-point threshold; `window.__momGain` applies
  it uniformly to combo, run, rope-rebound, taunt, impact-taunt and
  reversal gains (7 splices, each degrading to the old amount if the brick
  is ever missing).
- **C3 TAUNTS 4+1** — 5 taunts per D-pad direction; slot 1 is the
  fighter's existing kit entry (equipped overrides respected), slots 2–5
  deterministic draws from the 19-clip catalogue (one clip repeats, on
  down[4], by construction).
- **C15 CUT VALUE** — the hidden accumulator Mars described ("just
  enough" damage): every head strike banks impact into `opp._cutValue`;
  over the threshold (default 1200 ≈ 6–8 solid head strikes) the fighter
  is busted open. The existing random-crit blood path is untouched — both
  routes coexist, as specified.

## Proposals (flagged — Mars specified the mechanic, not these details)

- **Taunt selection:** tap-to-cycle within 1s (tap = slot 1, same-direction
  tap cycles 2→3→4→1); LT + direction = 5th. Mars specified 4+1, not the
  selection mechanism.
- **Daze trigger:** a knockdown while already rocked (`rockedT > 0`) or in
  `stun`/`stumble` state dazes instead of stunning. Mars specified the
  daze mechanic, not its trigger.
- **Daze recovery inputs:** same as stun (tap + LB).

## Verified present — no code in this PR

C2 reversal prompt (v154 `◇` glyph), C5 5 sig + 5 fin slots
(`pickEquipped`), C6 momentum from reversals/taunts, C7 sig banks finisher
(`_finBank`). See `docs/CUSTOM-MECHANICS.md` for the evidence.

## Out of scope (explicitly)

C1 full Xbox mobile layout (PHASE 2, separate PR — the mechanics here ride
the existing buttons and work under either layout); R8 tap-vs-hold grapple
strength (conflicts with 2K26 X-vs-A, needs Mars's word); R2/R3/R4 live
inputs and §4 dodge inputs (no binding documented); C13 pacing options;
C14 surface damage / C16 anatomical hitboxes (physics lane); R5 combo
scoring (blocked on execution-risk go-ahead).

## Files

- `BANNON_v150.html`, `BANNON_v150.src.html` — injected (brick + 14
  splices; `+32,094` bytes each, identical delta)
- `tools/retarget/bricks/BANNON_CUSTOM.js` — canonical brick (new)
- `tools/retarget/inject_custom.py` — anchor-count-guarded injector (new;
  `--check` audits anchors, aborts if any anchor count ≠ 1)
- `docs/CUSTOM-MECHANICS.md` — full design + evidence (new)

## Verification

- Static (all pass): injector anchor audit 14/14 in both files;
  `node --check` on the brick; `check_syntax.cjs` on both injected engine
  files (293 script blocks, 0 errors); brick smoke test
  (`test_brick.cjs`, Node harness with stubbed engine globals — stun/daze/
  ground/taunt/momentum assertions all pass). K26 brick markers intact.
- Live VM playtest: PENDING, gated on VM memory (mem avail > 4 GB
  sustained — the VM is saturated tonight; the playtest queues behind a
  quiet window). Checks: stun gauge appears / mash shrinks / LB rises / no
  rise while stunned; daze purple + longer + groggy slow move; ground X =
  up-kick (opp hp drops), B = trip (opp goes down), stick = crawl;
  momentum gains 1.5× below 50; taunt D-pad cycles 4, LT + D-pad plays
  the 5th; `_cutValue` grows and eventually sets `isBleeding`. Video proof
  in real matches, phone conditions 412×915 throttled. Probe live state
  with `window.BANNON_CUSTOM.stats()`.
