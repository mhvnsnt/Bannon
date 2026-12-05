// patch-analyze.cjs — builds fix/harness/analyze.cjs from the diagnosis analyzer.
// Changes: OUT -> evidence/after; PHASES += 'gore'; GT_CAL auto-detected from
// d(stateTime)/d(MV.gt) (the after-capture harness fixed the GT double-count,
// so the calibration should come out ~1.0 instead of the diagnosis's 1/6);
// root-motion + lag sections cover the gore phase too.
const fs = require('fs');
const { execSync } = require('child_process');
const SRC = '/home/hatch/workspace/bannon-movement/diagnosis/harness/analyze.cjs';
const DST = '/home/hatch/workspace/bannon-movement/fix/harness/analyze.cjs';
let s = fs.readFileSync(SRC, 'utf8');
function must(oldStr, newStr, label){
  if (!s.includes(oldStr)) throw new Error('PATCH MISSED: ' + label);
  s = s.replace(oldStr, newStr);
}

must(`const OUT = '/home/hatch/workspace/bannon-movement/diagnosis/evidence';`,
     `const OUT = '/home/hatch/workspace/bannon-movement/evidence/after';`, 'OUT');

must(`// GT CALIBRATION (measured 2026-11-20): MV.gt advances once per wrapper
// invocation, and Fighter.prototype.update is wrapped by ~6 nested layers
// (re-arm re-wraps after bricks re-wrap update), so MV.gt runs 6x the
// engine's real game time. Verified directly: d(stateTime)/d(MV.gt) = 0.167
// (n=46, median=mean). All time spans, speeds, cadences and lags below are
// divided/multiplied by GT_CAL to give REAL game-seconds. Error magnitudes
// (meters), angles and positions are unaffected.
const GT_CAL = 1 / 6;`,
`// GT CALIBRATION (auto-detected below): the after-capture harness fixed the
// MV.gt double-count (gt advances only in the outermost wrapper), so MV.gt
// should now BE real game time and the calibration should come out ~1.0
// (the diagnosis run needed 1/6). It is measured from the data itself —
// d(stateTime)/d(MV.gt) over consecutive P0 records in one state — and every
// time span, speed, cadence and lag below is converted with it. Error
// magnitudes (meters), angles and positions are unaffected.
let GT_CAL = 1;`, 'GT_CAL decl');

must(`const recs = loadJsonl(path.join(OUT, 'telemetry.jsonl'));
const aim = loadJsonl(path.join(OUT, 'aim.jsonl'));
console.log('records:', recs.length, ' aim:', aim.length);`,
`const recs = loadJsonl(path.join(OUT, 'telemetry.jsonl'));
const aim = loadJsonl(path.join(OUT, 'aim.jsonl'));
console.log('records:', recs.length, ' aim:', aim.length);
{
  const p0 = recs.filter(r => r.i === 0).sort((a, b) => a.gt - b.gt);
  const ratios = [];
  for (let i = 1; i < p0.length; i++){
    const a = p0[i - 1], b = p0[i];
    if (a.st !== b.st || a.stT == null || b.stT == null) continue;
    const dgt = b.gt - a.gt, dst = b.stT - a.stT;
    if (dgt > 0.001 && dst > 0.001 && dst < 1) ratios.push(dst / dgt);
  }
  ratios.sort((x, y) => x - y);
  if (ratios.length >= 10){
    GT_CAL = ratios[Math.floor(ratios.length / 2)];
    console.log('GT CAL auto-detected: d(stateTime)/d(MV.gt) median = ' + GT_CAL.toFixed(3) + ' (n=' + ratios.length + ')');
  } else {
    console.log('GT CAL: too few pairs (' + ratios.length + '), assuming 1.0 (fixed clock)');
  }
}`, 'GT_CAL detect');

must(`const PHASES = ['idle', 'walk', 'run', 'strike', 'grapple', 'getup'];`,
     `const PHASES = ['idle', 'walk', 'run', 'strike', 'grapple', 'gore', 'getup'];`, 'PHASES');

must(`for (const ph of ['strike', 'walk', 'run']){
  const rs = byPhaseClean[ph].p0;`,
     `for (const ph of ['strike', 'walk', 'run', 'gore']){
  const rs = byPhaseClean[ph].p0;`, 'lag phases');

// Root motion: add the gore entry after the strike entry.
must(`  // pelvis local X excursion during attacks (the clip/procedural pelvis target)
  out.rootMotion.strike.pelvisLocalX = stats(rs.map(r => (r.J && r.J.pelvis && r.J.pelvis.t) ? r.J.pelvis.t[0] : null));
}`,
`  // pelvis local X excursion during attacks (the clip/procedural pelvis target)
  out.rootMotion.strike.pelvisLocalX = stats(rs.map(r => (r.J && r.J.pelvis && r.J.pelvis.t) ? r.J.pelvis.t[0] : null));
  // GORE root motion: the Gore is a FLYING move — the root must travel.
  const gseq = byPhase.gore.p0;
  const gAtt = gseq.filter(r => r.st === 'attack');
  let gdx = 0, gdz = 0, gMaxR = 0;
  for (let i = 1; i < gseq.length; i++){
    if (gseq[i].st === 'attack' && gseq[i - 1].st === 'attack'){
      gdx += gseq[i].x - gseq[i - 1].x; gdz += gseq[i].z - gseq[i - 1].z;
    }
    gMaxR = Math.max(gMaxR, Math.hypot(gseq[i].x, gseq[i].z));
  }
  out.rootMotion.gore = { attackFrames: gAtt.length,
    rootDriftDuringGoreM: +Math.hypot(gdx, gdz).toFixed(3),
    maxRootRadiusM: +gMaxR.toFixed(3),
    attackMoveNames: [...new Set(gAtt.map(r => r.am).filter(Boolean))] };
}`, 'gore root motion');

must(`console.log('\\nGT CALIBRATION: real game-s = MV.gt / 6 (d(stateTime)/d(MV.gt)=0.167, n=46)');
console.log('Phase durations in REAL game-s: idle 0.53, walk 1.50, run 1.06, strike 1.41, grapple 2.02, getup 2.02');`,
`console.log('\\nGT CALIBRATION: real game-s = MV.gt * ' + GT_CAL.toFixed(3) + ' (auto-detected from d(stateTime)/d(MV.gt))');
console.log('Phase durations in REAL game-s:',
  PHASES.map(ph => { const o = out.phases[ph] && out.phases[ph].p0; return ph + ' ' + (o && o.realSpanS != null ? o.realSpanS : '-'); }).join(', '));`, 'summary line');

fs.mkdirSync('/home/hatch/workspace/bannon-movement/fix/harness', { recursive: true });
fs.writeFileSync(DST, s);
execSync('node --check ' + DST, { stdio: 'inherit' });
console.log('wrote', DST, s.length, 'bytes, syntax OK');
