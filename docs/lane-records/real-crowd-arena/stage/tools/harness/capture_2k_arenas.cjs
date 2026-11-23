#!/usr/bin/env node
// capture_2k_arenas.cjs — screenshots the four BANNON_ARENA_2K presets (RAW_2K / SMACKDOWN_2K /
// WRESTLEMANIA_2K / NXT_2K) plus the procedural FIRE PIT baseline, IN BANNON ITSELF. Same
// boot/serve pattern as arena_catalog_capture.cjs (served repo root, headless Chrome/SwiftShader,
// gameState==='menu' wait, startFight via MATCH_SETUP). Captures WAIT for the 2K GLBs to load
// (BANNON_ARENA_2K.status().ready) before screenshotting — never a mid-load frame.
//   node tools/harness/capture_2k_arenas.cjs <outDir> [preset]
//   preset: all | RAW_2K | SMACKDOWN_2K | WRESTLEMANIA_2K | NXT_2K | baseline
// Playwright comes from $PW or the local playwright install; the bundled Chromium is used
// (no /usr/bin/google-chrome dependency).
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'docs/arenas/img-2k';
const ONLY = process.argv[3] || 'all';
fs.mkdirSync(outDir, { recursive: true });
// G() has a 60 s timeout: a bare page.evaluate can hang FOREVER on an
// unresponsive renderer, freezing the run past every budget (capture_raw
// 2nd attempt 2026-11-21 hung 32 min with zero output). On timeout it
// returns the string 'undefined' — safe for every caller: the menu wait
// treats it as "not menu yet", the brick wait as "not loaded yet", and
// waitReady as "not ready" (no .ready field). Never return an object on
// timeout: the brick check breaks on any non-'undefined' value.
const G = (page, e) => Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  new Promise(res => setTimeout(() => res('undefined'), 60000))
]);
const PRESETS = ['RAW_2K', 'SMACKDOWN_2K', 'WRESTLEMANIA_2K', 'NXT_2K'];
(async () => {
  const port = +(process.env.PORT || 8942);
  const srv = await serve(port);
  const browser = await chromium.launch({ headless: true,
    // CHROME_PATH overrides; default is this VM's installed Playwright build
    // (Playwright 1.55 expects chromium_headless_shell-1187, which is absent;
    // chromium-1255 is installed). On another machine, set CHROME_PATH or
    // remove executablePath to use the Playwright default.
    executablePath: process.env.CHROME_PATH || '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 720 } });
  const page = await ctx.newPage();
  const errs = []; page.on('pageerror', e => errs.push(String(e.message).split('\n')[0].slice(0, 160)));
  page.on('console', m => { if (m.type() === 'warning' && /ARENA_2K/.test(m.text())) errs.push('console: ' + m.text().slice(0, 160)); });
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000; while (Date.now() < end){ if ((await G(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(500); }
  await sleep(3000);
  // WAIT FOR THE BRICK: the 4.3 MB engine script executes for minutes under load
  // and the brick (appended at the end of the HTML) only runs after it. gameState
  // reaches 'menu' BEFORE the brick exists — switching presets before it loads
  // silently stays on BUC (this is why RAW_2K "failed" in the first capture run,
  // and again in the chain's RAW run when the 600 s wait expired: the brick
  // appeared AFTER the switch, so the shots were BUC mislabeled as RAW).
  // 1200 s budget; if the brick never appears, FAIL FAST — never shoot BUC
  // and label it a 2K preset.
  const bend = Date.now() + 1200000;
  let brick = 'undefined';
  while (Date.now() < bend){ brick = await G(page, 'typeof window.BANNON_ARENA_2K'); if (brick !== 'undefined') break; await sleep(5000); }
  console.log('[2k] brick present:', brick);
  if (brick === 'undefined'){ console.log('[2k] FATAL: brick never loaded in 1200 s — aborting, do not trust any shots from this run'); await ctx.close(); await browser.close(); srv.close(); process.exit(1); }
  await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; new Function('return startFight')()(); });
  for (let i = 0; i < 40; i++){ const b = await G(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()'); if (b === true) break; await sleep(500); }
  await sleep(2000);
  await page.evaluate(() => {
    const st = document.createElement('style'); st.id = '__arenacap';
    st.textContent = 'body > *:not(#gameCanvas):not(canvas){visibility:hidden !important}';
    document.head.appendChild(st);
    const R = new Function('return renderer')();
    const o = R.render.bind(R);
    R.render = function(s, c){ const v = window.__CAM; if (v && c && c.isPerspectiveCamera){ c.position.set(v[0], v[1], v[2]); c.lookAt(v[3], v[4], v[5]); c.updateMatrixWorld(true); } return o(s, c); };
  });
  const shots = [];
  // Accumulate across per-preset runs: each run overwrites capture_2k.json,
  // so load the previous runs' shots first (deduped by name on write).
  try{
    const prev = JSON.parse(fs.readFileSync(path.join(outDir, 'capture_2k.json'), 'utf8'));
    if (prev && Array.isArray(prev.shots)) for (const s of prev.shots) if (s && s.name) shots.push(s);
  }catch(e){}
  async function snap(name, cam, meta){
    try{
    await page.evaluate(c => { window.__CAM = c; }, cam);
    await sleep(1800);
    const f = path.join(outDir, name + '.png');
    // Canvas readback (not page.screenshot): CDP screenshots time out under VM load.
    // Double-rAF then toDataURL inside the frame so the buffer is fresh.
    const dataUrl = await page.evaluate(() => new Promise((resolve) => {
      const grab = () => {
        try {
          const cv = document.querySelector('#gameCanvas') || document.querySelector('canvas');
          if (!cv) return resolve(null);
          resolve(cv.toDataURL('image/png'));
        } catch (e) { resolve(null); }
      };
      requestAnimationFrame(() => requestAnimationFrame(grab));
    })).catch(e => { console.log('shot fail', name, String(e).slice(0, 80)); return null; });
    if (dataUrl && dataUrl.startsWith('data:image/png')) {
      fs.writeFileSync(f, Buffer.from(dataUrl.slice('data:image/png;base64,'.length), 'base64'));
    } else { console.log('shot fail', name, 'no canvas data (black frame or missing canvas)'); }
    const info = await G(page, '({preset:window.ARENA_PRESET, arena2k:(window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null), fog:(function(){try{return new Function("return scene")().fog.density;}catch(e){return null;}})(), far:(function(){try{return new Function("return camera")().far;}catch(e){return null;}})(), meshes:(function(){var n=0,m2=0;try{new Function("return arenaGroup")().traverse(function(o){if(o.isMesh||o.isInstancedMesh){n++; if(o.visible===false)m2++;}});}catch(e){} return {total:n, hidden:m2};})()})');
    shots.push(Object.assign({ name, file: f, cam }, meta, info)); console.log('[shot]', name, JSON.stringify(info));
    // Incremental manifest: a runtime restart kills the run before the final
    // write, so persist after EVERY shot (the wide shot survived this way).
    // Dedupe by name so re-takes replace stale entries.
    try{
      const seen = new Set(); const dedup = [];
      for (const s of shots){ if (!seen.has(s.name)){ seen.add(s.name); dedup.push(s); } else { dedup[dedup.findIndex(x => x.name === s.name)] = s; } }
      fs.writeFileSync(path.join(outDir, 'capture_2k.json'), JSON.stringify({ shots: dedup, pageErrors: errs.slice(0, 30) }, null, 1));
    }catch(e){}
    }catch(e){
      // Per-shot failure (e.g. the browser died under load): record it and
      // let the run continue to the next shot instead of FATALing the run.
      console.log('shot fail', name, String(e).slice(0, 120));
      shots.push(Object.assign({ name, file: path.join(outDir, name + '.png'), cam, failed: true, error: String(e).slice(0, 200) }, meta));
      try{
        const seen = new Set(); const dedup = [];
        for (const s of shots){ if (!seen.has(s.name)){ seen.add(s.name); dedup.push(s); } else { dedup[dedup.findIndex(x => x.name === s.name)] = s; } }
        fs.writeFileSync(path.join(outDir, 'capture_2k.json'), JSON.stringify({ shots: dedup, pageErrors: errs.slice(0, 30) }, null, 1));
      }catch(_){}
    }
  }
  async function waitReady(key, timeoutMs){
    const t0 = Date.now();
    while (Date.now() - t0 < timeoutMs){
      const s = await G(page, 'window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null');
      if (s && s.ready) return s;
      if (s && s.states && Object.values(s.states).some(v => v === 'error')) return s;
      await sleep(1000);
    }
    return await G(page, 'window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null');
  }
  const WIDE = [0, 5.2, 9.5, 0, 2.2, -8];        // hard-cam side looking up the ramp at the stage
  const RING = [6.5, 3.2, 6.5, 0, 0.4, 0];        // three-quarter ringside view
  const BOWL = [0, 14, 26, 0, 6, -30];            // high wide: bowl + stage + truss rig
  // 0) procedural baseline: FIRE PIT theme (arenaIdx 0) + BUC preset
  if (ONLY === 'all' || ONLY === 'baseline'){
    await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset('BUC'); });
    await sleep(2000);
    await snap('baseline_firepit_buc_wide', WIDE, { kind:'baseline', preset:'BUC' });
    await snap('baseline_firepit_buc_ring', RING, { kind:'baseline', preset:'BUC' });
  }
  // 1) the four 2K presets
  const keys = ONLY === 'all' ? PRESETS : (ONLY === 'baseline' ? [] : [ONLY]);
  for (const key of keys){
    await page.evaluate(k => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset(k); }, key);
    const st = await waitReady(key, 300000);
    console.log('[2k] ready?', key, JSON.stringify(st));
    await sleep(2500);   // texture pop-in settle
    await snap('2k_' + key.toLowerCase() + '_wide', WIDE, { kind:'2k', preset:key });
    await snap('2k_' + key.toLowerCase() + '_ring', RING, { kind:'2k', preset:key });
    await snap('2k_' + key.toLowerCase() + '_bowl', BOWL, { kind:'2k', preset:key });
  }
  // 2) kill-switch check: disable -> 2K preset falls back to BUC (procedural)
  if (ONLY === 'all'){
    await page.evaluate(() => { window.BANNON_ARENA_2K.setEnabled(false); window.setArenaPreset('RAW_2K'); });
    await sleep(2000);
    const fb = await G(page, '({preset:window.ARENA_PRESET, enabled:window.BANNON_ARENA_2K.isEnabled()})');
    console.log('[2k] kill-switch fallback:', JSON.stringify(fb));
    await snap('2k_killswitch_fallback', WIDE, { kind:'killswitch', fallback: fb });
    await page.evaluate(() => { window.BANNON_ARENA_2K.setEnabled(true); });
  }
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; window.setArenaPreset('BUC'); });
  fs.writeFileSync(path.join(outDir, 'capture_2k.json'), JSON.stringify({ shots, pageErrors: errs.slice(0, 30) }, null, 1));
  await ctx.close(); await browser.close(); srv.close();
  console.log('done', shots.length, 'shots'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
