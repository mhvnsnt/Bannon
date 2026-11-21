#!/usr/bin/env node
// capture_2k26_arenas.cjs — screenshots the BANNON_CREATE_ARENA_2K26 brick IN BANNON ITSELF:
// featured WWE 2K26 arena presets, both six-sided rings (Face Club / Bannon TNA), the
// Create-A-Arena editor panel, and the kill-switch fallback. Same boot/serve pattern as
// capture_2k_arenas.cjs (served repo root, headless Chromium/SwiftShader, gameState==='menu'
// wait, startFight via MATCH_SETUP, camera override via renderer.render wrap).
//   node tools/harness/capture_2k26_arenas.cjs <outDir> [preset]
//   preset: all | 2k26 | hex | editor | killswitch | baseline
// Playwright comes from $PW or the local playwright install; the bundled Chromium is used
// (no /usr/bin/google-chrome dependency).
// NOTE: run only AFTER the brick is applied to BANNON_v150.html (branch muse/2k26-arenas).
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'docs/arenas/img-2k26';
const ONLY = process.argv[3] || 'all';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));
// Display names from the brick's PROFILES_2K26 table (applyProfile takes the name, not the key).
const FEATURED_2K26 = ['WRESTLEMANIA 1', 'WRESTLEMANIA 10', 'RAW 93',
  'WRESTLEMANIA 42 SATURDAY NIGHT', 'RAW 2026 MSG', 'JCW LUNACY'];
