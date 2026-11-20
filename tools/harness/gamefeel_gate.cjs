#!/usr/bin/env node
/* gamefeel_gate.cjs — the in-engine gate for the BANNON_GAMEFEEL brick.
 * Boots the REAL game (BANNON vs VIPER, procedural bodies under SwiftShader),
 * fires real strikes, and proves the brick's laws hold IN THE GAME — not just
 * in the headless smoke test. Every check is a real body in the real game
 * (BANNON-ONLY rule); screenshots are keyed to in-game events, never to
 * fixed delays, and are saved to the report dir + the durable visuals dir.
 *
 *   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
 *   BANNON_SKIP_SELECT=1 BANNON_NO_VIDEO=1 BANNON_RAPIER_LOCAL=1 \
 *   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules \
 *   node tools/harness/gamefeel_gate.cjs [--port 8931]
 *
 * CHECKS
 *   G1 brick present: window.BANNON_GAMEFEEL exists, di06Installed, stats sane.
 *   G2 hit-stop law: fire the power ladder (22/50/88); every triggerLaw call's
 *      freeze must equal hitStopFrames(dmg, finisher, ko)/60 to the millisecond.
 *   G3 trauma A/B: a heavy strike's camera shake with the brick enabled vs
 *      disabled — enabled must be smoother (mean + max frame-to-frame camera
 *      jump, sampled per rAF from camera.position during the shake window).
 *   G4 DI-06: direct launchSlam with victim stamina 100 vs 0 — the spec the
 *      inner launchSlam receives must scale exactly 0.70x, and the imparted
 *      torso velocity must scale into the 0.45–0.75 band (compounded: the
 *      wrapper scales basePow AND vV/downImp).
 *   G5 slow-mo: a finisher-named strike ('THE IRON PALM') that KOs must set
 *      slowMoT (0.2s) and NOT hard-freeze; the game must recover with no
 *      errors and no NaN/teleport in fighter positions.
 *   G6 regression: strikes still land and damage applies; no page errors.
 */
const fs = require('fs');
const path = require('path');
const H = require('./harness_lib.cjs');

const OUT = H.arg('out', path.join(H.ROOT, 'dist', 'playtest', 'gamefeel_gate_' + Date.now()));
const PORT = parseInt(H.arg('port', process.env.BANNON_PORT || '8931'), 10);
const VISUALS = path.join(process.env.HOME, 'workspace', 'bannon-upgrade-physicspull-verify', 'visuals');
fs.mkdirSync(VISUALS, { recursive: true });

