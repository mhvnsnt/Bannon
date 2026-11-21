#!/usr/bin/env node
/* gamefeel_calibrate.cjs — MEASURE the live damage / impact / hit-stop numbers
 * the BANNON_GAMEFEEL law must be calibrated against. Run BEFORE the brick
 * lands (baseline) and AFTER (verify the law's outputs against the same
 * strikes). No brick required: it only wraps the engine's own functions.
 *
 *   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
 *   BANNON_SKIP_SELECT=1 BANNON_NO_VIDEO=1 BANNON_RAPIER_LOCAL=1 \
 *   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules \
 *   node tools/harness/gamefeel_calibrate.cjs [--out tools/harness/out]
 *
 * WHAT IT MEASURES (per landed strike):
 *   - applyDamage args: raw dmg, move.power, move.name (the law's damage input
 *     is the POST-FIGHT_LEN dmg — recorded as dmgPost, computed the same way
 *     applyDamage does: round(raw / FIGHT_LEN), times attacker.powerMultiplier)
 *   - every triggerHitStop duration the engine requests (the CURRENT ad-hoc
 *     law's outputs — the new law must land in the same band for mid strikes
 *     and cap where the old one over-freezes)
 *   - impact back-calculated from strike-path durations:
 *     impact = (dur / STRIKE.hitstop - 0.05) * 650
 *   - peak camShake per strike window (trauma input scale)
 *   - slam s.dmg + s.basePow at _releaseSlam (the slam law's damage input)
 *
 * WHY NOT DERIVE IT FROM THE SOURCE: the damage chain (effPower -> DMG_SCALE
 * -> FIGHT_LEN -> powerMultiplier -> wakeBonus -> difficulty) has five
 * multipliers and two of them are live sliders. The measured numbers are the
 * truth; the source reading is the cross-check.
 *
 * RENDER STUB: this run measures game LOGIC (damage numbers, hit-stop
 * durations), not pixels — so after boot it stubs ALL drawing at the WebGL
 * level (drawElements/drawArrays + instanced variants on both WebGL and
 * WebGL2 prototypes, plus renderer.render instance + prototype for belt and
 * braces). SwiftShader rasterizes on the CPU, and on a loaded VM each
 * rendered frame costs seconds of wall time while the game loop is
 * dt-clamped to 0.05s — attempt 3 rendered 84 frames in 26 minutes and no
 * strike could ever reach its contact phase. Attempt 5 proved the
 * renderer.render stub ALONE is not enough: the composer wrapper (line
 * ~19139) captured the original render before the patch, and the
 * gpu-process kept burning ~12% CPU with frames still at ~19 s intervals.
 * The GL-level stub bypasses every wrapper — no draw call in the page can
 * reach the rasterizer. A frame-rate gate after the stub FAILS FAST if the
 * loop is still crawling (no more silent 25-minute runs). The stub is
 * calibration-only: the gate (gamefeel_gate.cjs) keeps real rendering
 * because its visual proof needs real frames.
 */
const fs = require('fs');
const path = require('path');
const H = require('./harness_lib.cjs');

const OUT = H.arg('out', path.join(H.ROOT, 'dist', 'playtest', 'gamefeel_cal_' + Date.now()));
const PORT = parseInt(H.arg('port', process.env.BANNON_PORT || '8931'), 10);

