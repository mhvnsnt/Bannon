// analyze.cjs — movement-diagnosis analysis over capture telemetry.
// Reads evidence/telemetry.jsonl + aim.jsonl + capture_report.json, writes
// evidence/analysis.json + prints a human-readable summary.
// All time is GAME time (sdt accumulated in-page); all lag in game-seconds.
const fs = require('fs');
const path = require('path');
const OUT = '/home/hatch/workspace/bannon-weapons-physics/physics/evidence/after';

// GT CALIBRATION (auto-detected below): the after-capture harness fixed the
// MV.gt double-count (gt advances only in the outermost wrapper), so MV.gt
// should now BE real game time and the calibration should come out ~1.0
// (the diagnosis run needed 1/6). It is measured from the data itself —
// d(stateTime)/d(MV.gt) over consecutive P0 records in one state — and every
// time span, speed, cadence and lag below is converted with it. Error
// magnitudes (meters), angles and positions are unaffected.
let GT_CAL = 1;

function loadJsonl(f){
  if (!fs.existsSync(f)) return [];
  return fs.readFileSync(f, 'utf8').split('\n').filter(l => l.trim()).map(l => JSON.parse(l));
}
const recs = loadJsonl(path.join(OUT, 'telemetry.jsonl'));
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
}

const dist = (a, b) => {
  if (!a || !b) return null;
  const dx = a[0]-b[0], dy = a[1]-b[1], dz = a[2]-b[2];
  return Math.hypot(dx, dy, dz);
};
const sub = (a, b) => [a[0]-b[0], a[1]-b[1], a[2]-b[2]];
const stats = (xs) => {
  xs = xs.filter(x => x != null && isFinite(x)).sort((a, b) => a - b);
  if (!xs.length) return null;
  const mean = xs.reduce((s, x) => s + x, 0) / xs.length;
  const q = p => xs[Math.min(xs.length - 1, Math.floor(xs.length * p))];
  return { n: xs.length, mean: +mean.toFixed(4), p50: +q(0.5).toFixed(4),
           p95: +q(0.95).toFixed(4), max: +xs[xs.length - 1].toFixed(4) };
};
// world -> fighter-local (root at o.root, yaw = facing)
function toLocal(world, r){
  if (!world || !r.root || r.fac == null) return null;
  const dx = world[0] - r.root[0], dy = world[1] - r.root[1], dz = world[2] - r.root[2];
  const c = Math.cos(-r.fac), s = Math.sin(-r.fac);
  // root rotation is YXZ with yaw=facing; local = Rz? For yaw-only: x' = c*dx - s*dz... use
  // inverse yaw rotation: lx = dx*cos(fac) + dz*sin(fac)? Verify sign empirically via pelvis:
  // animJoint pelvis (world) should map to ~(J.pelvis.pos). We test both below.
  return [dx * Math.cos(r.fac) + dz * Math.sin(r.fac), dy, -dx * Math.sin(r.fac) + dz * Math.cos(r.fac)];
}

const PHASES = ['idle', 'walk', 'run', 'strike', 'grapple', 'gore', 'getup'];
const JOINTS = ['pelvis', 'chest', 'head', 'haL', 'haR', 'ftL', 'ftR', 'knL', 'knR', 'elL', 'elR'];
const byPhase = {};
for (const p of PHASES) byPhase[p] = { p0: [], p1: [] };
for (const r of recs){
  if (byPhase[r.ph]) byPhase[r.ph]['p' + r.i].push(r);
}
// sort by game time
for (const p of PHASES) for (const k of ['p0', 'p1']) byPhase[p][k].sort((a, b) => a.gt - b.gt);

// CLEAN subset: excludes (a) rag=true records — when ragdoll, stepAR stops
// updating _arV (it freezes) while the root flies under Verlet control, so
// _arV-vs-animJoint is meaningless; (b) the first 2 game-s of idle — the
// staging teleport transient (Rapier body still at the entrance position).
// Spring measurements (J.pos vs J.tgt) use the FULL set: they are pure engine
// state in one frame and are valid even during ragdoll.
const clean = (rs, ph) => rs.filter(r => {
  if (r.rag) return false;
  if (ph === 'idle' && rs.length && r.gt < rs[0].gt + 2) return false;
  return true;
});
const byPhaseClean = {};
for (const p of PHASES){
  byPhaseClean[p] = {};
  for (const k of ['p0', 'p1']) byPhaseClean[p][k] = clean(byPhase[p][k], p);
}

