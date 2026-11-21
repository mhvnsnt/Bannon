#!/usr/bin/env node
/* gamefeel_smoke.cjs — headless smoke test for the BANNON_GAMEFEEL brick.
 * Loads tools/physics/bricks/BANNON_GAMEFEEL.js in a VM sandbox with stubbed
 * engine globals (triggerHitStop, crowdReaction, BPHYS, FINISHER_MOVES) and
 * asserts the laws: hit-stop frames, trauma decay/shape, noise smoothness,
 * router formulas, finisher detection, slow-mo branching, and the DI-06
 * throw-arc wrapper. No browser, no game boot — the in-engine gate is
 * tools/harness/gamefeel_gate.cjs.
 *
 *   node tools/physics/gamefeel_smoke.cjs
 */
const fs = require('fs');
const path = require('path');
const vm = require('vm');

const BRICK = path.join(__dirname, 'bricks', 'BANNON_GAMEFEEL.js');

let failures = 0;
function check(name, cond, detail) {
  if (cond) { console.log('  PASS ' + name + (detail ? ' — ' + detail : '')); }
  else { failures++; console.log('  FAIL ' + name + (detail ? ' — ' + detail : '')); }
}
function approx(a, b, eps) { return Math.abs(a - b) <= (eps == null ? 1e-9 : eps); }

// ── sandbox: the engine surface the brick touches ────────────────────────────
function makeSandbox() {
  const sb = {
    console,
    Math, Object, JSON, setTimeout: () => 0, // no-op timer: the retry path must not fire when BPHYS exists
    __hitStop: 0, __hitStopCalls: [],
    __crowd: [],
    __slamCalls: [],
  };
  sb.window = sb;   // window.X and bare X are the same binding in the sandbox
  sb.triggerHitStop = function (d) {
    // longest-wins, like the real triggerHitStop
    sb.__hitStop = Math.max(sb.__hitStop, d);
    sb.__hitStopCalls.push(d);
  };
  sb.crowdReaction = function (p) { sb.__crowd.push(p); };
  sb.FINISHER_MOVES = {
    SHAOLIN_SHADOW: { name: 'THE IRON PALM', kind: 'strike' },
    LION_OF_PUNJAB: { name: 'THE UNITY BOMB', kind: 'grapple', pos: 'POWERBOMB', deliver: 'slam' },
  };
  sb.CHAR_FINISHERS = {
    BANNON: { name: 'BANNON BOMB', kind: 'grapple' },
    VIPER: 'VIPER STRIKE',
  };
  sb.BPHYS = {
    launchSlam: function (d, s, a) { sb.__slamCalls.push({ d, s, a }); return true; },
  };
  return sb;
}

function loadBrick(sb) {
  const ctx = vm.createContext(sb);
  vm.runInContext(fs.readFileSync(BRICK, 'utf8'), ctx);
  return sb.BANNON_GAMEFEEL;
}

console.log('== BANNON_GAMEFEEL smoke ==');

// ── 1. hit-stop law ─────────────────────────────────────────────────────────
{
  const GF = loadBrick(makeSandbox());
  check('law: 0 dmg = 2f base', GF.hitStopFrames(0, false, false) === 2);
  check('law: negative dmg clamps to 2f', GF.hitStopFrames(-50, false, false) === 2);
  check('law: finisher adds 4f', GF.hitStopFrames(0, true, false) === 6);
  check('law: KO adds 3f', GF.hitStopFrames(0, false, true) === 5);
  check('law: finisher+KO adds 7f', GF.hitStopFrames(0, true, true) === 9);
  check('law: caps at 12f', GF.hitStopFrames(100000, true, true) === 12);
  check('law: damage scales (slope>0)', GF.hitStopFrames(100, false, false) > GF.hitStopFrames(10, false, false));
  check('law: secs = frames/60', approx(GF.hitStopSecs(0, false, false), 2 / 60));
  // reference point: the calibrated slope puts a mid strike (~80 post-FIGHT_LEN
  // dmg — see verify-log.md) on ~4 frames, the native law's reference point.
  const mid = GF.hitStopFrames(80, false, false);
  check('law: mid strike ~4f (calibrated)', mid >= 3.5 && mid <= 4.5, 'got ' + mid.toFixed(2) + 'f');
}

