# Bannon gameplay patch — browser proof steps

Build under test: `bannon_gameplay.html` = copy of `BANNON_v150.html`
(prefix byte-identical, verified) + `gameplay_patch.js` injected at EOF
(marker `<!-- BANNON_GAMEPLAY_PATCH p0-1 -->`). Local only, not uploaded.

Verified before proof: `node --check` passes on `gameplay_patch.js` and on
the script extracted back out of the injected HTML (extracted == source);
stub harness exercised every branch: null-attacker guard, legacy PIN →
startPin reroute, AI pin, AI submission → TAP OUT → declareWinner,
AI finisher (momentum spent), AI signature (bank +1), rescaled retreat.
That is logic proof, NOT on-screen proof — steps below are the gate.

## Setup
Asset paths are relative (`assets/...`): serve from a root that has the
packed `assets/` tree beside the file (Bannon-play root as `index.html`,
or local server with both), same as mspawn proof. Opening from
`bannon-pack/` alone loads the shell with placeholder models.

## Proof sequence (exact)
1. Open served page. Console: `[BANNON_GAMEPLAY] p0-1 live ...` and
   `BANNON_GAMEPLAY.stats()` returns counters at 0. Screenshot menu.
2. **AI tries to win (pin):** QUICK FIGHT → default fighters → FIGHT →
   START MATCH. Let the AI beat you down / stand still and take damage
   until your HP bar is under ~45%, get knocked down near the AI.
   EXPECT: AI walks to you and covers — pin meter + referee count
   (ONE! TWO!!), tap ZONE in the green to kick out. Screenshot mid-count.
   Console: `BANNON_GAMEPLAY.stats().pinAttempts >= 1`.
3. **AI submission + tapout finish:** rematch, take damage to ~50% with
   one limb worked (or keep playing until AI locks a hold on you down).
   EXPECT: SUBMISSION meter; if you don't escape in the green zone the
   hold lands and the match ENDS — "TAP OUT", winner menu for the AI,
   in a normal 1v1 (not SUBMISSION match type). Video this.
   Console: `stats().subAttempts >= 1`, `stats().tapouts >= 1`.
4. **Player submission finish (same rule both ways):** rematch, beat AI
   down, ZONE next to downed AI (no down-direction) = submission.
   Let it land. EXPECT: TAP OUT + you win the normal match.
5. **AI finisher/signature:** longer match — when AI momentum hits 50 it
   may fire its named signature (announce banner, banks a finisher);
   at 100/banked with you under ~65% it fires the named FINISHER
   (banner + knockdown). Screenshot banner. Console: `stats().finishers`.
6. **Rescaled retreat:** beat AI under ~28% HP while it is standing.
   EXPECT: AI shifts defensive (Philly Shell), backs off / circles,
   sometimes bails outside for a breather under ~22% — instead of
   fighting at full aggression to 0. Console: `stats().retreats > 0`.
7. **AI vs AI (fastest full-loop check):** character select → set both
   sides AI/CPU if the menu offers it (engine: p1Control/p2Control
   'AI' sets both isPlayer=false, L18651), start, watch hands-off.
   EXPECT: match ends by pin 3-count, tapout, or KO — with at least
   one pin attempt before the finish. Video the finish.
8. **Null-attacker guard:** no visible step (thumbtack/vehicle/slip hits
   previously threw mid-damage). Console after a hardcore/weapons match:
   `stats().nullAttackerGuards` counts guarded hits; no red
   `Cannot read properties of null` errors from applyDamage.

## Pass / fail
- PASS: steps 2 + 3 (or 7) seen on screen: AI pin count and a tapout
  finish in a normal match, counters matching.
- FAIL named plainly if: no console banner, AI never covers a downed
  low-HP opponent (check `stats()` — attempts 0 = decision never fired;
  attempts >0 but no meter = startPin legal() gate refused, check
  in-ring/falls-count), landed submission only does damage, or red
  errors from the patch brick.