const out = { phases: {}, aim: {}, gait: {}, com: {}, footSlide: {}, rootMotion: {}, clipDrive: {} };

// ---- 1. Spring error |J.pos - J.tgt| (FULL set) and servo error |_arV - animJoint| (CLEAN set) ----
for (const ph of PHASES){
  out.phases[ph] = {};
  for (const k of ['p0', 'p1']){
    const rs = byPhase[ph][k];
    const cs = byPhaseClean[ph][k];
    if (!rs.length){ out.phases[ph][k] = { n: 0 }; continue; }
    const spring = {}, servo = {};
    for (const j of JOINTS){
      spring[j] = stats(rs.map(r => (r.J && r.J[j]) ? dist(r.J[j].p, r.J[j].t) : null));
      servo[j] = stats(cs.map(r => (r.J && r.J[j] && r.aj && r.aj[j]) ? dist(r.J[j].a, r.aj[j]) : null));
    }
    // pelvis container (rendered) vs animated pelvis target
    const cont = stats(cs.map(r => dist(r.wjPel, r.aj && r.aj.pelvis)));
    // pelvis target height (GEN-frame question: 0.88 engine vs 0.0 pelvis-relative)
    const pelTgtY = stats(rs.map(r => (r.J && r.J.pelvis && r.J.pelvis.t) ? r.J.pelvis.t[1] : null));
    const pelPosY = stats(rs.map(r => (r.J && r.J.pelvis && r.J.pelvis.p) ? r.J.pelvis.p[1] : null));
    const ftTgtY = stats(rs.map(r => (r.J && r.J.ftL && r.J.ftL.t) ? r.J.ftL.t[1] : null));
    const clipFrac = rs.filter(r => r.clipAge != null && r.clipAge < 120).length / rs.length;
    const ragFrac = rs.filter(r => r.rag).length / rs.length;
    const states = {};
    for (const r of rs) states[r.st] = (states[r.st] || 0) + 1;
    out.phases[ph][k] = { n: rs.length, nClean: cs.length,
      gtSpan: rs.length ? [rs[0].gt, rs[rs.length - 1].gt] : null,
      realSpanS: rs.length ? +((rs[rs.length - 1].gt - rs[0].gt) * GT_CAL).toFixed(2) : null,
      spring, servo, containerPelvisErr: cont, pelTgtY, pelPosY, ftTgtY,
      clipFrac: +clipFrac.toFixed(3), ragFrac: +ragFrac.toFixed(3), states,
      physBlend: stats(rs.map(r => r.pb)),
      stamina: stats(rs.map(r => r.stam)) };
  }
}

