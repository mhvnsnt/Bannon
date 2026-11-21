#!/usr/bin/env node
/* gamefeel_probe.cjs — ONE question, answered empirically: what can a LATER
 * script (the BANNON_GAMEFEEL brick, the harness) actually SEE of the engine?
 *
 * Attempt 6's frame-rate gate failed with a surprise: the render stub
 * reported `renderer` AND `THREE.WebGLRenderer` as "not reachable" from
 * page.evaluate — even though the engine is classic scripts (no modules)
 * and three.min.js loads from assets/vendor. If the brick cannot see
 * camShake / triggerHitStop / applyDamage, the whole wiring design is wrong
 * and must be reworked (window bridges inside the engine, or the brick
 * injected INSIDE the engine's script block). This probe settles it before
 * another minute is spent on the gate.
 *
 * Also identifies WHICH applyDamage is live: the file assigns
 * window.applyDamage in 7 places (lines 3546, 21393, 29637, 32902, 34277,
 * 37116, 38636) plus the function declaration at 11289. The injector edits
 * the 11289 body's triggerHitStop lines — if a later implementation is live,
 * those edits are dead code.
 *
 *   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
 *   BANNON_SKIP_SELECT=1 BANNON_NO_VIDEO=1 BANNON_RAPIER_LOCAL=1 \
 *   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules \
 *   node tools/harness/gamefeel_probe.cjs
 */
const fs = require('fs');
const path = require('path');
const H = require('./harness_lib.cjs');

const OUT = H.arg('out', path.join(H.ROOT, 'dist', 'playtest', 'gamefeel_probe_' + Date.now()));
const PORT = parseInt(H.arg('port', process.env.BANNON_PORT || '8931'), 10);

(async () => {
  const g = await H.bootGame({ outDir: OUT, port: PORT, vw: 640, vh: 360 });
  const { page, log, pageErrors } = g;

  const vis = await page.evaluate(() => {
    const out = {};
    const names = ['THREE', 'renderer', 'scene', 'camera', 'clock', 'camShake',
      'hitStop', 'triggerHitStop', 'applyDamage', 'loop', 'fighters',
      'gameState', 'FIGHT_LEN', 'STRIKE', 'DMG_SCALE', 'BPHYS',
      'FINISHER_MOVES', 'CHAR_FINISHERS', 'Fighter', 'TUNE'];
    for (const n of names) {
      let bare = 'ERR', win = 'ERR';
      try { bare = new Function('return typeof ' + n)(); } catch (e) { bare = 'THREW:' + (e && e.message || e); }
      try { win = typeof window[n]; } catch (e) { win = 'THREW:' + (e && e.message || e); }
      out[n] = { bare, window: win };
    }
    // which applyDamage is live? (source head identifies the implementation)
    try {
      const s = window.applyDamage ? window.applyDamage.toString() : '';
      out.applyDamageLive = { head: s.slice(0, 300), len: s.length };
    } catch (e) { out.applyDamageLive = { error: String(e && e.message || e) }; }
    try { out.applyDamageBareEqWindow = new Function('return (typeof applyDamage!=="undefined" && applyDamage===window.applyDamage)')(); }
    catch (e) { out.applyDamageBareEqWindow = 'THREW:' + (e && e.message || e); }
    try { out.triggerHitStopLive = window.triggerHitStop ? window.triggerHitStop.toString().slice(0, 200) : null; }
    catch (e) { out.triggerHitStopLive = 'THREW'; }
    try { out.gameStateValue = new Function('return (typeof gameState!=="undefined"?gameState:null)')(); }
    catch (e) { out.gameStateValue = 'THREW'; }
    try { out.fightersLen = new Function('return (typeof fighters!=="undefined"?fighters.length:null)')(); }
    catch (e) { out.fightersLen = 'THREW'; }
    out.scripts = document.querySelectorAll('script').length;
    out.frames = (window.__T || {}).frames;
    return out;
  });
  console.log(JSON.stringify(vis, null, 1));
  const f0 = vis.frames || 0;
  await H.sleep(10000);
  const f1 = await page.evaluate(() => (window.__T || {}).frames || 0);
  console.log('fps sample: ' + f0 + ' -> ' + f1 + ' in 10s = ' + ((f1 - f0) / 10).toFixed(1) + ' fps');
  const report = { vis, fps10s: (f1 - f0) / 10, pageErrors: pageErrors.slice(0, 10), beats: g.beats };
  fs.writeFileSync(path.join(OUT, 'gamefeel_probe_report.json'), JSON.stringify(report, null, 1));
  await H.closeGame(g, OUT, 'gamefeel_probe', report);
  process.exit(0);
})().catch(e => { console.error('PROBE CRASH:', e); process.exit(2); });