// ── 2. trauma ───────────────────────────────────────────────────────────────
{
  const GF = loadBrick(makeSandbox());
  check('trauma: 5 m/s = 0.40', approx(GF.traumaFromImpact(5, false), 0.4));
  check('trauma: 8 m/s caps near 1', GF.traumaFromImpact(20, false) === 1);
  check('trauma: finisher +0.25', approx(GF.traumaFromImpact(5, true), 0.65));
  GF.addTrauma(0.6); GF.addTrauma(0.6);
  check('trauma: addTrauma caps at 1', approx(GF.trauma, 1));
  const o = GF.sample(0.016);
  check('trauma: sample bounded (|x|,|y| <= 0.4)', Math.abs(o.x) <= 0.4 && Math.abs(o.y) <= 0.4,
    'x=' + o.x.toFixed(3) + ' y=' + o.y.toFixed(3));
  check('trauma: amp = trauma^2', approx(o.amp, o.trauma * o.trauma, 1e-9));
  check('trauma: decay 1.2/s', approx(o.trauma, 1 - 1.2 * 0.016, 1e-9));
  // decay to zero within ~1s of sampling
  for (let i = 0; i < 70; i++) GF.sample(1 / 60);
  check('trauma: decays to 0', GF.trauma === 0);
}

// ── 3. noise: deterministic, in range, SMOOTH (not white) ───────────────────
{
  const GF = loadBrick(makeSandbox());
  const n = GF.feelNoise1D;
  check('noise: deterministic', n(3.7) === n(3.7));
  let inRange = true, maxStep = 0, prev = n(0);
  for (let t = 0; t <= 10; t += 1 / 60) {
    const v = n(t);
    if (v < 0 || v > 1) inRange = false;
    maxStep = Math.max(maxStep, Math.abs(v - prev));
    prev = v;
  }
  check('noise: range [0,1]', inRange);
  // White noise would step up to ~1.0 between adjacent samples; value noise
  // at 60 Hz steps a few hundredths. The smoothness IS the trauma upgrade.
  check('noise: smooth (max 1/60s step < 0.05)', maxStep < 0.05, 'max step ' + maxStep.toFixed(4));
  // end-to-end smoothness through sample(): 2s of shaking, vs the OLD white
  // noise line ((Math.random()-0.5)*camShake). The trauma shake glides; the
  // white noise teleports. Measured 2026-11-19: trauma mean jump 0.0126 /
  // max 0.1591 vs white-noise mean 0.4189 / max 0.9243 — 33x smoother on
  // average, ~6x smoother at worst. The max-jump bar is 0.25 (a fast move
  // at full trauma on the steepest noise slope), not 0.08 — the 11/13 Hz
  // channels are the native lane's deliberate choice ("fast enough to read
  // as impact"), and the mean is what the eye actually sees.
  GF.addTrauma(1);
  const jumps = [];
  let px = 0, py = 0, first = true;
  for (let i = 0; i < 120; i++) {
    const s = GF.sample(1 / 60);
    if (!first) jumps.push(Math.hypot(s.x - px, s.y - py));
    px = s.x; py = s.y; first = false;
  }
  const meanJump = jumps.reduce((a, b) => a + b, 0) / jumps.length;
  const maxJump = Math.max(...jumps);
  check('shake: mean frame jump < 0.05 (white noise: 0.42)', meanJump < 0.05, 'mean ' + meanJump.toFixed(4));
  check('shake: max frame jump < 0.25 (white noise: 0.92)', maxJump < 0.25, 'max ' + maxJump.toFixed(4));
}

// ── 4. camShake feeds trauma (the wiring the consumers rely on) ─────────────
{
  const sb = makeSandbox();
  const GF = loadBrick(sb);
  sb.camShake = 0.8;   // an existing call site wrote camShake
  const o = GF.sample(0.016);
  check('wiring: camShake raises trauma', o.trauma > 0.7, 'trauma ' + o.trauma.toFixed(3));
  check('wiring: shake follows camShake-fed trauma', Math.abs(o.x) + Math.abs(o.y) > 0);
}

// ── 5. router ───────────────────────────────────────────────────────────────
{
  const GF = loadBrick(makeSandbox());
  const p1 = GF.routeImpact(80, 5, false, false);
  check('router: 5 m/s crowd = 0.35', approx(p1.crowdExcite, 0.35));
  check('router: 5 m/s trauma = 0.40', approx(p1.traumaAdd, 0.4));
  const p2 = GF.routeImpact(80, 8, true, true);
  check('router: finisher KO crowd caps at 1', p2.crowdExcite === 1);
  const p3 = GF.routeImpact(80, null, false, false);
  check('router: null impactVel -> no trauma add (retrofit sites)', p3.traumaAdd === 0);
  check('router: hit-stop frames flow through', p1.hitStopFrames === GF.hitStopFrames(80, false, false));
}