// ---- 2. Cross-correlation lag: hand target vs rendered hand (local frame), strike phase ----
function xcorrLag(rs, targetFn, renderFn, maxLagS){
  // Build uniform-ish series from samples (game time, irregular). Resample at 100Hz by
  // nearest sample, then correlate target vs render at lags -maxLag..+maxLag.
  if (rs.length < 20) return null;
  const t0 = rs[0].gt, t1 = rs[rs.length - 1].gt;
  const dt = 0.01, n = Math.floor((t1 - t0) / dt);
  if (n < 50) return null;
  const T = [], R = [];
  let idx = 0;
  for (let i = 0; i <= n; i++){
    const t = t0 + i * dt;
    while (idx < rs.length - 1 && rs[idx + 1].gt < t) idx++;
    const tv = targetFn(rs[idx]), rv = renderFn(rs[idx]);
    if (tv == null || rv == null) return null;
    T.push(tv); R.push(rv);
  }
  const mean = a => a.reduce((s, x) => s + x, 0) / a.length;
  const mT = mean(T), mR = mean(R);
  const sT = Math.sqrt(T.reduce((s, x) => s + (x - mT) ** 2, 0));
  const sR = Math.sqrt(R.reduce((s, x) => s + (x - mR) ** 2, 0));
  if (sT < 1e-6 || sR < 1e-6) return { lagS: null, note: 'no variance' };
  let best = { lag: 0, c: -2 };
  const maxLag = Math.floor(maxLagS / dt);
  for (let lag = -maxLag; lag <= maxLag; lag++){
    let num = 0, den = 0;
    for (let i = 0; i < T.length; i++){
      const j = i + lag;
      if (j < 0 || j >= R.length) continue;
      num += (T[i] - mT) * (R[j] - mR); den++;
    }
    const c = num / (sT * sR) * (T.length / Math.max(1, den));
    if (c > best.c) best = { lag: lag * dt, c: +c.toFixed(3) };
  }
  // lagS is in MV-gt seconds; convert to real game-seconds.
  return { lagS: +(best.lag * GT_CAL).toFixed(3), lagS_rawMvGt: +best.lag.toFixed(3), corr: best.c };
}
out.lag = {};
for (const ph of ['strike', 'walk', 'run', 'gore']){
  const rs = byPhaseClean[ph].p0;
  // hand X (fore/aft in local frame): target J.tgt vs rendered _arV local
  const handLag = xcorrLag(rs,
    r => (r.J && r.J.haR && r.J.haR.t) ? r.J.haR.t[0] : null,
    r => { const l = (r.J && r.J.haR && r.J.haR.a) ? toLocal(r.J.haR.a, r) : null; return l ? l[0] : null; },
    0.6);
  const pelLag = xcorrLag(rs,
    r => (r.J && r.J.pelvis && r.J.pelvis.t) ? r.J.pelvis.t[0] : null,
    r => { const l = (r.J && r.J.pelvis && r.J.pelvis.a) ? toLocal(r.J.pelvis.a, r) : null; return l ? l[0] : null; },
    0.6);
  // spring-only lag: target vs spring pos (same frame, no conversion)
  const springLag = xcorrLag(rs,
    r => (r.J && r.J.haR && r.J.haR.t) ? r.J.haR.t[0] : null,
    r => (r.J && r.J.haR && r.J.haR.p) ? r.J.haR.p[0] : null,
    0.6);
  out.lag[ph] = { handTargetToRender: handLag, pelvisTargetToRender: pelLag, handSpringOnly: springLag };
}

// ---- 3. CoM vs support + lean ----
const MASS = { pelvis: 0.22, chest: 0.30, head: 0.08, haL: 0.03, haR: 0.03, ftL: 0.04, ftR: 0.04,
               knL: 0.07, knR: 0.07, elL: 0.03, elR: 0.03 };
function comOf(r){
  let x = 0, y = 0, z = 0, w = 0;
  for (const j in MASS){
    const p = r.J && r.J[j] && r.J[j].a;
    if (!p) continue;
    x += p[0] * MASS[j]; y += p[1] * MASS[j]; z += p[2] * MASS[j]; w += MASS[j];
  }
  if (!w) return null;
  return [x / w, y / w, z / w];
}
function distToSegment2D(px, pz, ax, az, bx, bz){
  const dx = bx - ax, dz = bz - az;
  const l2 = dx * dx + dz * dz || 1e-9;
  let t = ((px - ax) * dx + (pz - az) * dz) / l2;
  t = Math.max(0, Math.min(1, t));
  const cx = ax + t * dx, cz = az + t * dz;
  return Math.hypot(px - cx, pz - cz);
}
for (const ph of PHASES){
  out.com[ph] = {};
  for (const k of ['p0', 'p1']){
    const rs = byPhaseClean[ph][k];
    if (!rs.length){ out.com[ph][k] = { n: 0 }; continue; }
    const margins = [], leans = [], comY = [];
    for (const r of rs){
      const c = comOf(r);
      const fL = r.J && r.J.ftL && r.J.ftL.a, fR = r.J && r.J.ftR && r.J.ftR.a;
      if (c && fL && fR){
        margins.push(distToSegment2D(c[0], c[2], fL[0], fL[2], fR[0], fR[2]));
        comY.push(c[1]);
      }
      const pel = r.J && r.J.pelvis && r.J.pelvis.a, ch = r.J && r.J.chest && r.J.chest.a;
      if (pel && ch){
        const horiz = Math.hypot(ch[0] - pel[0], ch[2] - pel[2]);
        const vert = Math.max(0.05, ch[1] - pel[1]);
        leans.push(Math.atan2(horiz, vert) * 180 / Math.PI);
      }
    }
    out.com[ph][k] = { n: rs.length, comToSupportM: stats(margins),
                       leanDeg: stats(leans), comHeightM: stats(comY) };
  }
}

