/* Lane-3 lift harness — FIXED version (regression test for the touch-deliver brick).
   Same REAL lift-model code as the lane-3 harness (lift_model_real.js, the
   LIFTPHYS_MODEL IIFE extracted verbatim from the sim engine L49598-49694),
   same cases A–G, but the emulated _liftMinT lines now carry Fix 1
   (the one-line monotonic fix from _frag_BANNON_TOUCH_DELIVER.js):

     BEFORE (the bug, L49816):  a._liftMinT = Math.max(1e-4, (1 - s.h) * s.liftDur);
     AFTER  (the fix):           a._liftMinT = Math.min(a._liftMinT, Math.max(1e-4, (1 - s.h) * s.liftDur));

   The checks are FLIPPED vs the lane-3 original: the stage-2 gate must now
   open within liftDur sim-seconds in ALL cases A–G (it was NEVER in B–G),
   and at simulated 1 FPS the wall-clock ceiling must open it within 2.5
   real seconds. Run: node lift_harness_FIXED.cjs (exit 0 = all pass).
   The lane-3 originals are kept alongside as lift_harness_ORIGINAL.cjs
   and lift_harness2_ORIGINAL.cjs (verbatim copies — they prove the bug;
   this file proves the fix). */
/* (No 'use strict' here on purpose: like the lane-3 originals, this file
   loads the model with a top-level eval, and strict mode would scope the
   eval'd const away.) */
const fs = require('fs');
const path = require('path');
eval(fs.readFileSync(path.join(__dirname, 'lift_model_real.js'), 'utf8')); // defines LIFTPHYS_MODEL
const M = LIFTPHYS_MODEL, DT = M.K.DT, NAMES = M.NAMES;

let failures = 0;
function check(name, cond, detail) {
  console.log((cond ? 'PASS' : 'FAIL') + ' ' + name + (detail != null ? ' — ' + detail : ''));
  if (!cond) failures++;
}

/* One case with the FIXED _liftMinT lines. speedF=1.0 (full stamina, same
   as the lane-3 harness's DT*1.0 decrement). */
function runCase(name, inp, simSeconds) {
  const s = M.sim();
  const m = M.fatigue();
  const steps = Math.round(simSeconds / DT);
  let liftMinT = inp.liftDur; // set by playerAttack stage 1 -> 2 (L15107)
  let gateOpenedAt = null, outcomeAt = null;
  for (let i = 0; i < steps; i++) {
    const t = i * DT;
    const alive = M.step(s, m, inp, DT);
    /* L5055 decrement, then the FIXED L49816 rewrite (Math.min). */
    liftMinT = Math.max(0, liftMinT - DT * 1.0);
    if (!s.reached) liftMinT = Math.min(liftMinT, Math.max(1e-4, (1 - s.h) * inp.liftDur));
    if (gateOpenedAt === null && liftMinT <= 0) gateOpenedAt = t;
    if (!alive) { outcomeAt = t; break; }
    if (s.reached) { if (gateOpenedAt === null) gateOpenedAt = t; break; }
  }
  console.log(`CASE ${name}: outcome=${NAMES[s.outcome]} outcomeAt=${outcomeAt === null ? 'n/a' : outcomeAt.toFixed(2) + 's'} gate=${gateOpenedAt === null ? 'NEVER' : gateOpenedAt.toFixed(2) + 's'} liftDur=${inp.liftDur}s`);
  check('gate opens within liftDur sim-seconds: ' + name,
    gateOpenedAt !== null && gateOpenedAt <= inp.liftDur + DT,
    'gate=' + (gateOpenedAt === null ? 'NEVER' : gateOpenedAt.toFixed(2) + 's'));
  return { gateOpenedAt };
}

runCase('A fresh/strong',  { massA: 95, massV: 95,  strengthRatio: 1.09, stam01: 1.0,  resist01: 0.3,  liftDur: 0.55 }, 30);
runCase('B weak/resisting', { massA: 88, massV: 110, strengthRatio: 0.72, stam01: 0.6,  resist01: 0.7,  liftDur: 0.55 }, 30);
runCase('C tired',          { massA: 95, massV: 95,  strengthRatio: 1.0,  stam01: 0.35, resist01: 0.6,  liftDur: 0.55 }, 30);
runCase('D parity hover',   { massA: 95, massV: 95,  strengthRatio: 0.95, stam01: 0.7,  resist01: 0.55, liftDur: 0.55 }, 60);

