// gamefeel_diag3.cjs — diag2 showed the attack phase freezing at ~0.535 after
// a landed hit while rAF flies at 60fps. This probe answers: is poseAttack
// still being CALLED, and are the phase-step factors (DIRECTOR.combat.speed,
// STRIKE.speed, speedMultiplier, strikeMass) zero/NaN? Plus the __logErr
// buffer (update exceptions are swallowed by the loop's try/catch).
'use strict';
const fs = require('fs'), path = require('path');
const H = require('./harness_lib.cjs');
const OUT = H.arg('out', path.join(H.ROOT, 'dist', 'playtest', 'gamefeel_diag3_' + Date.now()));
const PORT = parseInt(H.arg('port', process.env.BANNON_PORT || '8931'), 10);
fs.mkdirSync(OUT, { recursive: true });
const STRAIGHT = { name: 'CAL STRAIGHT', cat: 'STRIKE', limb: 'RIGHT', traj: 'STRAIGHT', height: 'HIGH', power: 50, speed: 65, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' };
(async () => {
  const g = await H.bootGame({ outDir: OUT, port: PORT, vw: 640, vh: 360 });
  const { page, pageErrors } = g;
  const matchup = await H.selectAndFight(g, 'BANNON', 'VIPER');
  if (!matchup) { console.log('NO MATCH'); process.exit(2); }
  console.log('match live:', matchup);
  await H.sleep(2000);
  await page.evaluate(() => {
    window.__GF_D3 = { pose: 0, updErrs: [] };
    const oPose = Fighter.prototype.poseAttack;
    Fighter.prototype.poseAttack = function () { window.__GF_D3.pose++; return oPose.apply(this, arguments); };
    const oLog = window.__logErr;
    window.__logErr = function (m, e) { window.__GF_D3.updErrs.push(m + ' :: ' + (e && e.message)); if (oLog) return oLog.apply(this, arguments); };
  });
  await page.evaluate(() => { try { if (typeof TUNE !== 'undefined') TUNE.timeScale = 0.5; } catch (e) {} });
  const fired = await page.evaluate((m) => {
    const a = fighters[0], v = fighters[1];
    v.state = 'idle'; v.stateTime = 0; v.stamina = 100; v.invuln = 0; v._revCd = 999;
    a.x = v.x - 0.7; a.z = v.z || 0; a.state = 'idle'; a.stateTime = 0; a.stamina = 100;
    a.facing = Math.atan2(-(v.z - a.z), v.x - a.x); a.dir = (v.x >= a.x) ? 1 : -1;
    a.attackPhase = 0; a.hitLanded = false; a._whiffed = false;
    return { ok: a.startAttack(m) };
  }, STRAIGHT);
  console.log('fired:', JSON.stringify(fired));
  for (let i = 0; i < 30; i++) {
    const s = await page.evaluate((idx) => {
      const a = fighters[0], v = fighters[1], D = window.__GF_D3;
      let dirSpeed = 'n/a', strikeSpeed = 'n/a', mass = 'n/a';
      try { dirSpeed = (typeof DIRECTOR !== 'undefined' && DIRECTOR.combat) ? DIRECTOR.combat.speed : 'no-director'; } catch (e) { dirSpeed = 'ERR'; }
      try { strikeSpeed = (function () { try { return new Function('return (typeof STRIKE!=="undefined"?STRIKE.speed:null)')(); } catch (e) { return 'ERR'; } })(); } catch (e) { strikeSpeed = 'ERR'; }
      try { mass = a.strikeMass ? a.strikeMass() : 'no-fn'; } catch (e) { mass = 'ERR:' + e.message; }
      return { t: +(idx * 0.2).toFixed(1), state: a.state, phase: +a.attackPhase.toFixed(4),
        pose: D.pose, updErrs: D.updErrs.length, dirSpeed, strikeSpeed,
        profSpd: a.speedMultiplier, mass, vHp: Math.round(v.hp),
        move: a.attackData ? a.attackData.name : 'no-attackData',
        moveSpeed: a.attackData ? a.attackData.speed : null,
        frames: (window.__T || {}).frames || 0 };
    }, i);
    console.log(JSON.stringify(s));
    await H.sleep(200);
  }
  const errs = await page.evaluate(() => window.__GF_D3.updErrs.slice(0, 10));
  console.log('update errors:', errs.length ? JSON.stringify(errs, null, 1) : 'none');
  console.log('page errors:', pageErrors.length);
  await H.closeGame(g, OUT, 'gamefeel_diag3', {});
  process.exit(0);
})().catch(e => { console.error('DIAG3 FATAL', e); process.exit(1); });