// ---- 4. Foot slide: stance-foot world speed during walk/run ----
for (const ph of ['walk', 'run']){
  out.footSlide[ph] = {};
  for (const k of ['p0']){
    const rs = byPhaseClean[ph][k];
    const speeds = { ftL: [], ftR: [] };
    for (let i = 1; i < rs.length; i++){
      const dtg = (rs[i].gt - rs[i - 1].gt) * GT_CAL; // real game-seconds
      if (dtg <= 0.001 || dtg > 0.5) continue;
      for (const f of ['ftL', 'ftR']){
        const a = rs[i - 1].J && rs[i - 1].J[f] && rs[i - 1].J[f].a;
        const b = rs[i].J && rs[i].J[f] && rs[i].J[f].a;
        if (!a || !b) continue;
        // stance = foot near the ground in both samples
        if (a[1] < 0.12 && b[1] < 0.12) speeds[f].push(dist(a, b) / dtg);
      }
    }
    out.footSlide[ph][k] = { ftL: stats(speeds.ftL), ftR: stats(speeds.ftR) };
  }
}

// ---- 5. Gait: cadence + step length (walk/run, P1) ----
for (const ph of ['walk', 'run']){
  const rs = byPhaseClean[ph].p0;
  const steps = { ftL: [], ftR: [] }; // plant events: {gt, x, z}
  for (const f of ['ftL', 'ftR']){
    let wasAir = false;
    for (const r of rs){
      const p = r.J && r.J[f] && r.J[f].a;
      if (!p) continue;
      const air = p[1] > 0.10;
      if (wasAir && !air) steps[f].push({ gt: r.gt, x: p[0], z: p[2] });
      wasAir = air;
    }
  }
  const lens = [];
  for (const f of ['ftL', 'ftR']){
    for (let i = 1; i < steps[f].length; i++){
      lens.push(Math.hypot(steps[f][i].x - steps[f][i - 1].x, steps[f][i].z - steps[f][i - 1].z));
    }
  }
  const span = rs.length ? (rs[rs.length - 1].gt - rs[0].gt) * GT_CAL : 0; // real game-s
  const nSteps = steps.ftL.length + steps.ftR.length;
  // body travel over the phase
  let travel = 0;
  for (let i = 1; i < rs.length; i++) travel += Math.hypot(rs[i].x - rs[i - 1].x, rs[i].z - rs[i - 1].z);
  out.gait[ph] = { nSteps, spanS: +span.toFixed(2), cadencePerS: span ? +(nSteps / span).toFixed(2) : null,
                   stepLengthM: stats(lens), bodyTravelM: +travel.toFixed(2),
                   bodySpeedMS: span ? +(travel / span).toFixed(2) : null };
}

// ---- 6. Root motion during strikes: root displacement while attacking ----
{
  const rs = byPhase.strike.p0.filter(r => r.st === 'attack');
  let dx = 0, dz = 0;
  const seq = byPhase.strike.p0;
  for (let i = 1; i < seq.length; i++){
    if (seq[i].st === 'attack' && seq[i - 1].st === 'attack'){
      dx += seq[i].x - seq[i - 1].x; dz += seq[i].z - seq[i - 1].z;
    }
  }
  out.rootMotion.strike = { attackFrames: rs.length,
    rootDriftDuringAttacksM: +Math.hypot(dx, dz).toFixed(3),
    attackMoveNames: [...new Set(rs.map(r => r.am).filter(Boolean))] };
  // pelvis local X excursion during attacks (the clip/procedural pelvis target)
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
}