// power ladder: jab -> straight -> heavy -> spinning. Same shape as the AKI
// gate's JAB/GORE objects (combat-table fields for startAttack).
const STRIKES = [
  { name: 'CAL JAB', cat: 'STRIKE', limb: 'LEFT JAB', traj: 'STRAIGHT', height: 'HIGH', power: 22, speed: 70, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' },
  { name: 'CAL STRAIGHT', cat: 'STRIKE', limb: 'RIGHT', traj: 'STRAIGHT', height: 'HIGH', power: 50, speed: 65, style: 'BOXING', kind: 'strike', from: 'STANDING_FRONT' },
  { name: 'CAL HEAVY', cat: 'STRIKE', limb: 'RIGHT', traj: 'OVERHAND', height: 'HIGH', power: 88, speed: 55, style: 'powerhouse', kind: 'strike', from: 'STANDING_FRONT' },
  { name: 'CAL SPIN', cat: 'STRIKE', limb: 'RIGHT KICK', traj: 'SPINNING', height: 'HIGH', power: 95, speed: 55, style: 'powerhouse', kind: 'strike', from: 'STANDING_FRONT' },
];

(async () => {
  // 640x360: SwiftShader rasterizes on the CPU, so a quarter of the pixels is
  // a real frame-rate win on a loaded VM (attempt 3 at 1280x720 rendered 84
  // frames in 26 minutes — the game loop is dt-clamped to 0.05s/frame, so a
  // strike needs ~5 frames just to reach its contact phase).
  const g = await H.bootGame({ outDir: OUT, port: PORT, vw: 640, vh: 360 });
  const { page, log, pageErrors, waitFor } = g;

  // ── render stub (see header): logic-only run, pixels not needed ──────────
  // GL-level: every draw call in the page goes through these prototypes, so
  // no wrapper (composer included) can route around the stub.
  const stub = await page.evaluate(() => {
    const st = { instance: false, proto: false, gl: [] };
    window.__renderStub = { gl: {} };
    try {
      const r = (function () { try { return new Function('return (typeof renderer!=="undefined"?renderer:null)')(); } catch (e) { return null; } })();
      if (r && r.render) { window.__renderStub.instance = r.render; r.render = function () {}; st.instance = true; }
      else st.instanceError = 'renderer not reachable';
    } catch (e) { st.instanceError = String(e && e.message || e); }
    try {
      if (window.THREE && THREE.WebGLRenderer && THREE.WebGLRenderer.prototype.render) {
        window.__renderStub.proto = THREE.WebGLRenderer.prototype.render;
        THREE.WebGLRenderer.prototype.render = function () {};
        st.proto = true;
      } else st.protoError = 'THREE.WebGLRenderer not reachable';
    } catch (e) { st.protoError = String(e && e.message || e); }
    try {
      const NOOP = function () {};
      for (const CT of [window.WebGLRenderingContext, window.WebGL2RenderingContext]) {
        if (!CT || !CT.prototype) continue;
        for (const m of ['drawArrays', 'drawElements', 'drawArraysInstanced', 'drawElementsInstanced', 'drawRangeElements']) {
          if (typeof CT.prototype[m] === 'function') {
            window.__renderStub.gl[CT.name + '.' + m] = CT.prototype[m];
            CT.prototype[m] = NOOP;
            st.gl.push(CT.name + '.' + m);
          }
        }
      }
    } catch (e) { st.glError = String(e && e.message || e); }
    return st;
  });
  log('render stub: ' + JSON.stringify(stub));
  console.log('render stub: ' + JSON.stringify(stub));
  // ── frame-rate gate: prove the loop actually runs before burning the run ──
  const f0 = await page.evaluate(() => (window.__T || {}).frames || 0);
  await H.sleep(10000);
  const f1 = await page.evaluate(() => (window.__T || {}).frames || 0);
  const fps = (f1 - f0) / 10;
  console.log('frame-rate gate: ' + f0 + ' -> ' + f1 + ' frames in 10s = ' + fps.toFixed(1) + ' fps');
  log('frame-rate gate: ' + fps.toFixed(1) + ' fps');
  // Threshold 0.2 fps, not 5: a strike needs only ~5-10 game frames to reach
  // its contact phase, and the per-strike window is 240 s — even 0.5 fps
  // lands every strike in seconds-to-a-minute. The gate exists only to catch
  // a truly dead loop (attempt 3's 0.05 fps), not to demand a smooth game.
  // (The probe measured 1.2 fps at the menu on a quieter VM — the loop rate
  // tracks VM load, not the stub.)
  if (fps < 0.2) {
    console.log('FRAME-RATE GATE FAILED: the game loop is essentially dead (' + fps.toFixed(1) + ' fps) — aborting instead of burning 25 minutes. See the report.');
    const report = { error: 'frame-rate gate failed', fps, renderStub: stub, pageErrors: pageErrors.slice(0, 10) };
    fs.writeFileSync(path.join(OUT, 'gamefeel_calibrate_report.json'), JSON.stringify(report, null, 1));
    await H.closeGame(g, OUT, 'gamefeel_calibrate', report);
    process.exit(3);
  }

  // ── instrument: wrap triggerHitStop + applyDamage + _releaseSlam ──────────
  await page.evaluate(() => {
    window.__GF_CAL = { hits: [], stops: [], slams: [], shakePeak: 0, shakeSamples: [] };
    const arm = () => {
      try {
        if (window.triggerHitStop && !window.triggerHitStop.__gfCal) {
          const o = window.triggerHitStop;
          const w = function (d) {
            try { window.__GF_CAL.stops.push({ t: +(performance.now() / 1000).toFixed(2), dur: +d.toFixed(4) }); } catch (e) {}
            return o.apply(this, arguments);
          };
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__gfCal = 1;
          window.triggerHitStop = w;
        }
        if (window.applyDamage && !window.applyDamage.__gfCal) {
          const o = window.applyDamage;
          const w = function (opp, dmg, attacker, move, forceDown) {
            // Ground-truth dmgPost: the hp delta across the original call.
            // The formula (raw / FIGHT_LEN x powerMultiplier) UNDERSTATES it —
            // the style-damage wrapper multiplies dmg between this hook and
            // the base (diag 2026-11-19: raw 80.9, formula 56, actual hp loss
            // 74). The law inside applyDamage sees the hp-loss number, so
            // that is what the slope is set from. Regen between the two reads
            // is zero (same synchronous call).
            const hpBefore = opp ? opp.hp : null;
            const ret = o.apply(this, arguments);
            try {
              const fl = (window.FIGHT_LEN != null ? window.FIGHT_LEN : 1.45);
              let post = dmg / fl;
              if (attacker && attacker.powerMultiplier) post *= attacker.powerMultiplier;
              window.__GF_CAL.hits.push({ t: +(performance.now() / 1000).toFixed(2),
                dmgRaw: +dmg.toFixed(1), dmgPost: Math.round(post),
                dmgHp: (hpBefore != null && opp) ? +(hpBefore - opp.hp).toFixed(1) : null,
                power: move ? move.power : null, name: move ? move.name : null,
                forceDown: !!forceDown,
                oppHp: opp ? opp.hp : null });
            } catch (e) {}
            return ret;
          };
          for (const k of Object.keys(o)) { try { w[k] = o[k]; } catch (e) {} }
          w.__gfCal = 1;
          window.applyDamage = w;
        }
        // _releaseSlam is a Fighter method — wrap the prototype once fighters exist.
        if (typeof Fighter !== 'undefined' && Fighter.prototype._releaseSlam &&
            !Fighter.prototype._releaseSlam.__gfCal) {
          const o = Fighter.prototype._releaseSlam;
          const w = function () {
            try {
              const s = this._slam;
              if (s) window.__GF_CAL.slams.push({ t: +(performance.now() / 1000).toFixed(2),
                dmg: s.dmg, basePow: s.basePow, type: s.type, land: s.land,
                isBridge: !!s.isBridge, vH: s.vH, vV: s.vV, downImp: s.downImp });
            } catch (e) {}
            return o.apply(this, arguments);
          };
          w.__gfCal = 1;
          Fighter.prototype._releaseSlam = w;
        }
        return !!(window.triggerHitStop && window.triggerHitStop.__gfCal);
      } catch (e) { return false; }
    };
    window.__gfCalArm = arm;
    arm();
    // camShake sampler: rAF-rate while the page runs; records peaks only.
    (function sample() {
      try {
        const cs = (function () { try { return new Function('return (typeof camShake!=="undefined"?camShake:0)')(); } catch (e) { return 0; } })();
        const hs = (function () { try { return new Function('return (typeof hitStop!=="undefined"?hitStop:0)')(); } catch (e) { return 0; } })();
        if (cs > window.__GF_CAL.shakePeak) window.__GF_CAL.shakePeak = cs;
        if (cs > 0.01 || hs > 0) {
          const a = window.__GF_CAL.shakeSamples;
          if (a.length < 4000) a.push({ t: +(performance.now() / 1000).toFixed(2), cs: +cs.toFixed(3), hs: +hs.toFixed(3) });
        }
      } catch (e) {}
      requestAnimationFrame(sample);
    })();
  });
  await waitFor(async () => page.evaluate(() => { try { return window.__gfCalArm(); } catch (e) { return false; } }),
    30000, 'the calibration hooks to arm');
  log('calibration hooks armed');

  const matchup = await H.selectAndFight(g, 'BANNON', 'VIPER');
  if (!matchup) {
    log('no match started; pageErrors: ' + JSON.stringify(pageErrors.slice(0, 5)));
    const report = { error: 'no match', pageErrors: pageErrors.slice(0, 10) };
    fs.writeFileSync(path.join(OUT, 'gamefeel_calibrate_report.json'), JSON.stringify(report, null, 1));
    await H.closeGame(g, OUT, 'gamefeel_calibrate', report);
    process.exit(2);
  }
  log('match live: ' + matchup);
  await H.sleep(2000);
  // NO timeScale change: the phase-skip theory is dead at Oracle's ~49 fps
  // (the diag landed its strike on attempt 1 at full speed). timeScale 0.5
  // was a Hatch-VM workaround for 3 fps; on Oracle it only slows the run.

  const scale = await page.evaluate(() => {
    try {
      return {
        fightLen: (function () { try { return new Function('return (typeof FIGHT_LEN!=="undefined"?FIGHT_LEN:(window.FIGHT_LEN!=null?window.FIGHT_LEN:1.45))')(); } catch (e) { return null; } })(),
        dmgScale: (function () { try { return new Function('return (typeof DMG_SCALE!=="undefined"?DMG_SCALE:null)')(); } catch (e) { return null; } })(),
        strikeHitstop: (function () { try { return new Function('return (typeof STRIKE!=="undefined"?STRIKE.hitstop:null)')(); } catch (e) { return null; } })(),
        rapierReady: !!(window.BPHYS && window.BPHYS.ready && window.BPHYS.ready()),
        gamefeel: !!window.BANNON_GAMEFEEL,
      };
    } catch (e) { return { error: String(e && e.message || e) }; }
  });
  log('scale: ' + JSON.stringify(scale));

  // ── fire the ladder, one strike at a time ─────────────────────────────────
  // fireStrike: position (0.7 apart — the jab's reach at 0.9 stops 0.25
  // short of the victim's centre), face, fire, and RETRY if the swing ends
  // without landing. The CPU victim is pinned in range + idle every poll so
  // it cannot walk away mid-swing. Every attempt is logged to stdout.
  // Diag fixes (2026-11-19, Oracle attempt 2 post-mortem):
  //  - FACING IS SET EXPLICITLY (a.facing = atan2 toward the victim). The
  //    old code called a.setFacing(1), which DOES NOT EXIST — facing was
  //    whatever the last movement left (spawn facing is -0.827, not 0), so
  //    registerHit's inFront check (dot > 0.35) failed unpredictably.
  //  - REVERSALS SUPPRESSED (v._revCd = 999): the CPU AI rolls
  //    __tryReversal during the windup, which sets atk.hitLanded = true
  //    ("the strike never registers") + a 0.07s hit-stop — a whiff AND a
  //    contaminating stop in the data. Harness-only; the game is untouched.
  //  - FRESH STAMINA both fighters (100): removes the stamF variable from
  //    the damage chain, so the ladder measures power alone.
  //  - WAIT LOOP LOGS state/phase/frames every 5th poll: a stuck attacker
  //    or a dead loop is VISIBLE in the log instead of inferred from a
  //    timeout.
  async function fireStrike(mv) {
    const before = await page.evaluate(() => window.__GF_CAL.hits.length);
    let attempts = 0, fired = 'not attempted';
    for (let attempt = 0; attempt < 6; attempt++) {
      attempts = attempt + 1;
      fired = await page.evaluate((m) => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          const a = F[0], v = F[1];
          if (!a || !v) return 'no fighters';
          v.state = 'idle'; v.stateTime = 0; v.stamina = 100; v.invuln = 0; v._revCd = 999;
          a.x = v.x - 0.7; a.z = v.z || 0; a.state = 'idle'; a.stateTime = 0; a.stamina = 100;
          a.facing = Math.atan2(-(v.z - a.z), v.x - a.x); a.dir = (v.x >= a.x) ? 1 : -1;
          a.attackPhase = 0; a.hitLanded = false; a._whiffed = false;
          const ok = a.startAttack(m);
          return (ok ? 'fired' : 'refused (state=' + a.state + ' stam=' + Math.round(a.stamina) + ')') +
            ' dist=' + Math.abs(v.x - a.x).toFixed(2) + ' dir=' + a.dir + ' facing=' + (+a.facing.toFixed(2)) + ' phase=' + (a.attackPhase || 0);
        } catch (e) { return 'err: ' + e.message; }
      }, mv);
      console.log('  [' + mv.name + ' attempt ' + attempts + '] ' + fired);
      log(mv.name + ' attempt ' + attempts + ': ' + fired);
      if (!String(fired).startsWith('fired')) { await H.sleep(2000); continue; }
      // wait for the landing, or for the swing to end without one (then retry)
      let done = false;
      for (let i = 0; i < 40 && !done; i++) {
        await H.sleep(500);
        done = await page.evaluate((n) => {
          try {
            const F = (typeof fighters !== 'undefined') ? fighters : [];
            const a = F[0], v = F[1];
            if (v) {
              if (v.state === 'attack') { try { v.state = 'idle'; } catch (e) {} }
              v._revCd = 999;
              if (a && Math.abs(v.x - (a.x + 0.7)) > 0.05) { v.x = a.x + 0.7; v.y = a.y; }
            }
            if (window.__GF_CAL.hits.length > n) return 'landed';
            // swing over without a landing (attacker idle again, 10+ frames in) — retry
            if (a && a.state !== 'attack' && (a.stateTime || 0) > 0.3) return 'whiffed';
            return false;
          } catch (e) { return false; }
        }, before);
        if (!done && i % 5 === 4) {
          const s = await page.evaluate(() => {
            const a = fighters[0];
            return { state: a.state, phase: +(a.attackPhase || 0).toFixed(2),
                     frames: (window.__T || {}).frames || 0 };
          });
          console.log('    [wait] poll ' + (i + 1) + ': attacker ' + s.state + ' phase ' + s.phase + ' frames ' + s.frames);
        }
      }
      if (done === 'landed') return { fired, landed: true, attempts };
      console.log('  [' + mv.name + ' attempt ' + attempts + '] ' + (done || 'timeout') + ' — retrying');
    }
    return { fired, landed: false, attempts };
  }
  const perStrike = [];
  for (const mv of STRIKES) {
    const before = await page.evaluate(() => window.__GF_CAL.hits.length);
    const stopsBefore = await page.evaluate(() => window.__GF_CAL.stops.length);
    const r = await fireStrike(mv);
    log(mv.name + ': ' + r.fired + ' landed=' + r.landed + ' attempts=' + r.attempts);
    // let the hit-stop + shake play out before the next strike
    await H.sleep(3000);
    const hits = await page.evaluate((n) => window.__GF_CAL.hits.slice(n), before);
    const stops = await page.evaluate((n) => window.__GF_CAL.stops.slice(n), stopsBefore);
    perStrike.push({ move: mv.name, power: mv.power, fired: r.fired, landed: r.landed, attempts: r.attempts, hits, stops });
    log(mv.name + ': landed=' + r.landed + ' hits=' + JSON.stringify(hits) + ' stops=' + JSON.stringify(stops));
  }

  // ── collect + summarize ───────────────────────────────────────────────────
  // re-check Rapier now that frames have flowed (the boot-time read can be
  // false simply because no game frame had built the world yet).
  const scaleAfter = await page.evaluate(() => {
    try { return { rapierReady: !!(window.BPHYS && window.BPHYS.ready && window.BPHYS.ready()) }; }
    catch (e) { return { error: String(e && e.message || e) }; }
  });
  log('scale after ladder: ' + JSON.stringify(scaleAfter));
  const cal = await page.evaluate(() => window.__GF_CAL);
  const T = await page.evaluate(() => window.__T || {});
  const hs = (scale.strikeHitstop != null ? scale.strikeHitstop : 1);
  const stopsWithImpact = cal.stops.map(s => ({
    ...s,
    frames: +(s.dur * 60).toFixed(1),
    // back out the strike-path impact (only valid for strike-path stops)
    impactEst: +(((s.dur / hs) - 0.05) * 650).toFixed(0),
  }));
  const report = { scale, scaleAfter, renderStub: stub, perStrike, stops: stopsWithImpact,
    hits: cal.hits, slams: cal.slams, shakePeak: cal.shakePeak,
    shakeSamples: cal.shakeSamples.slice(0, 2000),
    pageErrors: pageErrors.slice(0, 10), frames: T.frames,
    stalls: (T.stalls || []).length, beats: g.beats };
  fs.writeFileSync(path.join(OUT, 'gamefeel_calibrate_report.json'), JSON.stringify(report, null, 1));
  console.log('\n===== GAMEFEEL CALIBRATION =====');
  console.log('scale: ' + JSON.stringify(scale));
  for (const s of perStrike) {
    console.log(s.move + ' (power ' + s.power + '): fired=' + s.fired + ' landed=' + s.landed);
    for (const h of s.hits) console.log('   hit: dmgRaw=' + h.dmgRaw + ' dmgPost(formula)=' + h.dmgPost + ' dmgHp(ground truth)=' + h.dmgHp + ' power=' + h.power);
    for (const st of s.stops) console.log('   stop: ' + st.dur + 's = ' + (st.dur * 60).toFixed(1) + 'f, impactEst=' + (((st.dur / hs) - 0.05) * 650).toFixed(0));
  }
  console.log('shake peak: ' + cal.shakePeak);
  console.log('slams: ' + JSON.stringify(cal.slams));
  console.log('page errors: ' + pageErrors.length);
  console.log('report: ' + OUT);
  await H.closeGame(g, OUT, 'gamefeel_calibrate', report);
  process.exit(0);
})().catch(e => { console.error('CALIBRATION CRASH:', e); process.exit(2); });
