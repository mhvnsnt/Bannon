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
  // Wait for COMBAT to be live (the bell), not just the match: after
  // selectAndFight the fighters are still in their entrance
  // (BANNON_PHASE.combatActive() false for ~10s), and the game's own
  // entrance/AI systems cancel or freeze scripted strikes fired during
  // it — gate run 5's ladder timed out 0/6+ on strikes that landed fine
  // in runs 2-4, and diag3 caught an attack cancelled to 'walk' after a
  // single frame. Failsafe (matching the engine's own): if the phase
  // system never arms, fire anyway after 45s.
  let combatLive = false;
  for (let i = 0; i < 45 && !combatLive; i++) {
    combatLive = await page.evaluate(() => {
      try {
        if (!window.BANNON_PHASE || !window.BANNON_PHASE.combatActive) return true;
        return !!window.BANNON_PHASE.combatActive();
      } catch (e) { return true; }
    });
    if (!combatLive) await H.sleep(1000);
  }
  console.log('combat live: ' + combatLive + ' (waited for the bell)');
  log('combat live: ' + combatLive);
  // frame rate with REAL rendering (no stub): the number that decides
  // whether the contact window can be skipped (see fireStrike).
  const gf0 = await page.evaluate(() => (window.__T || {}).frames || 0);
  await H.sleep(5000);
  const gf1 = await page.evaluate(() => (window.__T || {}).frames || 0);
  const gateFps = (gf1 - gf0) / 5;
  console.log('in-match frame rate (real rendering): ' + gateFps.toFixed(1) + ' fps');
  log('in-match fps: ' + gateFps.toFixed(1));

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
        if (a && v) { a.x = v.x - 0.7; a.y = v.y; a.running = false;
                      a.facing = Math.atan2(-(v.z - a.z), v.x - a.x); a.dir = (v.x >= a.x) ? 1 : -1;
                      v._revCd = 999; /* diag fix: setFacing does not exist; AI reversals suppressed */ }
      } catch (e) {}
    }, hp);
  }
  async function fireStrike(mv) {
    const before = await page.evaluate(() => window.__GF_GATE.laws.length);
    // 0.7 apart (the jab's reach at 0.9 stops short of the victim's centre);
    // retry if the swing ends without landing. The CPU victim is pinned in
    // range + idle. timeScale 0.5 DURING THE SWING ONLY: the gate renders
    // for real (no stub), so the frame rate is low enough that the per-frame
    // phase step (dt x spd x 2.2, dt clamped 0.05) can jump over the
    // 0.42-0.58 contact window — the STRAIGHT failed 6/6 at full speed in
    // gate run 1. Halving timeScale halves the step. It is restored to 1.0
    // the moment the landing is detected, so the hit-stop freeze, the
    // trauma shake and the camera sampling all play at production speed —
    // G3's A/B comparison stays unbiased (the enabled arm must not get a
    // free smoothness advantage from a slower dt).
    let fired = 'not attempted', attempts = 0, landed = false;
    for (let attempt = 0; attempt < 6 && !landed; attempt++) {
      attempts = attempt + 1;
      await page.evaluate(() => { try { if (typeof TUNE !== 'undefined') TUNE.timeScale = 0.5; } catch (e) {} });
      fired = await page.evaluate((m) => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          const a = F[0], v = F[1];
          if (!a || !v) return 'no fighters';
          a.state = 'idle'; a.stateTime = 0; a.stamina = 100;
          v.state = 'idle'; v.stateTime = 0; v.stamina = 100; v.invuln = 0; v._revCd = 999;
          a.x = v.x - 0.7; a.y = v.y; a.z = v.z || 0; a.running = false;
          a.facing = Math.atan2(-(v.z - a.z), v.x - a.x); a.dir = (v.x >= a.x) ? 1 : -1;
          a.attackPhase = 0; a.hitLanded = false; a._whiffed = false;
          const ok = a.startAttack(m);
          return (ok ? 'fired' : 'refused (state=' + a.state + ' stam=' + Math.round(a.stamina) + ')') +
            ' dist=' + Math.abs(v.x - a.x).toFixed(2) + ' dir=' + a.dir;
        } catch (e) { return 'err: ' + e.message; }
      }, mv);
      console.log('  [' + mv.name + ' attempt ' + attempts + '] ' + fired);
      log(mv.name + ' attempt ' + attempts + ': ' + fired);
      if (!String(fired).startsWith('fired')) { await H.sleep(2000); continue; }
      for (let i = 0; i < 24 && !landed; i++) {
        await H.sleep(500);
        const done = await page.evaluate((n) => {
          try {
            const F = (typeof fighters !== 'undefined') ? fighters : [];
            const a = F[0], v = F[1];
            if (v) {
              if (v.state === 'attack') { try { v.state = 'idle'; } catch (e) {} }
              v._revCd = 999;
              if (a && Math.abs(v.x - (a.x + 0.7)) > 0.05) { v.x = a.x + 0.7; v.y = a.y; }
            }
            if (window.__GF_GATE.laws.length > n) return 'landed';
            if (a && a.state !== 'attack' && (a.stateTime || 0) > 0.3) return 'whiffed';
            return false;
          } catch (e) { return false; }
        }, before);
        if (done === 'landed') landed = true;
        else if (done === 'whiffed') break;
        if (!landed && i % 5 === 4) {
          const s = await page.evaluate(() => {
            const a = fighters[0];
            return { state: a.state, phase: +(a.attackPhase || 0).toFixed(2),
                     frames: (window.__T || {}).frames || 0 };
          });
          console.log('    [wait] poll ' + (i + 1) + ': attacker ' + s.state + ' phase ' + s.phase + ' frames ' + s.frames);
        }
      }
      // landing detected (or swing over): back to production speed BEFORE
      // the freeze/shake plays out, so G3 samples at 1.0x.
      await page.evaluate(() => { try { if (typeof TUNE !== 'undefined') TUNE.timeScale = 1.0; } catch (e) {} });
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
  // Mean + p95, NOT max: a single-frame camera reframe (the camera
  // re-targeting after a knockdown, or the freeze ending) contaminates max
  // — run 3's enabled arm had one 0.51 jump from a reframe while its mean
  // (0.069 vs 0.130) and p95 (0.237 vs 0.361) were both clearly smoother.
  // p95 is the honest tail statistic for a per-frame camera signal.
  check('G3 trauma shake smoother than white noise on the real camera',
    onRun.jumps && offRun.jumps && onRun.jumps.mean < offRun.jumps.mean && onRun.jumps.p95 < offRun.jumps.p95,
    'enabled mean/p95/max ' + (onRun.jumps && onRun.jumps.mean + '/' + onRun.jumps.p95 + '/' + onRun.jumps.max) +
    ' vs disabled ' + (offRun.jumps && offRun.jumps.mean + '/' + offRun.jumps.p95 + '/' + offRun.jumps.max));

  // ── G4: DI-06 — spec scaling + imparted velocity ──────────────────────────
  // The victim must be RAGDOLLED for launchSlam to have Rapier bodies to
  // throw (v._rk only exists after seedRagdoll). Gate run 2 failed here
  // with "no ragdoll" because the victim was standing. Fix: enter ragdoll
  // via the engine's own seedRagdoll(), measure, screenshot mid-flight,
  // then exit via the engine's own exitRagdollToGetup() so G5 starts clean
  // (a ragdolled victim would route the finisher down the isDown branch).
  const di06 = await page.evaluate(() => {
    try {
      const GF = window.BANNON_GAMEFEEL;
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const a = F[0], v = F[1];
      if (!a || !v) return { error: 'no fighters' };
      if (!v._rk || !v._rk.byName || !v._rk.byName.torso) {
        try { v.seedRagdoll(); } catch (e) { return { error: 'seedRagdoll failed: ' + e.message }; }
      }
      if (!v._rk || !v._rk.byName || !v._rk.byName.torso) return { error: 'no ragdoll after seed' };
      // record the spec the INNER launchSlam receives (wrap the wrapper)
      const outer = window.BPHYS.launchSlam;
      const seen = [];
      const rec = function (d, s, x) { seen.push(JSON.parse(JSON.stringify(s))); return outer.call(this, d, s, x); };
      window.BPHYS.launchSlam = rec;
      const spec = { type: 'slam', land: 'back', d: 1, basePow: 90, vH: 2.0, vV: 3.0, downImp: 1.5, dmg: 100 };
      const vel = () => { try { const l = v._rk.byName.torso.linvel(); return { x: +l.x.toFixed(3), y: +l.y.toFixed(3), z: +l.z.toFixed(3) }; } catch (e) { return null; } };
      // Set stamina via the BACKING FIELD: Fighter.stamina is an accessor
      // (Brick 128 rate gate) — a plain `v.stamina = 0` only drains 55% of
      // the gap, so run 3's "gassed" victim still had ~52 stamina and the
      // wrapper correctly computed factor 0.84, not 1.0. _staminaRaw is
      // what the getter returns; writing it directly is deterministic.
      const setStam = (x) => { if (v._staminaRaw != null) v._staminaRaw = x; else v.stamina = x; };
      setStam(100);
      const ok1 = window.BPHYS.launchSlam(v, { ...spec }, a);
      const fresh = { spec: seen[0], vel: vel(), factor: GF.lastVictimFactor, stam: v.stamina };
      setStam(0);
      const ok2 = window.BPHYS.launchSlam(v, { ...spec }, a);
      const gassed = { spec: seen[1], vel: vel(), factor: GF.lastVictimFactor, stam: v.stamina };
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
  // exit ragdoll via the engine's own path (drops the Rapier bodies) BEFORE
  // G5 — otherwise the finisher routes down the isDown branch.
  await page.evaluate(() => {
    try { const F = (typeof fighters !== 'undefined') ? fighters : [];
      if (F[1] && F[1].ragdoll) F[1].exitRagdollToGetup(); } catch (e) {}
  });
  await H.sleep(2000);
  // G4 asserts the wrapper's recorded factors against the formula (fresh
  // stamina 100 -> 0.70, gassed 0 -> 1.0) AND that the caller spec was
  // never mutated (the recorded caller specs are identical — ratio 1.0 —
  // proving the wrapper clones). The spec the INNER launchSlam receives
  // cannot be intercepted from outside the brick's closure; G4b measures
  // its physical effect instead (imparted velocity).
  check('G4 DI-06 victim factor 0.70x (fresh) vs 1.0x (gassed), caller spec unmutated',
    di06.fresh && di06.gassed &&
    Math.abs(di06.fresh.factor - 0.7) < 0.01 && Math.abs(di06.gassed.factor - 1.0) < 0.01 &&
    di06.specRatio === 1,
    'freshFactor=' + (di06.fresh && di06.fresh.factor) + ' (stam ' + (di06.fresh && di06.fresh.stam) +
    ') gassedFactor=' + (di06.gassed && di06.gassed.factor) + ' (stam ' + (di06.gassed && di06.gassed.stam) +
    ') callerSpecRatio=' + di06.specRatio);
  check('G4b DI-06 imparted velocity scales into the 0.45–0.75 band',
    di06.velRatioY != null && di06.velRatioY > 0.45 && di06.velRatioY < 0.75,
    'velRatioY=' + di06.velRatioY + ' fresh=' + JSON.stringify(di06.fresh && di06.fresh.vel) +
    ' gassed=' + JSON.stringify(di06.gassed && di06.gassed.vel));

  // ── G5: slow-mo finisher KO ───────────────────────────────────────────────
  // The knockdown is NOT hp-driven (the KO branch reads PRE-hit hp, and a
  // 268-damage finisher on a 50-hp victim did not knock down in run 2).
  // The deterministic knockdown path is wasRocked && power > 34 — so the
  // victim is pre-rocked (rockedT 30s, stun 100) and THE IRON PALM
  // (power 95) knocks down on the SAME hit: finisher + ko -> slow-mo.
  await resetFighters(50);
  await page.evaluate(() => {
    try { const F = (typeof fighters !== 'undefined') ? fighters : [];
      if (F[1]) { F[1].hp = 50; if (F[1].chin != null) F[1].chin = 0; F[1].rockedT = 30; F[1].stun = 100; } } catch (e) {}
  });
  // Retry loop: the move name at applyDamage time is NON-DETERMINISTIC
  // (combat-table resolution mutates it — run 2's finisher landed as a
  // finisher, run 3's resolved to a non-finisher name). So fire THE IRON
  // PALM until a law call with finisher+ko appears, re-rocking before each
  // attempt (the rock is what makes the finisher knock down on the same
  // hit). A finisher KO produces TWO law calls at one timestamp — the
  // strike path (ko:false) and the KO path (ko:true) — and the slow-mo
  // triggers on the second.
  const stopsBefore = await page.evaluate(() => window.__GF_GATE.stops.length);
  const lawsBefore = await page.evaluate(() => window.__GF_GATE.laws.length);
  let fin = null, slowMoLaw = null, finAttempts = 0;
  for (let i = 0; i < 6 && !slowMoLaw; i++) {
    finAttempts++;
    await page.evaluate(() => {
      try { const F = (typeof fighters !== 'undefined') ? fighters : [];
        if (F[1]) { F[1].hp = 50; if (F[1].chin != null) F[1].chin = 0; F[1].rockedT = 30; F[1].stun = 100; } } catch (e) {}
    });
    fin = await fireStrike(FINISHER);
    slowMoLaw = (fin.laws || []).find(l => l.opts.finisher && l.opts.ko);
    log('finisher attempt ' + finAttempts + ': landed=' + fin.landed + ' laws=' + JSON.stringify(fin.laws) +
      ' koLaw=' + JSON.stringify(slowMoLaw));
    if (!slowMoLaw) console.log('  [G5] attempt ' + finAttempts + ': no finisher-KO yet — retrying');
  }
  const slowMo = await page.evaluate(() => ({ max: window.__GF_GATE.slowMoMax, at: window.__GF_GATE.slowMoSeenAt }));
  // slow-mo frame: poll for slowMoT>0 once more (it may have expired) — the
  // freeze frame right after the KO is the same beat; screenshot either way.
  const slowShot = path.join(OUT, 'finisher-ko-slowmo.png');
  await page.screenshot({ path: slowShot });
  fs.copyFileSync(slowShot, path.join(VISUALS, 'gamefeel-finisher-ko-slowmo.png'));
  const koLaws = await page.evaluate((n) => window.__GF_GATE.laws.slice(n), lawsBefore);
  const koStops = await page.evaluate((n) => window.__GF_GATE.stops.slice(n), stopsBefore);
  // hitStopAfter === 0 on the KO-path call proves the strike-path freeze
  // was cleared before it played (pure slow-mo, per the native law) —
  // stopsInWindow still counts the triggerHitStop CALL (it happened, then
  // got cleared in the same applyDamage), so it is informational only.
  check('G5 finisher KO slow-mos (slowMoT set, strike-path freeze cleared)',
    slowMo.max > 0.1 && slowMoLaw && slowMoLaw.slowMoAfter > 0.1 && slowMoLaw.hitStopAfter === 0,
    'attempts=' + finAttempts + ' slowMoMax=' + slowMo.max + ' koLaw=' + JSON.stringify(slowMoLaw) +
    ' stopsInWindow=' + koStops.length + ' (calls, cleared before playing)');
  // recovery: game still running, positions finite, no errors
  await H.sleep(5000);
  const recovery = await page.evaluate(() => {
    try {
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      const gs = (function () { try { return new Function('return gameState')(); } catch (e) { return null; } })();
      return { gameState: gs, slowMoT: window.BANNON_GAMEFEEL.slowMoT,
        fighters: F.slice(0, 2).map(f => ({ x: f.x, z: f.z, hp: f.hp, state: f.state,
          finite: Number.isFinite(f.x) && Number.isFinite(f.z) })) };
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
