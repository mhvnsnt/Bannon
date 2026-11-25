// Headless proof for Lane 3: drives the REAL lift-model code extracted verbatim
// from bannon-append-wire/sim/repo/BANNON_v150.html (lines 49598-49694,
// BANNON_LIFTPHYS_MODEL_BEGIN..END), plus a faithful emulation of the two
// _liftMinT lines that gate playerAttack stage 2 (update L5055 decrement,
// stepLift L49816 rewrite) and the stage-2 gate itself (playerAttack L15113).
const fs = require('fs');
const src = fs.readFileSync('/tmp/lift_model_real.js', 'utf8');
eval(src); // defines LIFTPHYS_MODEL
const M = LIFTPHYS_MODEL, DT = M.K.DT, NAMES = M.NAMES;

function runCase(name, inp, simSeconds) {
  const s = M.sim();
  const m = M.fatigue();
  const steps = Math.round(simSeconds / DT);
  let liftMinT = 0.55; // set by playerAttack stage 1 -> 2 (L15107), liftDur 0.55
  let gateOpenedAt = null, outcomeAt = null;
  for (let i = 0; i < steps; i++) {
    const t = i * DT;
    const alive = M.step(s, m, inp, DT);
    // --- per-frame emulation (one game frame = 0.05s game time, 6 substeps) ---
    // Fighter.update L5055 decrements, then stepLift L49816 rewrites while stage2 && !reached.
    // Emulated here per substep-equivalent: decrement then rewrite.
    liftMinT = Math.max(0, liftMinT - DT * 1.0);
    if (!s.reached) liftMinT = Math.max(1e-4, (1 - s.h) * inp.liftDur);
    if (gateOpenedAt === null && liftMinT <= 0) gateOpenedAt = t;
    if (!alive) { outcomeAt = t; break; }
    if (s.reached) { if (gateOpenedAt === null) gateOpenedAt = t; break; }
  }
  console.log(`\nCASE ${name}: sr=${inp.strengthRatio} stam01=${inp.stam01} resist01=${inp.resist01} liftDur=${inp.liftDur}`);
  console.log(`  sim t=${s.t.toFixed(2)}s h=${s.h.toFixed(3)} peakH=${s.peakH.toFixed(3)} L=${s.L.toFixed(3)} overT=${s.overT.toFixed(2)} teeter=${s.teeter.toFixed(2)} maxTeeter=${s.maxTeeter.toFixed(2)}`);
  console.log(`  reached=${s.reached} outcome=${NAMES[s.outcome]} (${s.outcome}) outcomeAt=${outcomeAt===null?'never':outcomeAt.toFixed(2)+'s'}`);
  console.log(`  _liftMinT pinned at=${liftMinT.toFixed(4)}  playerAttack stage-2 gate opened: ${gateOpenedAt===null?'NEVER in '+simSeconds+'s':gateOpenedAt.toFixed(2)+'s'}`);
  return { s, gateOpenedAt };
}

// A: fresh strong lifter, compliant victim — the lift the code was tuned for.
runCase('A fresh/strong',  { massA:95, massV:95, strengthRatio:1.09, stam01:1.0,  resist01:0.3, liftDur:0.55 }, 30);
// B: weaker lifter vs heavy resisting victim.
runCase('B weak/resisting', { massA:88, massV:110, strengthRatio:0.72, stam01:0.6, resist01:0.7, liftDur:0.55 }, 30);
// C: tired lifter, fresh victim (owner had already fought / low stamina).
runCase('C tired',          { massA:95, massV:95, strengthRatio:1.0,  stam01:0.35, resist01:0.6, liftDur:0.55 }, 30);
// D: near-parity hover — L oscillates around 1, h in the dead band.
runCase('D parity hover',   { massA:95, massV:95, strengthRatio:0.95, stam01:0.7,  resist01:0.55, liftDur:0.55 }, 60);