// ---- 6b. Launch event: root displacement + animated-pelvis height extremes (FULL set) ----
// During the strike phase P1 was knocked down and launched out of the ring;
// this quantifies it separately from the steady-state metrics.
out.launch = {};
for (const ph of PHASES){
  const rs = byPhase[ph].p0;
  if (!rs.length) continue;
  const rootR = stats(rs.map(r => Math.hypot(r.x, r.z)));
  const ajY = stats(rs.map(r => (r.aj && r.aj.pelvis) ? r.aj.pelvis[1] : null));
  const arVZ = stats(rs.map(r => (r.J && r.J.pelvis && r.J.pelvis.a) ? r.J.pelvis.a[2] : null));
  // is _arV frozen? (max movement of _arV pelvis across the phase)
  let arVMove = null;
  if (rs.length > 1){
    const a0 = rs[0].J && rs[0].J.pelvis && rs[0].J.pelvis.a;
    const a1 = rs[rs.length - 1].J && rs[rs.length - 1].J.pelvis && rs[rs.length - 1].J.pelvis.a;
    arVMove = (a0 && a1) ? +dist(a0, a1).toFixed(3) : null;
  }
  out.launch[ph] = { rootRadiusM: rootR, animPelvisHeightM: ajY, arVPelvisZ: arVZ,
                     arVPelvisTravelM: arVMove };
}

// ---- 6c. Lag from error/speed: spring error divided by target speed ----
// (xcorr was inconclusive — low correlations, search-bound hits — so estimate
// lag as mean error / mean target speed, per joint, per phase.)
out.lagEst = {};
for (const ph of ['strike', 'walk', 'run', 'idle']){
  const rs = byPhase[ph].p0;
  out.lagEst[ph] = {};
  for (const j of ['haR', 'pelvis', 'ftL']){
    const errs = [], speeds = [];
    for (let i = 1; i < rs.length; i++){
      const dtg = (rs[i].gt - rs[i - 1].gt) * GT_CAL; // real game-seconds
      if (dtg <= 0.001 || dtg > 0.5) continue;
      const t0 = rs[i - 1].J && rs[i - 1].J[j] && rs[i - 1].J[j].t;
      const t1 = rs[i].J && rs[i].J[j] && rs[i].J[j].t;
      const p1 = rs[i].J && rs[i].J[j] && rs[i].J[j].p;
      if (!t0 || !t1 || !p1) continue;
      speeds.push(dist(t0, t1) / dtg);
      errs.push(dist(p1, t1));
    }
    const mE = errs.length ? errs.reduce((s, x) => s + x, 0) / errs.length : null;
    const mS = speeds.length ? speeds.reduce((s, x) => s + x, 0) / speeds.length : null;
    out.lagEst[ph][j] = { n: errs.length, meanErrM: mE != null ? +mE.toFixed(3) : null,
      meanTgtSpeedMS: mS != null ? +mS.toFixed(2) : null,
      lagMs: (mE != null && mS > 0.05) ? Math.round(mE / mS * 1000) : null };
  }
}

// ---- 7. Bone aim lag (from __PL_AIM hook), joined to phase by game time ----
{
  // build gt -> phase lookup from telemetry (P0 records)
  const p0 = recs.filter(r => r.i === 0).sort((a, b) => a.gt - b.gt);
  const phaseAt = (gt) => {
    let best = null;
    for (const r of p0){ if (r.gt <= gt) best = r.ph; else break; }
    return best;
  };
  const perBone = {};
  for (const [gt, fi, bone, deg] of aim){
    const key = bone + '|p' + fi;
    (perBone[key] = perBone[key] || []).push(deg);
    const ph = phaseAt(gt);
    if (ph){
      const key2 = bone + '|p' + fi + '|' + ph;
      (perBone[key2] = perBone[key2] || []).push(deg);
    }
  }
  for (const k in perBone) out.aim[k] = stats(perBone[k]);
}

// ---- 8. Harness conditions ----
try{
  const rep = JSON.parse(fs.readFileSync(path.join(OUT, 'capture_report.json'), 'utf8'));
  const finProbe = (rep.probes || []).filter(p => p.consts && !p.consts.err).pop();
  out.conditions = { menuAt: rep.menuAt, selectAt: rep.selectAt, fightAt: rep.fightAt,
                     combatAt: rep.combatAt, lastConsts: finProbe ? finProbe.consts : null,
                     pageErrors: (rep.pageErrors || []).length,
                     failedReqs: (rep.failedReqs || []).length };
}catch(e){ out.conditions = { err: String(e.message) }; }

