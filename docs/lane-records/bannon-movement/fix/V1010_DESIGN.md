# v1.0.10 design (DRAFT — do not build until probe #2 lands)

## Status
- v1.0.9 (gate-transition reset: zero _mvRootV, drop _mvSup, 1000ms settle)
  staged RAGGED (2026-11-21 21:54Z, repro/v1.0.9/). The reset FIRED
  (gateResets: 2) — stale entrance state is NOT the mechanism.
- Probe #1 (repro/probe-v109/): supD ~3.7-3.9m at staging for BOTH
  fighters (even the standing one); standing pelvis body moving at
  4.4 m/s; govClamps 227. Missed the bell (samples 3-7s apart).
- Probe #2 (probe2-knockdown.cjs, page-side 500ms recorder, full XYZ)
  will discriminate between the two mechanisms below. Waiter
  wait-probe2.sh (deadline 01:26:48Z) launches it on load1<20 +
  memavail>=2500MB x3.

## Mechanism candidates (both fit the bisect: full RAGGED, balance-off
## CLEAN, rootff-off CLEAN, footpin-off RAGGED)

### A. Runaway feedback (rootFF nullifies balance; legs absorb it)
- impulseBalance pushes the pelvis toward support AND the legs the
  opposite way (Newton's third law, -pelImp/2 each).
- rootFF OVERWRITES pelvis velocity toward rv every frame (40%/frame
  blend via setLinvel) — the pelvis CANNOT move toward the support,
  so the pelvis-support error never closes and balance keeps firing
  max impulses. The legs absorb opposite impulses every frame -> feet
  slide/fly away -> support moves -> error persists/grows -> tip-over.
- rootff-off CLEAN: pelvis free to follow the shove, error closes,
  negative feedback. balance-off CLEAN: no impulses at all.
- Engine fact: in RK_BODY mode updateActiveRagdoll NEVER runs
  (stepAR is the alternative) — _arV is maintained ONLY by stepAR's
  sync-from-Rapier (0.26m/frame rate limit, snap if >=1.0m); the
  pelvis-only >2.0m re-seed check doesn't run either.
- PROBE #2 SIGNATURE: feet start NEAR the pelvis at the bell (~1m,
  entrance-pose offset) and DIVERGE over the next ~2s while the pelvis
  stays put; govClamps climb steeply after the bell.

### B. Phantom support (stale/misplaced _arV feet from the start)
- _arV feet are metres from the pelvis AT THE BELL (lagging after
  entrance teleports, or frame-mismatched), so balance shoves toward
  a support that was never under the body.
- PROBE #2 SIGNATURE: feet ALREADY ~3.7m from the pelvis in the
  first post-bell records, before the layers could have moved them;
  _arV feet far from animJoint feet AND from Rapier pelvis.

## Fix candidates (build the one probe #2 names; both are small)

### Fix A1 — reorder: rootFF BEFORE impulseBalance in postUpdate
- Currently balance applies its impulse, then rootFF overwrites the
  pelvis velocity (last writer wins for the physics step). Reordered,
  balance's impulse is the final word each frame: the pelvis moves
  toward support, the error closes, the loop is negative feedback.
- One-line-order change (+ comment). Risk: rootFF still damps 40% of
  the balance correction on the NEXT frame — the error closes slower,
  but it closes. If the probe shows divergence is FAST (<1s), pair
  with A2.
- Node test: none meaningful (order is a live property); the live
  repro is the test.

### Fix A2 — make rootFF additive (impulse) instead of overwrite
- Replace setLinvel with applyImpulse((rv - v) * mass * gain): both
  layers add, nothing overwrites. Preserves rootFF's damping (rv=0
  bleeds velocity) and drive (rv>0 accelerates the pelvis).
- Bigger behavior change than A1; try A1 first.