// ── 6. triggerLaw: freeze vs slow-mo branching ──────────────────────────────
{
  const sb = makeSandbox();
  const GF = loadBrick(sb);
  GF.triggerLaw({ damage: 80, finisher: false, ko: false });
  check('triggerLaw: plain hit freezes (hitStop set)', sb.__hitStop > 0, sb.__hitStop.toFixed(3) + 's');
  check('triggerLaw: plain hit does not slow-mo', GF.slowMoT === 0);
  const before = sb.__hitStop;
  GF.triggerLaw({ damage: 1, finisher: false, ko: false });
  check('triggerLaw: longest-wins (shorter hit does not shorten)', sb.__hitStop === before);
  const sb2 = makeSandbox();
  const GF2 = loadBrick(sb2);
  GF2.triggerLaw({ damage: 80, finisher: true, ko: true });
  check('triggerLaw: finisher+KO slow-mos (slowMoT=0.2)', approx(GF2.slowMoT, 12 / 60));
  check('triggerLaw: finisher+KO does not hard-freeze', sb2.__hitStop === 0);
  check('triggerLaw: slow-mo scale is 0.08', GF2.slowMoScale === 0.08);
  const sb3 = makeSandbox();
  const GF3 = loadBrick(sb3);
  GF3.triggerLaw({ damage: 80, finisher: true, ko: false, impactVel: 5 });
  check('triggerLaw: impactVel feeds trauma', GF3.trauma > 0.3, 'trauma ' + GF3.trauma.toFixed(2));
  check('triggerLaw: impactVel pops the crowd', sb3.__crowd.length === 1, JSON.stringify(sb3.__crowd));
}

// ── 7. finisher detection ───────────────────────────────────────────────────
{
  const GF = loadBrick(makeSandbox());
  check('finisher: FINISHER_MOVES name matches', GF.isFinisherMove({ name: 'THE IRON PALM' }));
  check('finisher: case-insensitive', GF.isFinisherMove({ name: 'the iron palm' }));
  check('finisher: CHAR_FINISHERS object form matches', GF.isFinisherMove({ name: 'BANNON BOMB' }));
  check('finisher: CHAR_FINISHERS string form matches', GF.isFinisherMove({ name: 'VIPER STRIKE' }));
  check('finisher: unknown move is not a finisher', !GF.isFinisherMove({ name: 'FIRE JAB' }));
  check('finisher: missing name is not a finisher', !GF.isFinisherMove({}));
  check('finisher: null move is not a finisher', !GF.isFinisherMove(null));
}

// ── 8. DI-06 throw-arc wrapper ──────────────────────────────────────────────
{
  const sb = makeSandbox();
  const GF = loadBrick(sb);
  check('DI-06: wrapper installed on load', GF.di06Installed === true);
  check('DI-06: wrapper flagged', sb.BPHYS.launchSlam.__gamefeel === 1);
  const spec = { basePow: 90, vH: 2.0, vV: 3.0, downImp: 1.5, type: 'slam', land: 'back' };
  const orig = { ...spec };
  sb.BPHYS.launchSlam({ stamina: 100 }, spec, {});
  const got = sb.__slamCalls[0].s;
  check('DI-06: fresh victim (stam 100) -> 0.70x basePow', approx(got.basePow, 63), 'got ' + got.basePow);
  check('DI-06: fresh victim -> 0.70x vH/vV/downImp',
    approx(got.vH, 1.4) && approx(got.vV, 2.1) && approx(got.downImp, 1.05));
  check('DI-06: caller spec untouched (cloned)', JSON.stringify(spec) === JSON.stringify(orig));
  check('DI-06: lastVictimFactor recorded', approx(GF.lastVictimFactor, 0.7));
  sb.BPHYS.launchSlam({ stamina: 0 }, spec, {});
  check('DI-06: gassed victim (stam 0) -> 1.0x (passes through)',
    sb.__slamCalls[1].s === spec, 'same object, no clone');
  sb.BPHYS.launchSlam({ stamina: 50 }, spec, {});
  check('DI-06: half-gassed victim (stam 50) -> 0.85x',
    approx(sb.__slamCalls[2].s.basePow, 76.5), 'got ' + sb.__slamCalls[2].s.basePow);
  sb.BPHYS.launchSlam({ stamina: 0.5 }, spec, {});
  check('DI-06: 0..1-scale stamina normalized (0.5 -> 0.85x)',
    approx(sb.__slamCalls[3].s.basePow, 76.5), 'got ' + sb.__slamCalls[3].s.basePow);
  // idempotent install: re-installing does not double-wrap (orig called once per call)
  const nBefore = sb.__slamCalls.length;
  GF.installLaunchSlamWrap();
  sb.BPHYS.launchSlam({ stamina: 100 }, spec, {});
  check('DI-06: reinstall does not double-wrap', sb.__slamCalls.length === nBefore + 1);
}

console.log(failures === 0 ? '\nALL PASS' : '\n' + failures + ' FAILURES');
process.exit(failures === 0 ? 0 : 1);
