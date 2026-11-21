// gamefeel_diag2.cjs — gate-run-5 post-mortem: after the first strike lands,
// every later strike freezes with the attacker stuck in 'attack' at phase 0
// while rAF flies at ~60fps. Fires TWO strikes (JAB, then STRAIGHT) and
// samples the sim state every 200ms: raw attackPhase (NaN-detected),
// hitStop, TUNE.timeScale, gameState, BANNON_PHASE combat, slowMoT,
// __lastDt, and the phase-step factors. Pinpoints which gate is frozen.
'use strict';
const fs = require('fs'), path = require('path');
const H = require('./harness_lib.cjs');

const OUT = H.arg('out', path.join(H.ROOT, 'dist', 'playtest', 'gamefeel_diag2_' + Date.now()));
const PORT = parseInt(H.arg('port', process.env.BANNON_PORT || '8931'), 10);
fs.mkdirSync(OUT, { recursive: true });
const JAB = { name: 'CAL JAB', cat: 'STRIKE', limb: 'LEFT JAB', traj: 'STRAIGHT', height: 'HIGH', power: 22, speed: 70, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' };
const STRAIGHT = { name: 'CAL STRAIGHT', cat: 'STRIKE', limb: 'RIGHT', traj: 'STRAIGHT', height: 'HIGH', power: 50, speed: 65, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' };

(async () => {
  const g = await H.bootGame({ outDir: OUT, port: PORT, vw: 640, vh: 360 });
  const { page, log, pageErrors } = g;
  const matchup = await H.selectAndFight(g, 'BANNON', 'VIPER');
  if (!matchup) { console.log('NO MATCH'); process.exit(2); }
  console.log('match live:', matchup);
  await H.sleep(2000);

  const sample = () => page.evaluate(() => {
    const a = fighters[0], v = fighters[1];
    const hs = (function () { try { return new Function('return (typeof hitStop!=="undefined"?hitStop:null)')(); } catch (e) { return 'ERR'; } })();
    const ts = (function () { try { return new Function('return (typeof TUNE!=="undefined"?TUNE.timeScale:null)')(); } catch (e) { return 'ERR'; } })();
    const gs = (function () { try { return new Function('return gameState')(); } catch (e) { return 'ERR'; } })();
    const ldt = (function () { try { return new Function('return (typeof window.__lastDt!=="undefined"?window.__lastDt:null)')(); } catch (e) { return 'ERR'; } })();
    let combat = 'n/a';
    try { combat = window.BANNON_PHASE && window.BANNON_PHASE.combatActive ? !!window.BANNON_PHASE.combatActive() : 'no-phase'; } catch (e) { combat = 'ERR'; }
    const GF = window.BANNON_GAMEFEEL;
    return { state: a.state, phaseRaw: a.attackPhase, phaseNaN: Number.isNaN(a.attackPhase),
      hitStop: hs, timeScale: ts, gameState: gs, combat, slowMoT: GF ? GF.slowMoT : 'no-brick',
      lastDt: ldt, frames: (window.__T || {}).frames || 0, vHp: v.hp, vState: v.state,
      atkStam: a.stamina, atkVarySpd: a.atkVary ? a.atkVary.spd : 'no-vary' };
  });
  async function fire(mv) {
    await page.evaluate(() => { try { if (typeof TUNE !== 'undefined') TUNE.timeScale = 0.5; } catch (e) {} });
    const r = await page.evaluate((m) => {
      const a = fighters[0], v = fighters[1];
      v.state = 'idle'; v.stateTime = 0; v.stamina = 100; v.invuln = 0; v._revCd = 999;
      a.x = v.x - 0.7; a.z = v.z || 0; a.state = 'idle'; a.stateTime = 0; a.stamina = 100;
      a.facing = Math.atan2(-(v.z - a.z), v.x - a.x); a.dir = (v.x >= a.x) ? 1 : -1;
      a.attackPhase = 0; a.hitLanded = false; a._whiffed = false;
      return { ok: a.startAttack(m), phase: a.attackPhase };
    }, mv);
    console.log('fired ' + mv.name + ': ' + JSON.stringify(r));
    return r;
  }
  async function watch(label, secs) {
    console.log('--- watch ' + label + ' (' + secs + 's) ---');
    for (let i = 0; i < secs * 5; i++) {
      const s = await sample();
      console.log(`t=${(i * 0.2).toFixed(1)}s state=${s.state} phase=${s.phaseRaw} NaN=${s.phaseNaN} hitStop=${s.hitStop} ts=${s.timeScale} gs=${s.gameState} combat=${s.combat} slowMo=${s.slowMoT} lastDt=${s.lastDt} frames=${s.frames} vHp=${Math.round(s.vHp)} varySpd=${s.atkVarySpd}`);
      await H.sleep(200);
    }
  }
  console.log('=== baseline (before any strike) ===');
  console.log(JSON.stringify(await sample()));
  await fire(JAB);
  await watch('JAB swing', 6);
  await page.evaluate(() => { try { if (typeof TUNE !== 'undefined') TUNE.timeScale = 1.0; } catch (e) {} });
  console.log('=== after JAB, timeScale restored ===');
  console.log(JSON.stringify(await sample()));
  await H.sleep(2000);
  await fire(STRAIGHT);
  await watch('STRAIGHT swing', 6);
  console.log('page errors:', pageErrors.length ? JSON.stringify(pageErrors.slice(0, 5)) : 'none');
  await H.closeGame(g, OUT, 'gamefeel_diag2', {});
  process.exit(0);
})().catch(e => { console.error('DIAG2 FATAL', e); process.exit(1); });
