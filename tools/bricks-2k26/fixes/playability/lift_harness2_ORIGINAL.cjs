// Follow-up: dynamic inputs like the real game (victim mashing bursts -> resist
// oscillates; lifter stamina drains while holding). Does the lift sim ever fail
// to terminate? Real code again, verbatim model.
const fs = require('fs');
eval(fs.readFileSync('/tmp/lift_model_real.js', 'utf8'));
const M = LIFTPHYS_MODEL, DT = M.K.DT, NAMES = M.NAMES;

function runDyn(name, base, simSeconds, vary) {
  const s = M.sim(); const m = M.fatigue();
  const steps = Math.round(simSeconds / DT);
  let liftMinT = 0.55, gateAt = null, outAt = null;
  for (let i = 0; i < steps; i++) {
    const t = i * DT;
    const inp = vary(base, t, s);
    const alive = M.step(s, m, inp, DT);
    liftMinT = Math.max(0, liftMinT - DT);
    if (!s.reached) liftMinT = Math.max(1e-4, (1 - s.h) * inp.liftDur);
    if (gateAt === null && liftMinT <= 0) gateAt = t;
    if (!alive) { outAt = t; break; }
    if (s.reached) { if (gateAt === null) gateAt = t; break; }
  }
  console.log(`\n${name}: t=${s.t.toFixed(1)}s h=${s.h.toFixed(3)} peakH=${s.peakH.toFixed(3)} L=${s.L.toFixed(3)} overT=${s.overT.toFixed(2)} reached=${s.reached} outcome=${NAMES[s.outcome]} outAt=${outAt===null?'never':outAt.toFixed(1)+'s'} gate=${gateAt===null?'NEVER':gateAt.toFixed(1)+'s'} liftMinT=${liftMinT.toFixed(3)}`);
}

// E: victim mashing in bursts (resist oscillates 0.35..0.85), lifter mid-stamina.
runDyn('E mash-bursts', { massA:95, massV:95, strengthRatio:0.95, stam01:0.7, resist01:0.6, liftDur:0.55 }, 60,
  (b,t) => ({ ...b, resist01: 0.6 + 0.25*Math.sin(t*2.1) }));
// F: same but stamina draining while holding (stam01 0.7 -> 0.2 over 60s).
runDyn('F mash+drain', { massA:95, massV:95, strengthRatio:0.95, stam01:0.7, resist01:0.6, liftDur:0.55 }, 60,
  (b,t) => ({ ...b, resist01: 0.6 + 0.25*Math.sin(t*2.1), stam01: Math.max(0.15, 0.7 - t*0.008) }));
// G: near-parity, steady, long horizon — the dead-band candidate.
runDyn('G parity 120s', { massA:95, massV:95, strengthRatio:0.92, stam01:0.65, resist01:0.5, liftDur:0.55 }, 120,
  (b) => ({ ...b }));