fs.writeFileSync(path.join(OUT, 'analysis.json'), JSON.stringify(out, null, 1));

console.log('\nGT CALIBRATION: real game-s = MV.gt * ' + GT_CAL.toFixed(3) + ' (auto-detected from d(stateTime)/d(MV.gt))');
console.log('Phase durations in REAL game-s:',
  PHASES.map(ph => { const o = out.phases[ph] && out.phases[ph].p0; return ph + ' ' + (o && o.realSpanS != null ? o.realSpanS : '-'); }).join(', '));

// ---- human summary ----
console.log('\n===== SPRING ERROR |J.pos-J.tgt| (m) — P1 (FULL set) =====');
for (const ph of PHASES){
  const o = out.phases[ph] && out.phases[ph].p0;
  if (!o || !o.n){ console.log(ph, 'no data'); continue; }
  const s = j => o.spring[j] ? o.spring[j].mean + '/' + o.spring[j].p95 : '-';
  console.log(ph.padEnd(8), 'n=' + o.n, 'nClean=' + o.nClean, 'ragFrac=' + o.ragFrac, 'clipFrac=' + o.clipFrac,
    'pelvis ' + s('pelvis'), 'chest ' + s('chest'), 'haR ' + s('haR'), 'ftL ' + s('ftL'),
    'pelTgtY mean=' + (o.pelTgtY ? o.pelTgtY.mean : '-'), 'states=' + JSON.stringify(o.states));
}
console.log('\n===== SERVO ERROR |_arV-animJoint| (m) — P1 (CLEAN set: no rag, no staging transient) =====');
for (const ph of PHASES){
  const o = out.phases[ph] && out.phases[ph].p0;
  if (!o || !o.n) continue;
  const s = j => o.servo[j] ? o.servo[j].mean + '/' + o.servo[j].p95 : '-';
  console.log(ph.padEnd(8), 'pelvis ' + s('pelvis'), 'chest ' + s('chest'), 'haR ' + s('haR'),
    'ftL ' + s('ftL'), 'container ' + (o.containerPelvisErr ? o.containerPelvisErr.mean + '/' + o.containerPelvisErr.p95 : '-'));
}
console.log('\n===== LAG (xcorr, game-s — INCONCLUSIVE where corr < 0.5 or bound hit) =====');
console.log(JSON.stringify(out.lag, null, 1));
console.log('\n===== LAG ESTIMATE (mean spring error / mean target speed) =====');
console.log(JSON.stringify(out.lagEst, null, 1));
console.log('\n===== LAUNCH / ROOT EXCURSION (FULL set) =====');
console.log(JSON.stringify(out.launch, null, 1));
console.log('\n===== CoM-to-support (m) + lean (deg) — P1 =====');
for (const ph of PHASES){
  const o = out.com[ph] && out.com[ph].p0;
  if (!o || !o.n) continue;
  console.log(ph.padEnd(8), 'CoM-support mean/p95/max:',
    o.comToSupportM ? [o.comToSupportM.mean, o.comToSupportM.p95, o.comToSupportM.max].join('/') : '-',
    ' lean mean/p95/max:', o.leanDeg ? [o.leanDeg.mean, o.leanDeg.p95, o.leanDeg.max].join('/') : '-');
}
console.log('\n===== FOOT SLIDE (stance-foot world speed m/s) =====');
console.log(JSON.stringify(out.footSlide, null, 1));
console.log('\n===== GAIT =====');
console.log(JSON.stringify(out.gait, null, 1));
console.log('\n===== ROOT MOTION =====');
console.log(JSON.stringify(out.rootMotion, null, 1));
console.log('\n===== BONE AIM LAG (deg, all phases) =====');
for (const k in out.aim){ if (!k.includes('|p0|') && !k.includes('|p1|')) continue; if (k.split('|').length === 2) console.log(k, JSON.stringify(out.aim[k])); }
console.log('\nWROTE analysis.json');
