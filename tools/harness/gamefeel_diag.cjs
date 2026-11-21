// gamefeel_diag.cjs — one-strike diagnostic: WHY do calibration strikes whiff/time out?
// Boots the game (same boot as gamefeel_calibrate.cjs), fires ONE CAL JAB, and
// samples the attacker's state/phase/flags + loop liveness every 100ms while
// logging every registerHit / applyDamage / triggerHitStop call with its
// computed values. Answers:
//   (1) does poseAttack run? (2) does registerHit fire, and with what inFront/dist?
//   (3) does applyDamage fire? (4) does the rAF loop survive the landing?
// Run: BANNON_CHROMIUM=... BANNON_SKIP_SELECT=1 BANNON_NO_VIDEO=1 BANNON_RAPIER_LOCAL=1
//      NODE_PATH=<playwright node_modules> node tools/harness/gamefeel_diag.cjs
'use strict';
const fs = require('fs'), path = require('path');
const H = require('./harness_lib.cjs');

const OUT = H.arg('out', path.join(H.ROOT, 'dist', 'playtest', 'gamefeel_diag_' + Date.now()));
const PORT = parseInt(H.arg('port', process.env.BANNON_PORT || '8931'), 10);
fs.mkdirSync(OUT, { recursive: true });

(async () => {
  const g = await H.bootGame({ outDir: OUT, port: PORT, vw: 640, vh: 360 });
  const { page, log, pageErrors, waitFor } = g;

  // render stub (same as calibration) — speed only, no effect on the sim
  const stub = await page.evaluate(() => {
    const st = { instance: false, proto: false, gl: [] };
    try {
      const r = (function () { try { return new Function('return (typeof renderer!=="undefined"?renderer:null)')(); } catch (e) { return null; } })();
      if (r && r.render) { r.render = function () {}; st.instance = true; }
    } catch (e) { st.instanceError = String(e && e.message || e); }
    try {
      for (const CT of [window.WebGLRenderingContext, window.WebGL2RenderingContext]) {
        if (!CT || !CT.prototype) continue;
        for (const m of ['drawArrays', 'drawElements', 'drawArraysInstanced', 'drawElementsInstanced', 'drawRangeElements']) {
          if (typeof CT.prototype[m] === 'function') { CT.prototype[m] = function () {}; st.gl.push(CT.name + '.' + m); }
        }
      }
    } catch (e) { st.glError = String(e && e.message || e); }
    return st;
  });
  console.log('render stub: ' + JSON.stringify(stub));
  const f0 = await page.evaluate(() => (window.__T || {}).frames || 0);
  await H.sleep(5000);
  const f1 = await page.evaluate(() => (window.__T || {}).frames || 0);
  console.log('menu frame rate: ' + ((f1 - f0) / 5).toFixed(1) + ' fps');

  // arm call-logging hooks
  const armed = await page.evaluate(() => {
    window.__GF_DIAG = { rh: [], ad: [], ths: [], pose: 0 };
    const D = window.__GF_DIAG;
    try {
      const oRH = window.registerHit;
      window.registerHit = function (attacker, move) {
        const opp = attacker.opponent ? attacker.opponent() : null;
        let info = { move: move && move.name, opp: !!opp };
        if (opp) {
          const dx = opp.x - attacker.x, dz = opp.z - attacker.z;
          const dist = Math.hypot(dx, dz);
          const f = attacker.forward ? attacker.forward() : { x: 1, z: 0 };
          const dot = dist > 0.001 ? (dx / dist) * f.x + (dz / dist) * f.z : 1;
          info = { ...info, dist: +dist.toFixed(3), dot: +dot.toFixed(3), inFront: dot > 0.35,
                   facing: +(attacker.facing || 0).toFixed(3), dir: attacker.dir,
                   ax: +attacker.x.toFixed(2), vx: +opp.x.toFixed(2),
                   vDown: opp.isDown ? opp.isDown() : null, vInvuln: +(opp.invuln || 0).toFixed(3) };
        }
        D.rh.push(info);
        return oRH.apply(this, arguments);
      };
      const oAD = window.applyDamage;
      window.applyDamage = function (victim, dmg, attacker, move) {
        D.ad.push({ dmg: +dmg.toFixed(1), move: move && move.name, vHp: victim && victim.hp });
        return oAD.apply(this, arguments);
      };
      const oTHS = window.triggerHitStop;
      window.triggerHitStop = function (d) { D.ths.push(+d.toFixed(4)); return oTHS.apply(this, arguments); };
      const oPose = Fighter.prototype.poseAttack;
      Fighter.prototype.poseAttack = function () { D.pose++; return oPose.apply(this, arguments); };
      return { rh: typeof window.registerHit, ad: typeof window.applyDamage, pose: typeof Fighter.prototype.poseAttack };
    } catch (e) { return { error: String(e) }; }
  });
  console.log('hooks armed:', JSON.stringify(armed));

  const matchup = await H.selectAndFight(g, 'BANNON', 'VIPER');
  if (!matchup) { console.log('NO MATCH; pageErrors:', JSON.stringify(pageErrors.slice(0, 5))); process.exit(2); }
  console.log('match live:', matchup);
  await H.sleep(1500);
  const spawn = await page.evaluate(() => {
    const a = fighters[0], v = fighters[1];
    return { ax: +a.x.toFixed(2), az: +a.z.toFixed(2), aFacing: +(a.facing || 0).toFixed(3), aDir: a.dir,
             vx: +v.x.toFixed(2), vz: +v.z.toFixed(2), vFacing: +(v.facing || 0).toFixed(3), vDir: v.dir,
             aState: a.state, vState: v.state, vHp: v.hp };
  });
  console.log('spawn:', JSON.stringify(spawn));

  const move = { name: 'CAL JAB', cat: 'STRIKE', limb: 'LEFT JAB', traj: 'STRAIGHT', height: 'HIGH', power: 22, speed: 70, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' };
  const fired = await page.evaluate((mv) => {
    const a = fighters[0], v = fighters[1];
    v.state = 'idle'; v.stateTime = 0; v.stamina = 100; v.invuln = 0;
    a.x = v.x - 0.7; a.z = v.z || 0; a.state = 'idle'; a.stateTime = 0; a.stamina = 100;
    a.facing = Math.atan2(-(v.z - a.z), v.x - a.x); a.dir = (v.x >= a.x) ? 1 : -1;
    a.attackPhase = 0; a.hitLanded = false; a._whiffed = false;
    const ok = a.startAttack(mv, 0.05);
    const f = a.forward();
    return { ok, facing: +a.facing.toFixed(3), fwdX: +f.x.toFixed(3), fwdZ: +f.z.toFixed(3),
             dist: +Math.hypot(v.x - a.x, v.z - a.z).toFixed(3), dir: a.dir, phase: a.attackPhase };
  }, move);
  console.log('fired:', JSON.stringify(fired));

  // sample every 100ms for 12s
  const timeline = [];
  for (let i = 0; i < 120; i++) {
    const s = await page.evaluate((idx) => {
      const a = fighters[0], v = fighters[1], D = window.__GF_DIAG;
      const hs = (function () { try { return new Function('return (typeof hitStop!=="undefined"?hitStop:0)')(); } catch (e) { return -1; } })();
      return { t: +(idx * 0.1).toFixed(1), state: a.state, phase: +(a.attackPhase || 0).toFixed(3),
               hitLanded: !!a.hitLanded, whiffed: !!a._whiffed, frames: (window.__T || {}).frames || 0,
               rh: D.rh.length, ad: D.ad.length, vHp: v.hp, vState: v.state, hitStop: +hs.toFixed(3) };
    }, i);
    timeline.push(s);
    if (i % 10 === 0) console.log(`t=${s.t}s state=${s.state} phase=${s.phase} hitLanded=${s.hitLanded} frames=${s.frames} rh=${s.rh} ad=${s.ad} vHp=${s.vHp} hitStop=${s.hitStop}`);
    await H.sleep(100);
  }
  const calls = await page.evaluate(() => ({ rh: window.__GF_DIAG.rh, ad: window.__GF_DIAG.ad, ths: window.__GF_DIAG.ths, pose: window.__GF_DIAG.pose }));
  console.log('registerHit calls:', JSON.stringify(calls.rh, null, 1));
  console.log('applyDamage calls:', JSON.stringify(calls.ad, null, 1));
  console.log('triggerHitStop calls:', JSON.stringify(calls.ths));
  console.log('poseAttack calls:', calls.pose);
  console.log('page errors:', pageErrors.length ? JSON.stringify(pageErrors.slice(0, 10), null, 1) : 'none');
  const framesEnd = timeline[timeline.length - 1].frames, framesMid = timeline[60].frames;
  console.log(`loop liveness: frames t=6s ${framesMid}, t=12s ${framesEnd} (delta ${framesEnd - framesMid} in 6s)`);
  const report = { spawn, fired, timeline, calls, pageErrors: pageErrors.slice(0, 10) };
  fs.writeFileSync(path.join(OUT, 'gamefeel_diag_report.json'), JSON.stringify(report, null, 2));
  console.log('report:', path.join(OUT, 'gamefeel_diag_report.json'));
  await H.closeGame(g, OUT, 'gamefeel_diag', report);
  process.exit(0);
})().catch(e => { console.error('DIAG FATAL', e); process.exit(1); });