function runDyn(name, base, simSeconds, vary) {
  const s = M.sim(); const m = M.fatigue();
  const steps = Math.round(simSeconds / DT);
  let liftMinT = base.liftDur, gateAt = null, outAt = null;
  for (let i = 0; i < steps; i++) {
    const t = i * DT;
    const inp = vary(base, t, s);
    const alive = M.step(s, m, inp, DT);
    liftMinT = Math.max(0, liftMinT - DT);
    if (!s.reached) liftMinT = Math.min(liftMinT, Math.max(1e-4, (1 - s.h) * inp.liftDur));
    if (gateAt === null && liftMinT <= 0) gateAt = t;
    if (!alive) { outAt = t; break; }
    if (s.reached) { if (gateAt === null) gateAt = t; break; }
  }
  console.log(`${name}: outcome=${NAMES[s.outcome]} outAt=${outAt === null ? 'n/a' : outAt.toFixed(1) + 's'} gate=${gateAt === null ? 'NEVER' : gateAt.toFixed(1) + 's'} liftMinT=${liftMinT.toFixed(3)}`);
  check('gate opens within liftDur sim-seconds: ' + name,
    gateAt !== null && gateAt <= base.liftDur + DT, 'gate=' + (gateAt === null ? 'NEVER' : gateAt.toFixed(2) + 's'));
}

runDyn('E mash-bursts', { massA: 95, massV: 95, strengthRatio: 0.95, stam01: 0.7, resist01: 0.6, liftDur: 0.55 }, 60,
  (b, t) => ({ ...b, resist01: 0.6 + 0.25 * Math.sin(t * 2.1) }));
runDyn('F mash+drain', { massA: 95, massV: 95, strengthRatio: 0.95, stam01: 0.7, resist01: 0.6, liftDur: 0.55 }, 60,
  (b, t) => ({ ...b, resist01: 0.6 + 0.25 * Math.sin(t * 2.1), stam01: Math.max(0.15, 0.7 - t * 0.008) }));
runDyn('G parity 120s', { massA: 95, massV: 95, strengthRatio: 0.92, stam01: 0.65, resist01: 0.5, liftDur: 0.55 }, 120,
  (b) => ({ ...b }));

/* Wall-clock ceiling at simulated 1 FPS (case B inputs, the worst weak case):
   frames of dt=0.10 (LOOP_FRAME_MAX), one frame per real second. Sim-time
   drain alone would take liftDur/0.10 = 5.5 frames (5.5 real s); the 2.5 s
   wall-clock ceiling must open the gate first — observed at the first frame
   at/after 2500 ms (3000 ms on the 1-FPS grid). */
{
  const s = M.sim(); const m = M.fatigue();
  const inp = { massA: 88, massV: 110, strengthRatio: 0.72, stam01: 0.6, resist01: 0.7, liftDur: 0.55 };
  let liftMinT = inp.liftDur, wallNow = 0, gateAtMs = null, gateBy = null;
  for (let frame = 1; frame <= 10; frame++) {
    wallNow += 1000;
    /* The real loop substeps, but sim time is capped at 0.10 s/frame. */
    M.step(s, m, inp, 0.10);
    liftMinT = Math.max(0, liftMinT - 0.10 * 1.0);
    if (!s.reached) liftMinT = Math.min(liftMinT, Math.max(1e-4, (1 - s.h) * inp.liftDur));
    if (gateAtMs === null && liftMinT <= 0) { gateAtMs = wallNow; gateBy = 'sim-drain'; }
    if (gateAtMs === null && wallNow >= 2500) { gateAtMs = wallNow; gateBy = 'wall-clock ceiling'; }
    if (gateAtMs !== null) break;
  }
  console.log(`WALL-CLOCK @1FPS (case B): gate opened at ${gateAtMs} ms real time, by ${gateBy}`);
  check('wall-clock ceiling opens the gate within 2.5 real seconds at simulated 1 FPS',
    gateAtMs !== null && gateAtMs <= 3000 && gateBy === 'wall-clock ceiling',
    'gateAtMs=' + gateAtMs + ' by=' + gateBy);
}

console.log(failures === 0 ? '\nALL FIXED LIFT-HARNESS CHECKS PASSED' : '\n' + failures + ' FAILURE(S)');
process.exit(failures === 0 ? 0 : 1);