(async () => {
  const port = +(process.env.PORT || 8943);
  const srv = await serve(port);
  const browser = await chromium.launch({ headless: true,
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 720 } });
  const page = await ctx.newPage();
  const errs = []; page.on('pageerror', e => errs.push(String(e.message).split('\n')[0].slice(0, 160)));
  page.on('console', m => { if (m.type() === 'warning' && /CREATE_ARENA_2K26/.test(m.text())) errs.push('console: ' + m.text().slice(0, 160)); });
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000; while (Date.now() < end){ if ((await G(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(500); }
  await sleep(3000);
  const brick = await G(page, 'typeof window.BANNON_CREATE_ARENA_2K26');
  console.log('[2k26] brick present:', brick);
  const nProf = await G(page, 'window.BANNON_CREATE_ARENA_2K26?window.BANNON_CREATE_ARENA_2K26.PROFILES.length:null');
  console.log('[2k26] profiles:', nProf);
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
  async function snap(name, cam, meta){
    await page.evaluate(c => { window.__CAM = c; }, cam);
    await sleep(1800);
    const f = path.join(outDir, name + '.png');
    await page.screenshot({ path: f, timeout: 20000 }).catch(e => console.log('shot fail', name, String(e).slice(0, 80)));
    const info = await G(page, '({preset:window.ARENA_PRESET, k26:(window.BANNON_CREATE_ARENA_2K26?window.BANNON_CREATE_ARENA_2K26.status():null), ropes:(window.__ringRopes?window.__ringRopes.length:null), ropeIM:(window.__ropeIM?window.__ropeIM.count:null), ringRX:window.__ringRX, ringRZ:window.__ringRZ})');
    shots.push(Object.assign({ name, file: f, cam }, meta, info)); console.log('[shot]', name, JSON.stringify(info));
  }
  const WIDE = [0, 5.2, 9.5, 0, 2.2, -8];        // hard-cam side looking up the ramp at the stage
  const RING = [6.5, 3.2, 6.5, 0, 0.4, 0];        // three-quarter ringside view
  const HEX_TOP = [0, 17, 0.01, 0, 0, 0];         // top-down: proves the hexagon
  const HEX_RING = [7.5, 2.5, 7.5, 0, 0.5, 0];    // ringside, pulled back for the wider hex ring
  // 0) procedural baseline: BUC preset (rect ring, for comparison with the hex shots)
  if (ONLY === 'all' || ONLY === 'baseline'){
    await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset('BUC'); });
    await sleep(2000);
    await snap('baseline_buc_wide', WIDE, { kind:'baseline', preset:'BUC' });
    await snap('baseline_buc_top', HEX_TOP, { kind:'baseline', preset:'BUC' });
  }
  // 1) featured 2K26 arenas (applied by display name; the brick registers the preset on demand)
  if (ONLY === 'all' || ONLY === '2k26'){
    for (const name of FEATURED_2K26){
      await page.evaluate(n => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.BANNON_CREATE_ARENA_2K26.applyProfile(n); }, name);
      await sleep(2500);
      const slug = name.toLowerCase().replace(/[^a-z0-9]+/g, '_');
      await snap('k26_' + slug + '_wide', WIDE, { kind:'2k26', arena:name });
      await snap('k26_' + slug + '_ring', RING, { kind:'2k26', arena:name });
    }
  }
  // 2) the six-sided rings: Face Club (Def Jam Vendetta recomp, the pre-made part) +
  //    Bannon's own TNA-dimension ring (PR #146, fallback/custom variant)
  if (ONLY === 'all' || ONLY === 'hex'){
    for (const key of ['FACE_CLUB_6', 'SIXSIDED_BANNON']){
      await page.evaluate(k => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset(k); }, key);
      await sleep(2500);
      const slug = key.toLowerCase();
      await snap('hex_' + slug + '_wide', WIDE, { kind:'hex', preset:key });
      await snap('hex_' + slug + '_ring', HEX_RING, { kind:'hex', preset:key });
      await snap('hex_' + slug + '_top', HEX_TOP, { kind:'hex', preset:key });
      const hex = await G(page, '({hexActive:window.BANNON_CREATE_ARENA_2K26.isHexActive(), ropes:window.__ringRopes?window.__ringRopes.length:null, ropeRuns:window.__ringRopes?window.__ringRopes.map(function(r){return r.run;}).join(""):null})');
      console.log('[hex]', key, JSON.stringify(hex), '(expect hexActive:true, ropes:18, runs:hhhhhhhhhhhhhhhhhh)');
    }
  }
  // 3) the Create-A-Arena editor panel (UI visible for this shot — drop the hiding style first)
  if (ONLY === 'all' || ONLY === 'editor'){
    await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset('BUC');
      const st = document.getElementById('__arenacap'); if (st) st.remove(); });
    await sleep(1500);
    await page.evaluate(() => { window.BANNON_CREATE_ARENA_2K26.open(); });
    await sleep(1500);
    const f = path.join(outDir, 'editor_create_a_arena.png');
    await page.screenshot({ path: f, timeout: 20000 });
    shots.push({ name:'editor_create_a_arena', file: f, kind:'editor' });
    console.log('[shot] editor_create_a_arena');
    await page.evaluate(() => { window.BANNON_CREATE_ARENA_2K26.close();
      const st = document.createElement('style'); st.id = '__arenacap';
      st.textContent = 'body > *:not(#gameCanvas):not(canvas){visibility:hidden !important}';
      document.head.appendChild(st); });
    await sleep(1000);
  }
  // 4) kill-switch check: disable -> a 2K26 arena falls back to BUC (procedural)
  if (ONLY === 'all' || ONLY === 'killswitch'){
    await page.evaluate(() => { window.BANNON_CREATE_ARENA_2K26.setEnabled(false); window.BANNON_CREATE_ARENA_2K26.applyProfile('WRESTLEMANIA 1'); });
    await sleep(2000);
    const fb = await G(page, '({preset:window.ARENA_PRESET, enabled:window.BANNON_CREATE_ARENA_2K26.isEnabled()})');
    console.log('[2k26] kill-switch fallback:', JSON.stringify(fb), '(expect preset:BUC, enabled:false)');
    await snap('k26_killswitch_fallback', WIDE, { kind:'killswitch', fallback: fb });
    await page.evaluate(() => { window.BANNON_CREATE_ARENA_2K26.setEnabled(true); });
  }
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; window.setArenaPreset('BUC'); });
  fs.writeFileSync(path.join(outDir, 'capture_2k26.json'), JSON.stringify({ shots, pageErrors: errs.slice(0, 30) }, null, 1));
  await ctx.close(); await browser.close(); srv.close();
  console.log('done', shots.length, 'shots'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
