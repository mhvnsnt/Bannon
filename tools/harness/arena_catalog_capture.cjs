#!/usr/bin/env node
// arena_catalog_capture.cjs — screenshots every custom arena/venue the web build can construct, for
// docs/arenas/ARENA_CATALOG.md. Same boot/serve pattern as hud_presentation_capture.cjs (served repo
// root, headless system Chrome on SwiftShader, gameState==='menu' wait, startFight via MATCH_SETUP).
// Read-only against the game: it calls the game's own setArenaPreset / buildArena / CURRENT_ENV
// switches and, for the wide shot, overrides the camera transform just before each render.
//   node tools/harness/arena_catalog_capture.cjs <outDir>
const path = require('path'); const fs = require('fs');
const H = require('./harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require(process.env.PW || 'playwright');
const outDir = process.argv[2] || 'docs/arenas/img';
const ONLY = process.argv[3] || 'all';   // all | env
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));
(async () => {
  const port = +(process.env.PORT || 8941);
  const srv = await serve(port);
  const browser = await chromium.launch({ executablePath: '/usr/bin/google-chrome', headless: true,
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] });
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 720 } });
  const page = await ctx.newPage();
  const errs = []; page.on('pageerror', e => errs.push(String(e.message).split('\n')[0].slice(0, 160)));
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 240000; while (Date.now() < end){ if ((await G(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(500); }
  await sleep(3000);
  await page.evaluate(() => { window.MATCH_SETUP = { p1Name:'STICK_UP', p2Name:'GOLEM', p1Control:'YOU', p2Control:'YOU' }; new Function('return startFight')()(); });
  for (let i = 0; i < 40; i++){ const b = await G(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()'); if (b === true) break; await sleep(500); }
  await sleep(2000);
  // hide every DOM overlay so the shot is the 3D venue only; patch render() for a fixed broadcast camera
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
    const info = await G(page, '({preset:window.ARENA_PRESET, env:window.CURRENT_ENV, arenaIdx:(typeof arenaIdx!=="undefined"?arenaIdx:null), meshes:(function(){var n=0;try{new Function("return arenaGroup")().traverse(function(o){if(o.isMesh||o.isInstancedMesh)n++;});}catch(e){} return n;})()})');
    shots.push(Object.assign({ name, file: f, cam }, meta, info)); console.log('[shot]', name, JSON.stringify(info));
  }
  const WIDE = [0, 5.2, 9.5, 0, 2.2, -8];        // hard-cam side looking up the ramp at the stage/titantron
  const RING = [6.5, 3.2, 6.5, 0, 0.4, 0];        // three-quarter ringside view of ring, ropes, apron, barricades
  // 1) the three base ring themes (ARENAS[]) under the default BUC preset
  const themes = ONLY === 'env' ? [] : await G(page, 'ARENAS.slice()');
  for (let i = 0; i < themes.length; i++){
    await page.evaluate(i => { window.CURRENT_ENV = 'ARENA'; new Function('i', 'arenaIdx=i')(i); window.ARENA_PRESET = 'BUC'; buildArena(); }, i);
    await snap('theme_' + i + '_' + themes[i].replace(/\W+/g, '_').toLowerCase() + '_ring', RING, { kind:'theme', theme: themes[i] });
    await snap('theme_' + i + '_' + themes[i].replace(/\W+/g, '_').toLowerCase() + '_wide', WIDE, { kind:'theme', theme: themes[i] });
  }
  // 2) every promotion arena preset (ARENA_PRESETS) on the default FIRE PIT theme
  const presets = ONLY === 'env' ? [] : await G(page, 'Object.keys(window.ARENA_PRESETS)');
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); });
  for (const p of presets){
    await page.evaluate(p => { window.setArenaPreset(p); }, p);
    await snap('preset_' + p.toLowerCase() + '_wide', WIDE, { kind:'preset', preset: p });
    await snap('preset_' + p.toLowerCase() + '_ring', RING, { kind:'preset', preset: p });
  }
  // 3) octagon cage model
  if (ONLY !== 'env'){
  await page.evaluate(() => { window.setArenaPreset('OCTAGON'); try{ new Function('return switchArena')()('octagon'); }catch(e){} });
  await sleep(2500);
  await snap('model_octagon_cage_ring', RING, { kind:'model', model:'octagon' });
  await page.evaluate(() => { try{ new Function('return switchArena')()('ring'); }catch(e){} window.setArenaPreset('BUC'); });
  }
  // 4) non-arena environments (BANNON_ENVIRONMENTS)
  const envs = await G(page, '(window.BANNON_ENVIRONMENTS.ENVS||[]).slice(0,6).map(function(e){return e.id})');
  for (const id of envs){ if (id === 'ARENA') continue;
    await page.evaluate(id => { window.CURRENT_ENV = id; buildArena(); }, id);
    await sleep(3500);
    await snap('env_' + id.toLowerCase(), [0, 2.4, 5.5, 0, 1.0, -3], { kind:'env', env:id });   // close: env fog closes in fast
  }
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; buildArena(); });
  fs.writeFileSync(path.join(outDir, ONLY === 'env' ? 'arena_capture_env.json' : 'arena_capture.json'), JSON.stringify({ shots, pageErrors: errs.slice(0, 30) }, null, 1));
  await ctx.close(); await browser.close(); srv.close();
  console.log('done', shots.length, 'shots'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