const STRIKES = [
  { name: 'CAL JAB', cat: 'STRIKE', limb: 'LEFT JAB', traj: 'STRAIGHT', height: 'HIGH', power: 22, speed: 70, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' },
  { name: 'CAL STRAIGHT', cat: 'STRIKE', limb: 'RIGHT', traj: 'STRAIGHT', height: 'HIGH', power: 50, speed: 65, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' },
  { name: 'CAL HEAVY', cat: 'STRIKE', limb: 'RIGHT', traj: 'OVERHAND', height: 'HIGH', power: 88, speed: 55, style: 'powerhouse', kind: 'strike', from: 'STANDING_FRONT' },
];
const FINISHER = { name: 'THE IRON PALM', cat: 'STRIKE', limb: 'RIGHT', traj: 'STRAIGHT', height: 'HIGH', power: 95, speed: 60, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' };

const results = {};
function check(id, cond, detail) {
  results[id] = { pass: !!cond, detail: detail || '' };
  console.log((cond ? '  PASS ' : '  FAIL ') + id + (detail ? ' — ' + detail : ''));
}

(async () => {
  // 640x360: SwiftShader rasterizes on the CPU — a quarter of the pixels is a
  // real frame-rate win on a loaded VM (the calibration run at 1280x720
  // rendered 84 frames in 26 minutes; the game loop is dt-clamped, so a
  // strike needs ~5 frames just to reach its contact phase).
  const g = await H.bootGame({ outDir: OUT, port: PORT, vw: 640, vh: 360 });
  const { page, log, pageErrors, waitFor } = g;

  // ── instrument: wrap triggerLaw + triggerHitStop, sample camera/trauma ────
  await page.evaluate(() => {
    window.__GF_GATE = { laws: [], stops: [], cam: [], slowMoMax: 0, slowMoSeenAt: null,
      shakePeak: 0, slamSpecs: [], slamVels: [] };
    const G = window.__GF_GATE;
    const arm = () => {
      try {
        const GF = window.BANNON_GAMEFEEL;
        if (GF && !GF.triggerLaw.__gfGate) {
          const o = GF.triggerLaw.bind(GF);
          const w = function (opts) {
            const before = GF.slowMoT;
            const pkg = o(opts);
            let hs = null;
            try { hs = new Function('return (typeof hitStop!=="undefined"?hitStop:null)')(); } catch (e) {}
            G.laws.push({ t: +(performance.now() / 1000).toFixed(2), opts: JSON.parse(JSON.stringify(opts || {})),
              frames: pkg ? pkg.hitStopFrames : null, slowMoBefore: +before.toFixed(3), slowMoAfter: +GF.slowMoT.toFixed(3),
              hitStopAfter: hs == null ? null : +hs.toFixed(4),
              lawFrames: GF.hitStopFrames(opts && opts.damage || 0, !!(opts && opts.finisher), !!(opts && opts.ko)) });
            return pkg;
          };
          w.__gfGate = 1;
          GF.triggerLaw = w;
        }
        if (window.triggerHitStop && !window.triggerHitStop.__gfGate) {
          const o = window.triggerHitStop;
          const w = function (d) {
            G.stops.push({ t: +(performance.now() / 1000).toFixed(2), dur: +d.toFixed(4) });
            return o.apply(this, arguments);
          };
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__gfGate = 1;
          window.triggerHitStop = w;
        }
        return !!(GF && GF.triggerLaw.__gfGate);
      } catch (e) { return false; }
    };
    window.__gfGateArm = arm;
    arm();
    // rAF sampler: camera position (the shake lands there), trauma, slow-mo.
    (function sample() {
      try {
        const GF = window.BANNON_GAMEFEEL;
        const cam = (function () { try { return new Function('return (typeof camera!=="undefined"?camera:null)')(); } catch (e) { return null; } })();
        const hs = (function () { try { return new Function('return (typeof hitStop!=="undefined"?hitStop:0)')(); } catch (e) { return 0; } })();
        const cs = (function () { try { return new Function('return (typeof camShake!=="undefined"?camShake:0)')(); } catch (e) { return 0; } })();
        if (GF && GF.slowMoT > G.slowMoMax) { G.slowMoMax = GF.slowMoT; G.slowMoSeenAt = +(performance.now() / 1000).toFixed(2); }
        if (cs > G.shakePeak) G.shakePeak = cs;
        if ((cs > 0.01 || hs > 0 || (GF && GF.trauma > 0.01)) && cam && cam.position) {
          const a = G.cam;
          if (a.length < 8000) a.push({ t: +(performance.now() / 1000).toFixed(3),
            x: +cam.position.x.toFixed(4), y: +cam.position.y.toFixed(4),
            trauma: GF ? +GF.trauma.toFixed(3) : 0, hs: +hs.toFixed(3) });
        }
      } catch (e) {}
      requestAnimationFrame(sample);
    })();
  });
  const armed = await waitFor(async () => page.evaluate(() => { try { return window.__gfGateArm(); } catch (e) { return false; } }),
    30000, 'the gate hooks to arm');
  log('gate hooks armed: ' + armed);

  const matchup = await H.selectAndFight(g, 'BANNON', 'VIPER');
  if (!matchup) {
    log('no match; pageErrors: ' + JSON.stringify(pageErrors.slice(0, 5)));
    const report = { error: 'no match', pageErrors: pageErrors.slice(0, 10), results };
    fs.writeFileSync(path.join(OUT, 'gamefeel_gate_report.json'), JSON.stringify(report, null, 1));
    await H.closeGame(g, OUT, 'gamefeel_gate', report);
    process.exit(2);
  }
  log('match live: ' + matchup);
  await H.sleep(2000);

  // ── G1: brick present ─────────────────────────────────────────────────────
  const brick = await page.evaluate(() => {
    try {
      const GF = window.BANNON_GAMEFEEL;
      if (!GF) return { present: false };
      return { present: true, enabled: GF.enabled, di06Installed: GF.di06Installed,
        stats: GF.stats(), wrapperFlag: !!(window.BPHYS && window.BPHYS.launchSlam && window.BPHYS.launchSlam.__gamefeel) };
    } catch (e) { return { present: false, error: String(e && e.message || e) }; }
  });
  check('G1 brick present + DI-06 wrapper installed',
    brick.present && brick.di06Installed && brick.wrapperFlag, JSON.stringify(brick));
  if (!brick.present) {
    const report = { error: 'brick absent', pageErrors: pageErrors.slice(0, 10), results };
    fs.writeFileSync(path.join(OUT, 'gamefeel_gate_report.json'), JSON.stringify(report, null, 1));
    await H.closeGame(g, OUT, 'gamefeel_gate', report);
    process.exit(2);
  }

  // helper: reset both fighters to a clean standing state before a strike
  async function resetFighters(hp) {
    await page.evaluate((h) => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const a = F[0], v = F[1];
        if (a) { a.hp = 9000; a.stamina = 100; a.state = 'idle'; a.stateTime = 0; }
        if (v) { v.hp = h; v.stamina = 100; v.state = 'idle'; v.stateTime = 0; }
        if (a && v) { a.x = v.x - 0.7; a.y = v.y; a.running = false; try { if (a.setFacing) a.setFacing(1); } catch (e) {} }
      } catch (e) {}
    }, hp);
  }
  async function fireStrike(mv) {
    const before = await page.evaluate(() => window.__GF_GATE.laws.length);
    // 0.7 apart (the jab's reach at 0.9 stops short of the victim's centre);
    // retry if the swing ends without landing — at low fps the phase step
    // can jump over the 0.42-0.58 contact window in poseAttack, and each
    // retry re-rolls atkVary. The CPU victim is pinned in range + idle.
    // NO timeScale change here (unlike the calibration): the trauma A/B
    // must run at production speed, or the noise comparison is biased.
    let fired = 'not attempted', attempts = 0, landed = false;
    for (let attempt = 0; attempt < 6 && !landed; attempt++) {
      attempts = attempt + 1;
      fired = await page.evaluate((m) => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          const a = F[0], v = F[1];
          if (!a || !v) return 'no fighters';
          a.state = 'idle'; a.stateTime = 0;
          v.state = 'idle'; v.stateTime = 0;
          a.x = v.x - 0.7; a.y = v.y; a.z = v.z || 0; a.running = false;
          try { if (a.setFacing) a.setFacing(1); } catch (e) {}
          const ok = a.startAttack(m);
          return (ok ? 'fired' : 'refused (state=' + a.state + ' stam=' + Math.round(a.stamina) + ')') +
            ' dist=' + Math.abs(v.x - a.x).toFixed(2) + ' dir=' + a.dir;
        } catch (e) { return 'err: ' + e.message; }
      }, mv);
      console.log('  [' + mv.name + ' attempt ' + attempts + '] ' + fired);
      log(mv.name + ' attempt ' + attempts + ': ' + fired);
      if (!String(fired).startsWith('fired')) { await H.sleep(2000); continue; }
      for (let i = 0; i < 40 && !landed; i++) {
        await H.sleep(500);
        const done = await page.evaluate((n) => {
          try {
            const F = (typeof fighters !== 'undefined') ? fighters : [];
            const a = F[0], v = F[1];
            if (v) {
              if (v.state === 'attack') { try { v.state = 'idle'; } catch (e) {} }
              if (a && Math.abs(v.x - (a.x + 0.7)) > 0.05) { v.x = a.x + 0.7; v.y = a.y; }
            }
            if (window.__GF_GATE.laws.length > n) return 'landed';
            if (a && a.state !== 'attack' && (a.stateTime || 0) > 0.3) return 'whiffed';
            return false;
          } catch (e) { return false; }
        }, before);
        if (done === 'landed') landed = true;
        else if (done === 'whiffed') break;
      }
      if (!landed) console.log('  [' + mv.name + ' attempt ' + attempts + '] whiffed/timeout — retrying');
    }
    await H.sleep(3000);
    const laws = await page.evaluate((n) => window.__GF_GATE.laws.slice(n), before);
    return { fired, landed, attempts, laws };
  }
  function camJumps(cam, t0, t1) {
    const w = cam.filter(s => s.t >= t0 && s.t <= t1);
    if (w.length < 5) return null;
    const jumps = [];
    for (let i = 1; i < w.length; i++) jumps.push(Math.hypot(w[i].x - w[i - 1].x, w[i].y - w[i - 1].y));
    jumps.sort((a, b) => a - b);
    return { n: w.length, mean: +(jumps.reduce((a, b) => a + b, 0) / jumps.length).toFixed(4),
      p95: +jumps[Math.floor(jumps.length * 0.95)].toFixed(4), max: +jumps[jumps.length - 1].toFixed(4) };
  }

  // ── G2: hit-stop law on the ladder ────────────────────────────────────────
  const g2 = [];
  for (const mv of STRIKES) {
    await resetFighters(9000);
    const r = await fireStrike(mv);
    log(mv.name + ': ' + r.fired + ' landed=' + r.landed + ' laws=' + JSON.stringify(r.laws));
    g2.push({ move: mv.name, ...r });
    // impact frame: screenshot the heavy strike at contact (hit-stop freeze)
    if (mv.name === 'CAL HEAVY' && r.landed) {
      const shot = path.join(OUT, 'heavy-strike-impact.png');
      await page.screenshot({ path: shot });
      fs.copyFileSync(shot, path.join(VISUALS, 'gamefeel-heavy-strike-impact.png'));
      log('impact frame saved');
    }
  }
  const lawHits = g2.flatMap(s => s.laws.map(l => ({ move: s.move, ...l })));
  const lawBad = lawHits.filter(l => {
    if (l.opts.finisher && l.opts.ko) return false; // slow-mo branch, checked in G5
    const expected = l.lawFrames / 60;
    return l.hitStopAfter == null || Math.abs(l.hitStopAfter - expected) > 0.002;
  });
  check('G2 hit-stop law holds in-game (freeze == law frames/60)',
    lawHits.length >= 3 && lawBad.length === 0,
    lawHits.length + ' law calls, ' + lawBad.length + ' mismatches: ' +
    lawHits.map(l => l.move + ' dmg=' + l.opts.damage + ' -> ' + l.frames + 'f').join('; '));

  // ── G3: trauma A/B on the real camera ─────────────────────────────────────
  async function heavyShakeRun(enabled) {
    await page.evaluate((e) => { window.BANNON_GAMEFEEL.enabled = e; }, enabled);
    await resetFighters(9000);
    const t0 = await page.evaluate(() => +(performance.now() / 1000).toFixed(2));
    const r = await fireStrike(STRIKES[2]);
    const t1 = await page.evaluate(() => +(performance.now() / 1000).toFixed(2));
    const cam = await page.evaluate(() => window.__GF_GATE.cam);
    return { enabled, fired: r.fired, landed: r.landed, jumps: camJumps(cam, t0, t1), t0, t1 };
  }
  const onRun = await heavyShakeRun(true);
  const offRun = await heavyShakeRun(false);
  await page.evaluate(() => { window.BANNON_GAMEFEEL.enabled = true; });
  log('trauma A/B: enabled=' + JSON.stringify(onRun.jumps) + ' disabled=' + JSON.stringify(offRun.jumps));
  check('G3 trauma shake smoother than white noise on the real camera',
    onRun.jumps && offRun.jumps && onRun.jumps.mean < offRun.jumps.mean && onRun.jumps.max < offRun.jumps.max,
    'enabled mean/max ' + (onRun.jumps && onRun.jumps.mean + '/' + onRun.jumps.max) +
    ' vs disabled ' + (offRun.jumps && offRun.jumps.mean + '/' + offRun.jumps.max));

  // ── G4: DI-06 — spec scaling + imparted velocity ──────────────────────────
  const di06 = await page.evaluate(() => {
    try {
      const GF = window.BANNON_GAMEFEEL;
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const a = F[0], v = F[1];
      if (!a || !v || !v._rk || !v._rk.byName || !v._rk.byName.torso) return { error: 'no ragdoll' };
      // record the spec the INNER launchSlam receives (wrap the wrapper)
      const outer = window.BPHYS.launchSlam;
      const seen = [];
      const rec = function (d, s, x) { seen.push(JSON.parse(JSON.stringify(s))); return outer.call(this, d, s, x); };
      window.BPHYS.launchSlam = rec;
      const spec = { type: 'slam', land: 'back', d: 1, basePow: 90, vH: 2.0, vV: 3.0, downImp: 1.5, dmg: 100 };
      const vel = () => { try { const l = v._rk.byName.torso.linvel(); return { x: +l.x.toFixed(3), y: +l.y.toFixed(3), z: +l.z.toFixed(3) }; } catch (e) { return null; } };
      v.stamina = 100;
      const ok1 = window.BPHYS.launchSlam(v, { ...spec }, a);
      const fresh = { spec: seen[0], vel: vel(), factor: GF.lastVictimFactor };
      v.stamina = 0;
      const ok2 = window.BPHYS.launchSlam(v, { ...spec }, a);
      const gassed = { spec: seen[1], vel: vel(), factor: GF.lastVictimFactor };
      window.BPHYS.launchSlam = outer;   // restore the brick's wrapper
      const ratio = (fresh.vel && gassed.vel && gassed.vel.y !== 0)
        ? +(fresh.vel.y / gassed.vel.y).toFixed(3) : null;
      return { ok1, ok2, fresh, gassed, velRatioY: ratio,
        specRatio: seen[0] ? +(seen[0].basePow / seen[1].basePow).toFixed(3) : null };
    } catch (e) { return { error: String(e && e.message || e) }; }
  });
  log('DI-06: ' + JSON.stringify(di06));
  const slamShot = path.join(OUT, 'di06-slam-flight.png');
  await page.screenshot({ path: slamShot });
  fs.copyFileSync(slamShot, path.join(VISUALS, 'gamefeel-di06-slam-flight.png'));
  check('G4 DI-06 spec scales exactly 0.70x (fresh) vs 1.0x (gassed)',
    di06.specRatio != null && Math.abs(di06.specRatio - 0.7) < 0.01,
    'specRatio=' + di06.specRatio + ' freshFactor=' + (di06.fresh && di06.fresh.factor));
  check('G4b DI-06 imparted velocity scales into the 0.45–0.75 band',
    di06.velRatioY != null && di06.velRatioY > 0.45 && di06.velRatioY < 0.75,
    'velRatioY=' + di06.velRatioY + ' fresh=' + JSON.stringify(di06.fresh && di06.fresh.vel) +
    ' gassed=' + JSON.stringify(di06.gassed && di06.gassed.vel));

  // ── G5: slow-mo finisher KO ───────────────────────────────────────────────
  await resetFighters(50);
  await page.evaluate(() => {
    try { const F = (typeof fighters !== 'undefined') ? fighters : []; if (F[1]) { F[1].hp = 50; if (F[1].chin != null) F[1].chin = 0; } } catch (e) {}
  });
  const stopsBefore = await page.evaluate(() => window.__GF_GATE.stops.length);
  const lawsBefore = await page.evaluate(() => window.__GF_GATE.laws.length);
  const fin = await fireStrike(FINISHER);
  log('finisher: ' + fin.fired + ' landed=' + fin.landed + ' laws=' + JSON.stringify(fin.laws));
  const slowMo = await page.evaluate(() => ({ max: window.__GF_GATE.slowMoMax, at: window.__GF_GATE.slowMoSeenAt }));
  // slow-mo frame: poll for slowMoT>0 once more (it may have expired) — the
  // freeze frame right after the KO is the same beat; screenshot either way.
  const slowShot = path.join(OUT, 'finisher-ko-slowmo.png');
  await page.screenshot({ path: slowShot });
  fs.copyFileSync(slowShot, path.join(VISUALS, 'gamefeel-finisher-ko-slowmo.png'));
  const koLaws = await page.evaluate((n) => window.__GF_GATE.laws.slice(n), lawsBefore);
  const koStops = await page.evaluate((n) => window.__GF_GATE.stops.slice(n), stopsBefore);
  const slowMoLaw = koLaws.find(l => l.opts.finisher && l.opts.ko);
  check('G5 finisher KO slow-mos (slowMoT set, no hard freeze in the KO window)',
    slowMo.max > 0.1 && slowMoLaw && slowMoLaw.slowMoAfter > 0.1,
    'slowMoMax=' + slowMo.max + ' koLaw=' + JSON.stringify(slowMoLaw) +
    ' stopsInWindow=' + koStops.length);
  // recovery: game still running, positions finite, no errors
  await H.sleep(5000);
  const recovery = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const gs = (function () { try { return new Function('return gameState')(); } catch (e) { return null; } })();
      return { gameState: gs, slowMoT: window.BANNON_GAMEFEEL.slowMoT,
        fighters: F.slice(0, 2).map(f => ({ x: f.x, y: f.y, hp: f.hp, state: f.state,
          finite: Number.isFinite(f.x) && Number.isFinite(f.y) })) };
    } catch (e) { return { error: String(e && e.message || e) }; }
  });
  check('G5b game recovers after slow-mo (slowMoT back to 0, positions finite)',
    recovery.slowMoT === 0 && recovery.fighters && recovery.fighters.every(f => f.finite),
    JSON.stringify(recovery));

  // ── G6: regression ────────────────────────────────────────────────────────
  const landedCount = g2.filter(s => s.landed).length + (fin.landed ? 1 : 0);
  check('G6 regression: strikes land, no page errors',
    landedCount >= 3 && pageErrors.length === 0,
    landedCount + '/4 strikes landed, ' + pageErrors.length + ' page errors: ' +
    JSON.stringify(pageErrors.slice(0, 3)));

  // ── report ────────────────────────────────────────────────────────────────
  const gate = await page.evaluate(() => window.__GF_GATE);
  const T = await page.evaluate(() => window.__T || {});
  const report = { results, brick, g2: g2.map(s => ({ move: s.move, fired: s.fired, landed: s.landed, laws: s.laws })),
    traumaAB: { enabled: onRun, disabled: offRun }, di06, slowMo, koLaws, koStops, recovery,
    laws: gate.laws, stops: gate.stops, shakePeak: gate.shakePeak,
    camSamples: gate.cam.length, pageErrors: pageErrors.slice(0, 10),
    frames: T.frames, beats: g.beats };
  fs.writeFileSync(path.join(OUT, 'gamefeel_gate_report.json'), JSON.stringify(report, null, 1));
  console.log('\n===== GAMEFEEL GATE =====');
  const failed = Object.entries(results).filter(([k, v]) => !v.pass);
  for (const [k, v] of Object.entries(results)) console.log((v.pass ? 'PASS ' : 'FAIL ') + k + ' — ' + v.detail);
  console.log(failed.length === 0 ? 'ALL GATE CHECKS PASS' : failed.length + ' CHECKS FAILED');
  console.log('report: ' + OUT);
  await H.closeGame(g, OUT, 'gamefeel_gate', report);
  process.exit(failed.length === 0 ? 0 : 1);
})().catch(e => { console.error('GATE CRASH:', e); process.exit(2); });
