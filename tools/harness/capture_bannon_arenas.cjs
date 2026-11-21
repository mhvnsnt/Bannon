#!/usr/bin/env node
// capture_bannon_arenas.cjs — screenshots Bannon's OWN 26 arenas (the BANNON_ARENAS_2K26
// brick) IN BANNON ITSELF: 18 *_2K presets x ring+wide, 3 theme pairings x ring+wide,
// 5 environments, the boot-default proof, the kill-switch fallback and the WWE-restore
// check. Same boot/serve pattern as capture_2k_arenas.cjs, with the crowd lane's two
// environment lessons baked in: canvas readback via toDataURL (page.screenshot times out
// under VM load) and a 600 s brick-wait (the 4.3 MB page parses for minutes and the bricks
// sit at the end of the file — gameState 'menu' arrives BEFORE they exist).
//   node tools/harness/capture_bannon_arenas.cjs <outDir> [group]
//   group: all | presets | themes | envs | checks | <PRESET_KEY> (e.g. AWE_2K)
// Shots are JPEGs (q85, 1280x720) matching the docs/arenas contact sheet. Existing shot
// files are SKIPPED (resume for free); set FORCE=1 to re-shoot. Per-shot state is written
// to capture_bannon_arenas.json after every shot (checkpointed).
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'docs/arenas/img-2k26-bannon';
const ONLY = process.argv[3] || 'all';
const FORCE = process.env.FORCE === '1';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e, timeoutMs) => { const t = timeoutMs || 30000; return Promise.race([
  page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) })),
  sleep(t).then(() => ({ __err: 'evaluate timeout ' + (t / 1000) + 's' }))
]); };
// saveCheckpoint is assigned inside the main IIFE once checkpoint() exists, so
// the top-level .catch can persist partial progress on a fatal error (e.g. the
// page dying to an OOM kill mid-capture).
let saveCheckpoint = () => {};
const PRESETS_2K = ['BUC_2K','BANNON_2K','AWE_2K','JPCW_2K','NWC_2K','LUCHA_2K','RISING_2K','MAPLE_2K','IRONDOJO_2K','SANDLOT_2K','OCTAGON_2K','LEGACY_2K','NETFED_2K','PROVING_2K','STICKUP_2K','HOLLYWOOD_2K','SHINOBI_2K','THE_PIT_2K'];
const THEME_PAIRS = [ { theme:'FIRE_PIT', idx:0, preset:'BUC_2K' }, { theme:'ICE_CAGE', idx:1, preset:'JPCW_2K' }, { theme:'VOID_DOJO', idx:2, preset:'BUC_2K' } ];
const ENVS = ['BACKSTAGE','PARKING','CITY','JAIL','GYM'];
(async () => {
  const port = +(process.env.PORT || 8943);
  const srv = await serve(port);
  const browser = await chromium.launch({ headless: true,
    // the .pw-tmp Playwright's default headless-shell build is missing from the cache;
    // pin the real Chromium 1255 binary (same fix as the crowd lane's capture script).
    executablePath: process.env.CHROME_PATH || '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    args: ['--single-process', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 720 } });
  const page = await ctx.newPage();
  const errs = []; let crashed = false; let pageDead = false;
  page.on('pageerror', e => errs.push(String(e.message).split('\n')[0].slice(0, 160)));
  page.on('console', m => { if (m.type() === 'warning' && /ARENAS_2K26|ARENA_2K/.test(m.text())) errs.push('console: ' + m.text().slice(0, 160)); });
  page.on('crash', () => { console.log('[FATAL] page crashed'); errs.push('PAGE CRASHED'); crashed = true; pageDead = true; });
  page.on('close', () => { console.log('[page] closed'); pageDead = true; });
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000; while (Date.now() < end){ if ((await G(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(500); }
  const BRICK_WAIT_S = +(process.env.BRICK_WAIT_S || 2400);
  console.log('[boot] gameState menu; waiting for bricks (' + BRICK_WAIT_S + ' s max)');
  // WAIT FOR THE BRICK: the 4.4 MB engine script executes for minutes under load
  // and the bricks (appended at the end of the HTML) only run after it. gameState
  // reaches 'menu' BEFORE the bricks exist. 2400 s budget (the crowd lane proved
  // 600 s is not enough under load; 1200 s expired with the parse still running
  // at load ~48 — the renderer needs ~150 s CPU and gets ~15% of one under
  // contention); if the brick never appears, FAIL FAST — never shoot BUC and
  // label it a 2K preset. Each poll is capped at 30 s so a hung evaluate cannot
  // stall the loop (the first smoke run hung 28 min on one pending evaluate
  // after the renderer went idle/OOM under load).
  const bend = Date.now() + BRICK_WAIT_S * 1000; const bstart = Date.now(); let bb = null; let lastLog = 0;
  while (Date.now() < bend){
    if (crashed) break;
    bb = await G(page, '({a26:typeof window.BANNON_ARENAS_2K26, a2k:typeof window.BANNON_ARENA_2K, ca:typeof window.BANNON_CREATE_ARENA_2K26, cs:typeof window.BANNON_CREATE_SHOW_2K26})');
    if (bb && bb.a26 === 'object') { console.log('[boot] bricks present:', JSON.stringify(bb)); break; }
    if (bb && bb.__err && /closed/.test(bb.__err)){ console.log('[boot] browser died mid-wait: ' + bb.__err); break; }
    const el = Math.round((Date.now() - bstart) / 1000);
    if (el - lastLog >= 60){ console.log('[boot] waiting ' + el + 's, last poll: ' + JSON.stringify(bb)); lastLog = el; }
    await sleep(5000);
  }
  if (!bb || bb.a26 !== 'object'){ console.log('[boot] FATAL: BANNON_ARENAS_2K26 never loaded in ' + BRICK_WAIT_S + ' s — aborting, do not trust any shots from this run'); await sleep(500); await ctx.close(); await browser.close(); srv.close(); process.exit(1); }
  const boot = await G(page, '({preset:window.ARENA_PRESET, arenas26:(window.BANNON_ARENAS_2K26?window.BANNON_ARENAS_2K26.status():null)})');
  console.log('[boot] preset at boot:', JSON.stringify(boot && boot.preset), '| cycle head:', boot && boot.arenas26 && boot.arenas26.cycleOrder && boot.arenas26.cycleOrder.slice(0, 6));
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
  const logPath = path.join(outDir, 'capture_bannon_arenas.json');
  function checkpoint(){ fs.writeFileSync(logPath, JSON.stringify({ boot, shots, pageErrors: errs.slice(0, 30) }, null, 1)); }
  saveCheckpoint = () => { try { checkpoint(); } catch (e) { /* best effort on a fatal path */ } };
  async function readback(file){
    const dataUrl = await page.evaluate(() => new Promise(res => {
      requestAnimationFrame(() => requestAnimationFrame(() => {
        try{
          const cv = document.getElementById('gameCanvas') || document.querySelector('canvas');
          res(cv ? cv.toDataURL('image/jpeg', 0.85) : null);
        }catch(e){ res(null); }
      }));
    }));
    if (!dataUrl) return false;
    fs.writeFileSync(file, Buffer.from(dataUrl.split(',')[1], 'base64'));
    return fs.statSync(file).size > 10000;
  }
  async function snap(name, cam, meta){
    const f = path.join(outDir, name + '.jpg');
    if (!FORCE && fs.existsSync(f) && fs.statSync(f).size > 10000){ console.log('[skip] exists', name); shots.push(Object.assign({ name, file: f, cam, skipped:true }, meta)); checkpoint(); return; }
    await page.evaluate(c => { window.__CAM = c; }, cam);
    await sleep(1800);
    let ok = await readback(f);
    if (!ok){ await sleep(2000); ok = await readback(f); }
    const info = await G(page, '({preset:window.ARENA_PRESET, env:(typeof window.CURRENT_ENV!=="undefined"?window.CURRENT_ENV:null), arenaIdx:(function(){try{return new Function("return arenaIdx")();}catch(e){return null;}})(), arenas26:(window.BANNON_ARENAS_2K26?window.BANNON_ARENAS_2K26.status():null), fog:(function(){try{return new Function("return scene")().fog.density;}catch(e){return null;}})(), far:(function(){try{return new Function("return camera")().far;}catch(e){return null;}})(), meshes:(function(){var n=0,m2=0;try{new Function("return arenaGroup")().traverse(function(o){if(o.isMesh||o.isInstancedMesh){n++; if(o.visible===false)m2++;}});}catch(e){} return {total:n, hidden:m2};})()})');
    shots.push(Object.assign({ name, file: f, cam, readbackOk: ok }, meta, info));
    console.log('[shot]', name, 'ok=' + ok, JSON.stringify({ preset: info.preset, reskin: info.arenas26 && info.arenas26.reskinState, counts: info.arenas26 && info.arenas26.reskinCount }));
    checkpoint();
  }
  async function waitReady2K(timeoutMs){
    const t0 = Date.now(); let lastLog = 0;
    while (Date.now() - t0 < timeoutMs){
      if (pageDead || crashed || page.isClosed()) return null;   // dead page: never poll to timeout
      // 120 s polls: GLB parsing blocks the main thread for 30 s+ stretches, so
      // the 30 s race timeout never saw a real status (run 7: all polls timed
      // out and the waits expired blind).
      const s = await G(page, 'window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null', 120000);
      if (s && s.ready) return s;
      if (s && s.states && Object.values(s.states).some(v => v === 'error')) return s;
      const el = Math.round((Date.now() - t0) / 1000);
      if (el - lastLog >= 30){ console.log('[2k] waiting ready ' + el + 's, last: ' + JSON.stringify(s && (s.ready !== undefined ? { ready: s.ready, states: s.states } : s))); lastLog = el; }
      await sleep(1000);
    }
    if (pageDead || crashed || page.isClosed()) return null;
    return await G(page, 'window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null', 120000);
  }
  async function waitReskin(timeoutMs){
    const t0 = Date.now(); let lastLog = 0;
    while (Date.now() - t0 < timeoutMs){
      if (pageDead || crashed || page.isClosed()) return null;   // dead page: never poll to timeout
      const s = await G(page, 'window.BANNON_ARENAS_2K26?window.BANNON_ARENAS_2K26.status():null', 120000);
      if (s && (s.reskinState === 'done' || s.reskinState === 'restored')) return s;
      const el = Math.round((Date.now() - t0) / 1000);
      if (el - lastLog >= 30){ console.log('[2k] waiting reskin ' + el + 's, last: ' + JSON.stringify(s && (s.reskinState !== undefined ? { reskinState: s.reskinState, counts: s.reskinCount } : s))); lastLog = el; }
      await sleep(1000);
    }
    if (pageDead || crashed || page.isClosed()) return null;
    return await G(page, 'window.BANNON_ARENAS_2K26?window.BANNON_ARENAS_2K26.status():null', 120000);
  }
  function shotExists(name){
    const f = path.join(outDir, name + '.jpg');
    return !FORCE && fs.existsSync(f) && fs.statSync(f).size > 10000;
  }
  const WIDE = [0, 5.2, 9.5, 0, 2.2, -8];        // hard-cam side looking up the ramp at the stage
  const RING = [6.5, 3.2, 6.5, 0, 0.4, 0];        // three-quarter ringside view
  const ENV = [0, 2.4, 5.5, 0, 1, -3];            // close view (environment fog closes in fast)
  const want = g => ONLY === 'all' || ONLY === g;
  // 0) boot-default proof (no preset switch — whatever the bricks booted to)
  if (want('checks')){
    await waitReady2K(120000);
    await waitReskin(60000);
    await sleep(2500);
    await snap('boot_default_wide', WIDE, { kind:'boot' });
  }
  // 1) the 18 Bannon 2K presets
  if (want('presets') || PRESETS_2K.indexOf(ONLY) >= 0){
    const keys = PRESETS_2K.indexOf(ONLY) >= 0 ? [ONLY] : PRESETS_2K;
    for (const key of keys){
      if (pageDead || crashed || page.isClosed()){ console.log('[preset] page dead — stopping'); break; }
      // SKIP-BEFORE-ATTACH (resume fix): if both shots exist, do NOT attach the
      // preset at all — attaching reloads its GLB set into the (never-disposed)
      // cache, so a resume re-attach of 9 done presets OOMs the page before it
      // reaches the remaining ones (full run 1 died at SANDLOT_2K this way).
      const wName = 'bannon_' + key.toLowerCase() + '_wide', rName = 'bannon_' + key.toLowerCase() + '_ring';
      if (shotExists(wName) && shotExists(rName)){
        console.log('[skip] preset', key, '(both shots exist)');
        shots.push({ name: wName, kind:'preset', preset:key, skipped:true });
        shots.push({ name: rName, kind:'preset', preset:key, skipped:true });
        checkpoint();
        continue;
      }
      await page.evaluate(k => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset(k); }, key);
      // Procedural-v1 presets (SANDLOT_2K, NETFED_2K) have no 2K set — the 2K
      // waits can never succeed for them, so skip the waits and shoot directly.
      const has2K = await G(page, 'window.BANNON_ARENAS_2K26&&window.BANNON_ARENAS_2K26.ARENAS["' + key + '"]?!!window.BANNON_ARENAS_2K26.ARENAS["' + key + '"].set:null');
      let st = null, rs = null;
      if (has2K){
        st = await waitReady2K(120000);
        rs = await waitReskin(60000);
      } else {
        console.log('[2k] procedural', key, '— no 2K wait');
        await sleep(2500);
      }
      console.log('[2k] ready?', key, JSON.stringify(st && st.ready), '| reskin:', JSON.stringify(rs && rs.reskinState), JSON.stringify(rs && rs.reskinCount));
      await sleep(2500);
      try {
        await snap('bannon_' + key.toLowerCase() + '_wide', WIDE, { kind:'preset', preset:key });
        await snap('bannon_' + key.toLowerCase() + '_ring', RING, { kind:'preset', preset:key });
      } catch (e) {
        // the page died (OOM kill) mid-capture: record it, checkpoint, stop —
        // later presets would fail identically against a dead page.
        console.log('[preset] FAILED', key, String(e.message || e).slice(0, 160));
        shots.push({ name: 'bannon_' + key.toLowerCase(), kind:'preset', preset:key, failed: String(e.message || e).slice(0, 200) });
        checkpoint();
        break;
      }
    }
  }
  // 2) theme pairings (ring theme + 2K preset)
  if (want('themes')){
    for (const t of THEME_PAIRS){
      if (pageDead || crashed || page.isClosed()){ console.log('[theme] page dead — stopping'); break; }
      const wName = 'theme_' + t.theme.toLowerCase() + '_' + t.preset.toLowerCase() + '_wide';
      const rName = 'theme_' + t.theme.toLowerCase() + '_' + t.preset.toLowerCase() + '_ring';
      if (shotExists(wName) && shotExists(rName)){
        console.log('[skip] theme', t.theme, t.preset, '(both shots exist)');
        shots.push({ name: wName, kind:'theme', theme:t.theme, preset:t.preset, skipped:true });
        shots.push({ name: rName, kind:'theme', theme:t.theme, preset:t.preset, skipped:true });
        checkpoint();
        continue;
      }
      await page.evaluate(x => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=' + x.idx)(); window.setArenaPreset(x.preset); }, t);
      await waitReady2K(120000);
      await waitReskin(60000);
      await sleep(2500);
      try {
        await snap('theme_' + t.theme.toLowerCase() + '_' + t.preset.toLowerCase() + '_wide', WIDE, { kind:'theme', theme:t.theme, preset:t.preset });
        await snap('theme_' + t.theme.toLowerCase() + '_' + t.preset.toLowerCase() + '_ring', RING, { kind:'theme', theme:t.theme, preset:t.preset });
      } catch (e) {
        // run 3: the ICE pair's snap readback died and FATALed the whole run
        // (no try/catch) — record it, checkpoint, stop; the checkpoint resumes.
        console.log('[theme] FAILED', t.theme, String(e.message || e).slice(0, 160));
        shots.push({ name: 'theme_' + t.theme.toLowerCase(), kind:'theme', theme:t.theme, preset:t.preset, failed: String(e.message || e).slice(0, 200) });
        checkpoint();
        break;
      }
    }
  }
  // 3) environments (procedural retained — regression check, single close shot each)
  if (want('envs')){
    for (const env of ENVS){
      if (pageDead || crashed || page.isClosed()){ console.log('[env] page dead — stopping'); break; }
      try {
        await page.evaluate(e => { window.CURRENT_ENV = e; if (window.buildArena) window.buildArena(); }, env);
        await sleep(2500);
        await snap('env_' + env.toLowerCase(), ENV, { kind:'env', env });
      } catch (e) {
        console.log('[env] FAILED', env, String(e.message || e).slice(0, 160));
        shots.push({ name: 'env_' + env.toLowerCase(), kind:'env', env, failed: String(e.message || e).slice(0, 200) });
        checkpoint();
        break;
      }
    }
    await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; window.setArenaPreset('BUC_2K'); });
  }
  // 4) kill-switch + WWE-restore checks
  if (want('checks')){
    await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.BANNON_ARENAS_2K26.setEnabled(false); window.setArenaPreset('AWE_2K'); });
    await sleep(2500);
    const fb = await G(page, '({preset:window.ARENA_PRESET, enabled:window.BANNON_ARENAS_2K26.isEnabled()})');
    console.log('[check] kill-switch fallback:', JSON.stringify(fb));
    await snap('check_killswitch_fallback', WIDE, { kind:'killswitch', fallback: fb });
    await page.evaluate(() => { window.BANNON_ARENAS_2K26.setEnabled(true); });
    // restore: AWE_2K (WM set, reskinned) -> WRESTLEMANIA_2K must bring the WM31 logo back
    await page.evaluate(() => { window.setArenaPreset('AWE_2K'); });
    await waitReady2K(120000); await waitReskin(60000); await sleep(1500);
    await page.evaluate(() => { window.setArenaPreset('WRESTLEMANIA_2K'); });
    await waitReady2K(120000); await waitReskin(60000); await sleep(1500);
    const rs = await G(page, 'window.BANNON_ARENAS_2K26?window.BANNON_ARENAS_2K26.status():null');
    console.log('[check] restore state:', JSON.stringify(rs && rs.reskinState));
    await snap('check_restore_wm2k_wide', WIDE, { kind:'restore', reskinState: rs && rs.reskinState });
  }
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; window.setArenaPreset('BUC_2K'); });
  checkpoint();
  await ctx.close(); await browser.close(); srv.close();
  console.log('done', shots.length, 'shots'); process.exit(0);
})().catch(e => { console.error('FATAL', e); try { saveCheckpoint(); } catch (_) {} process.exit(1); });