### Fix B — support-validation guard in impulseBalance
- Skip the impulse when the support point is implausibly far from the
  pelvis body: supD = |support - pelvisBodyXZ| > 1.5m. Legit max
  ~1.3m (slide pose); phantom ~3.7m. Clean separation.
- Same class as the badVal guards (never feed a poisoned body).
- Log via badVal('balance-support-far', ...) + count in stats
  (ST.supSkips). Re-seed _mvSup on skip so no stale velocity builds.
- Node test: add a selfTest check on the guard predicate with a fake
  support/pelvis pair (far -> skip, near -> act).

## Verdict bar (unchanged)
Stage-only repro on the full build: CLEAN + selfTest 27/27 (v1.0.9's 5
new checks stay) + gate {combatLive:true, gate:true}. RAGGED or
UNKNOWN = no landing. If Fix A1 alone stages CLEAN, ship A1; if the
probe shows BOTH signatures (feet start far AND diverge), ship A1+B.

## Verdict (2026-11-22 ~01:20Z — AFTER v1.0.10 was built + verified)
**Fix B is REFUTED as implemented.** probe2/v1.0.10 (66 records) + 2
loaded runs B (31) + C (15): ALL CLEAN, but **supSkips = 0 in all four
v1.0.10 VM runs** — the guard NEVER fired. The probe data explains why:
`arPel` === `rapPel` (mean diff 0-2.4 cm over 128 samples with both
present; max 0.61 m) — `_arV` is synced FROM Rapier (stepAR), so the
`_arV` feet and the Rapier pelvis are ALWAYS coherent when both exist,
and the guard's supD can never reach the 1.5 m threshold. The "phantom"
(arFeet vs animPel, 3-9 m) is an ANIMATION desync, not what the guard
measures. The v1.0.10 CLEANs are timing nondeterminism, NOT proof.
The guard is RETAINED in v1.0.11 as a safety net (it can only fire if
`_arV` ever genuinely diverges from Rapier by >1.5 m) — harmless, and
its node selfTest checks still pass.

**Hypothesis A (order-fight) is the mechanism, confirmed in code.**
postUpdate ran `impulseBalance` FIRST (pelvis += dv toward support,
capped 1 m/s dv/frame) and `rootFeedforward` SECOND
(`pelB.setLinvel` OVERWRITES the pelvis velocity, blending 40% x af
toward `rv`). So rootFF wiped 40% of balance's impulse every frame;
the pelvis could never close the support error; balance fired max
impulses forever; the legs took the opposite impulses every frame;
the body tipped. Either layer alone is absorbable (bisect:
balance-off CLEAN, rootff-off CLEAN); together they fight. rootFF
runs when `inMatch` with NO grounded check (returns early only if
`rootFF<=0`, `f.ragdoll`, or `speed<0.2`).

## v1.0.11 (Fix A1 — the reorder) — BUILT 2026-11-22 ~01:30Z
Run `rootFeedforward` BEFORE `impulseBalance` in postUpdate, so
balance's impulse is the final word each frame (the pelvis actually
moves toward the support and the error closes). footPin stays last
(it cleans up the legs after balance). Fix B guard retained.
Node: 22/22 math + 9/9 gate PASS. VM verification 4/4 CLEAN
(repro A/B/C + probe2; selfTest 30/30, gate OK, gateResets 2, errs 0).
KEY mechanism datum (probe2/v1.0.11, 70 records): both fighters
ragdolled 38.7-58.0s (entrance) and GOT UP at t=58.0, 5.4s BEFORE the
bell (63.4s) — v1.0.9 stayed ragdolled 13s PAST the bell (getup
t=100.6). The reorder lets the getup complete during the entrance.
Decisive test = LOCAL repro (the slow local machine reproduces RAGGED
for v1.0.8/v1.0.9); VM runs don't reproduce the knockdown reliably.
Local repro v1.0.11 (01:36Z) CRASHED on renderer OOM (load 27,
memavail 1.64GB) — no verdict; waiter relaunched for a later window.
