// capture_before_after.cjs — coordinator before/after screenshots for Mars's
// visual-proof rule (2026-11-19). Boots the integration build (muse/web-upgrade
// head) ONCE in headless Chromium via the repo harness and captures:
//   after-select.png       — upgraded select screen (MODEL + MOVESET cyclers)
//   after-fight.png        — PANTERA vs BANNON, defaults (GLB ring + Rapier ropes + real models)
//   before-fight.png       — same matchup, procedural ring + ropes off (the old look)
//   after-model-fight.png  — CAIN_ELIAS default model vs BANNON
//   before-model-fight.png — CAIN_ELIAS legacy model pick vs BANNON
// NO RELOADS: page.goto on an already-loaded page hangs at "commit" under CPU load
// (3x120s timeouts, 2026-11-19) — all five shots happen on ONE boot. Ring/ropes are
// switched with the LIVE runtime APIs (BANNON_RING_GLB.setSource /
// BANNON_ROPES_RAPIER.setEnabled), not localStorage+reload. Screenshots go through
// CDP (page.screenshot stalls on "waiting for fonts to load..." under load).
// Run: BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//      NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_RAPIER_LOCAL=1 \
//      BANNON_NO_VIDEO=1 BANNON_SKIP_SELECT=1 node capture_before_after.cjs
// Output: ~/workspace/bannon-upgrade-program/visuals/ (durable, NOT /tmp).
const path = require('path');
const fs = require('fs');
const ROOT = process.env.BANNON_REPO || '/home/hatch/workspace/bannon-upgrade';
const { bootGame, selectAndFight, sleep, closeGame } = require(path.join(ROOT, 'tools/harness/harness_lib.cjs'));
const OUT = process.env.BANNON_OUT || '/home/hatch/workspace/bannon-upgrade-program/visuals';
const PORT = 8914;
fs.mkdirSync(OUT, { recursive: true });

let CDP = null;
const shot = async (name) => {
  for (let a = 0; a < 3; a++) {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp screenshot timeout 90s')), 90000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      console.log('SHOT ' + name); return true;
    }
    catch (e) { console.log('WARN shot attempt ' + (a + 1) + ' failed ' + name + ': ' + String(e.message).slice(0, 120)); await sleep(3000); }
  }
  console.log('WARN shot FAILED 3x ' + name); return false;
};

(async () => {
  const g = await bootGame({ port: PORT, outDir: OUT, vw: 1024, vh: 640 });
  const { page, log, waitFor } = g;
  CDP = await page.context().newCDPSession(page);
  // GLB wait (Mars 2026-11-19 ~20:04): never screenshot before the real models
  // are loaded — a rigged GLB has f.model.userData.mapped.length >= 10
  // (models_verify.cjs); a procedural body has no mapped array. Polls every 3s,
  // returns false (shoot anyway, with a WARN) if the timeout is hit.
  const waitForGLBs = async (label, timeoutMs = 120000) => {
    const t0 = Date.now();
    while (Date.now() - t0 < timeoutMs) {
      const st = await page.evaluate(() => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : (window.FIGHTERS || []);
          return F.slice(0, 2).map(f => {
            try {
              const ud = (f.model && f.model.userData) || {};
              return { name: (f.opts && f.opts.name) || f.name || '?', mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0, hasModel: !!f.model };
            } catch (e) { return { name: '?', mapped: -1, hasModel: false }; }
          });
        } catch (e) { return []; }
      });
      if (st.length >= 2 && st.every(s => s.mapped >= 10)) {
        console.log('GLBs ready (' + label + '): ' + JSON.stringify(st) + ' in ' + ((Date.now() - t0) / 1000).toFixed(1) + 's');
        return true;
      }
      await sleep(3000);
    }
    console.log('WARN GLBs NOT ready after ' + (timeoutMs / 1000) + 's (' + label + ') — shooting anyway, models may be procedural');
    return false;
  };
  const fight = async (p1, p2, p1model) => {
    try {
      const m = await selectAndFight(g, p1, p2, null, null, p1model || null, null);
      console.log('match: ' + m);
    } catch (e) { console.log('WARN selectAndFight failed: ' + String(e.message).slice(0, 200)); }
    await sleep(10000);
    await waitForGLBs('fight ' + p1 + ' vs ' + p2);
  };
  const setRing = async (source, ropes) => {
    const r = await page.evaluate(([s, rp]) => {
      const out = {};
      try { if (window.BANNON_RING_GLB && window.BANNON_RING_GLB.setSource) { window.BANNON_RING_GLB.setSource(s); out.ring = s; } else out.ring = 'NO_API'; } catch (e) { out.ring = 'ERR ' + String(e.message).slice(0, 80); }
      try { if (window.BANNON_ROPES_RAPIER && window.BANNON_ROPES_RAPIER.setEnabled) { window.BANNON_ROPES_RAPIER.setEnabled(rp); out.ropes = rp; } else out.ropes = 'NO_API'; } catch (e) { out.ropes = 'ERR ' + String(e.message).slice(0, 80); }
      return out;
    }, [source, ropes]);
    console.log('ring set: ' + JSON.stringify(r));
    await sleep(3000);
  };

  // 1. Select screen (upgraded frontend) — wait for GLB previews to load first.
  try {
    await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
    const open = await waitFor(async () => page.evaluate(() => { const s = document.getElementById('csStart'); return !!(s && s.offsetParent !== null); }), 60000, 'select screen');
    console.log('select open: ' + open);
    await sleep(2000);
    await waitForGLBs('select');
    await shot('after-select.png');
  } catch (e) { console.log('WARN select phase: ' + String(e.message).slice(0, 150)); }

  // 2. AFTER fight — defaults (GLB ring + Rapier ropes + real models).
  await fight('PANTERA', 'BANNON');
  await shot('after-fight.png');

  // 3. BEFORE fight — procedural ring + ropes off (live API switch, no reload).
  await setRing('procedural', false);
  await fight('PANTERA', 'BANNON');
  await shot('before-fight.png');

  // 4. AFTER model — CAIN_ELIAS default vs BANNON (ring + ropes back to upgraded).
  await setRing('glb', true);
  await fight('CAIN_ELIAS', 'BANNON');
  await shot('after-model-fight.png');

  // 5. BEFORE model — CAIN_ELIAS legacy model pick vs BANNON.
  await fight('CAIN_ELIAS', 'BANNON', 'assets/models/CAIN_ELIAS_gear_repaired.glb');
  await shot('before-model-fight.png');

  const shots = fs.readdirSync(OUT).filter(f => f.endsWith('.png'));
  await closeGame(g, OUT, 'before-after', { shots });
  console.log('DONE shots=' + shots.join(','));
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
