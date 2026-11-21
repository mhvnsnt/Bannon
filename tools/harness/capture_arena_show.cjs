#!/usr/bin/env node
// capture_arena_show.cjs — screenshots the arena + show creator suite IN BANNON ITSELF:
// the K2-styled Create-A-Arena editor, the Create-A-Show editor (details + match card),
// K26 arenas rendered through 2K19 geometry (RAW/SD/WM/NXT sets), the procedural JCW
// fallback, the six-sided Face Club ring, a show run live, and the kill switch.
// Self-contained: serves ROOT itself (no harness_lib dependency) and uses Playwright
// from $PW or the local install (bundled Chromium — no /usr/bin/google-chrome).
//   node tools/harness/capture_arena_show.cjs <rootDir> <outDir> [preset]
//   preset: all | editors | arenas | hex | runshow | killswitch | rest | tail
//   rest = arenas+hex+runshow+killswitch (no editors); tail = hex+runshow+killswitch (no editors/arenas)
// Run only AFTER the three bricks are appended to BANNON_v150.html.
const path = require('path'); const fs = require('fs'); const http = require('http');
const ROOT = path.resolve(process.argv[2] || '.');
const outDir = process.argv[3] || 'docs/arenas/img-2k26';
const ONLY = process.argv[4] || 'all';
fs.mkdirSync(outDir, { recursive: true });
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.glb': 'model/gltf-binary', '.css': 'text/css',
  '.wasm': 'application/wasm', '.mjs': 'text/javascript' };
const sleep = ms => new Promise(r => setTimeout(r, ms));
function serve(port) {
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) {
      res.writeHead(404); return res.end('not found');
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
      'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
const { chromium } = require(process.env.PW || 'playwright');
// The installed Playwright (1.55) expects a headless shell that isn't downloaded;
// the full Chromium 1255 binary IS on this VM — use it when present.
const os = require('os');
const CHROME_1255 = path.join(os.homedir(), '.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
const LAUNCH_OPTS = { headless: true,
  args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] };
if (process.env.CHROME) LAUNCH_OPTS.executablePath = process.env.CHROME;
else if (fs.existsSync(CHROME_1255)) LAUNCH_OPTS.executablePath = CHROME_1255;
const G = (page, e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));
(async () => {
  const port = +(process.env.PORT || 8947);
  const srv = await serve(port);
  const browser = await chromium.launch(LAUNCH_OPTS);
  const ctx = await browser.newContext({ viewport: { width: 1280, height: 900 } });
  const page = await ctx.newPage();
  const errs = [];
  page.on('pageerror', e => errs.push(String(e.message).split('\n')[0].slice(0, 160)));
  page.on('console', m => { if (m.type() === 'warning' && /CREATE_(ARENA|SHOW)_2K26|ARENA_2K/.test(m.text())) errs.push('console: ' + m.text().slice(0, 160)); });
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  // BOOT WAIT — gameState==='menu' is NOT enough: the engine sets 'menu' from
  // code at byte ~372K, but the 4.4 MB page takes ~9 min to finish parsing on
  // this VM (DOMContentLoaded measured 554 s) and the bricks sit at the end of
  // the file (byte 4.32M). Wait for the parse to complete AND all three bricks
  // to be live, or the editor calls below throw. (Fixed 2026-11-20, arena-show
  // resume: the first boot probe sampled a half-parsed page and wrongly
  // reported the bricks dead.) Cap is 1800 s: under heavy shared-VM load
  // (other lanes rendering/ building) the boot alone can exceed 900 s —
  // run 7 timed out at 900 s with the page still 'loading' at load avg 24.
  const bootEnd = Date.now() + 1800000;
  let booted = false;
  while (Date.now() < bootEnd) {
    const st = await G(page, '({rs:document.readyState, a2k:typeof window.BANNON_ARENA_2K, ca:typeof window.BANNON_CREATE_ARENA_2K26, cs:typeof window.BANNON_CREATE_SHOW_2K26})');
    if (st && st.rs === 'complete' && st.a2k === 'object' && st.ca === 'object' && st.cs === 'object') { booted = true; break; }
    if (Math.floor((Date.now() - (bootEnd - 1800000)) / 60000) !== Math.floor((Date.now() - 2000 - (bootEnd - 1800000)) / 60000))
      console.log('[suite] still booting…', JSON.stringify(st));
    await sleep(2000);
  }
  if (!booted) { console.error('[suite] FATAL: page did not finish booting in 1800 s'); process.exit(1); }
  console.log('[suite] booted — all three bricks live');
  const bootPreset = await G(page, '({preset:window.ARENA_PRESET, is2K:(window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.is2K():null)})');
  console.log('[suite] boot arena preset (procedural-last default should be RAW_2K):', JSON.stringify(bootPreset));
  await sleep(3000);
  console.log('[suite] bricks:',
    await G(page, '({a2k:typeof window.BANNON_ARENA_2K, ca:typeof window.BANNON_CREATE_ARENA_2K26, cs:typeof window.BANNON_CREATE_SHOW_2K26})'));
  console.log('[suite] show status:', JSON.stringify(await G(page, 'window.BANNON_CREATE_SHOW_2K26.status()')));
  // seed a demo show (details + participants + generated card + title) for the editor shots
  await page.evaluate(() => {
    const S = window.BANNON_CREATE_SHOW_2K26;
    const s = S.blankShow();
    s.name = 'FRIDAY NIGHT BANNON'; s.brand = 'RAW'; s.day = 'FRIDAY';
    s.arenaKey = 'K26_RAW_2026_MSG'; s.slogan = 'Where the kings come to fight';
    s.color1 = '#e31837'; s.color2 = '#111111';
    const R = S.rosterNames();
    s.participants = R.slice(0, 8); s.gm = R[0] || '';
    s.titles = [{ name: 'BANNON Underground Championship', champion: R[0] || '' }];
    s.matchCount = 5; S.generateCard(s); S.saveShow(s);
    window.__demoShowId = s.id;
  });
  console.log('[suite] demo show seeded');
  // NOTE (resume lane): the editors shoot FIRST, before any fight starts — a
  // live fight (Rapier sim + SwiftShader render) saturates this VM so badly
  // that page.screenshot timed out at 20 s on every editor shot in the first
  // run. The fight starts just before the arena block instead.
  const shots = [];
  // incremental manifest — a runtime restart mid-run must not lose the log
  function writeManifest() {
    try { fs.writeFileSync(path.join(outDir, 'capture_arena_show.json'), JSON.stringify({ shots, pageErrors: errs.slice(0, 30) }, null, 1)); } catch (e) {}
  }
  function hideUI(on) {
    return page.evaluate((on) => {
      let st = document.getElementById('__arenacap');
      if (on) {
        if (!st) { st = document.createElement('style'); st.id = '__arenacap'; document.head.appendChild(st); }
        st.textContent = 'body > *:not(#gameCanvas):not(canvas){visibility:hidden !important}';
      } else if (st) st.remove();
    }, on);
  }
  // 3D shots: Playwright screenshots time out (even at 120 s) on the live 3D
  // scene — SwiftShader renders the GLB bowl + fight so slowly the compositor
  // never yields a frame in time. Instead, do ONE synchronous manual render
  // inside the page and read the canvas drawing buffer directly (valid until
  // the task yields, so toDataURL in the same evaluate works even without
  // preserveDrawingBuffer). The camera-override wrapper still applies __CAM.
  async function snapGL(name, cam, meta) {
    await page.evaluate(c => { window.__CAM = c; }, cam);
    await sleep(1500);
    const f = path.join(outDir, name + '.png');
    let ok = false;
    // retry once: under heavy shared-VM load a single manual render can exceed
    // the evaluate timeout even though the scene is fine (run 8 lost 2 editor
    // shots to load spikes the same way).
    for (let attempt = 0; attempt < 2 && !ok; attempt++) {
      try {
        const dataUrl = await page.evaluate(() => {
          const R = new Function('return renderer')();
          const S = new Function('return scene')();
          const C = new Function('return camera')();
          R.render(S, C);
          return R.domElement.toDataURL('image/png');
        }, { timeout: 180000 });
        const b64 = String(dataUrl || '').split(',')[1] || '';
        if (b64.length > 1000) { fs.writeFileSync(f, Buffer.from(b64, 'base64')); ok = fs.statSync(f).size > 0; }
      } catch (e) { console.log('shot fail', name, 'attempt ' + (attempt + 1), String(e).slice(0, 160)); }
    }
    const info = await G(page, '({preset:window.ARENA_PRESET, a2k:(window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null), k26:(window.BANNON_CREATE_ARENA_2K26?window.BANNON_CREATE_ARENA_2K26.status():null)})');
    shots.push(Object.assign({ name, file: f, cam, png: ok, via: 'toDataURL' }, meta, info));
    writeManifest();
    console.log('[shot]', name, 'png:', ok, JSON.stringify(info));
  }
  async function snap(name, cam, meta) {
    return snapGL(name, cam, meta);
  }
  async function snapPanel(name, meta) {
    await sleep(1200);
    const f = path.join(outDir, name + '.png');
    let ok = false;
    // retry twice at 180 s: under heavy shared-VM load a screenshot can time
    // out even with the fight not started (run 8 lost the arena + show-details
    // shots this way at load avg 49).
    for (let attempt = 0; attempt < 3 && !ok; attempt++) {
      await page.screenshot({ path: f, timeout: 180000, animations: 'disabled' })
        .then(() => { ok = fs.existsSync(f) && fs.statSync(f).size > 0; })
        .catch(e => console.log('shot fail', name, 'attempt ' + (attempt + 1), String(e).slice(0, 120)));
    }
    shots.push(Object.assign({ name, file: f, png: ok }, meta));
    writeManifest();
    console.log('[shot]', name, 'png:', ok);
  }
  async function clickShowSection(label) {
    await page.evaluate((label) => {
      const divs = Array.from(document.querySelectorAll('div'));
      for (const d of divs) {
        if (d.children.length === 2 && d.children[0].textContent === label) { d.click(); return; }
      }
    }, label);
    await sleep(900);
  }
  async function wait2KReady(key, secs) {
    const until = Date.now() + (secs || 180) * 1000;
    while (Date.now() < until) {
      const st = await G(page, 'window.BANNON_ARENA_2K.status()');
      if (st && st.ready) return st;
      await sleep(1000);
    }
    return await G(page, 'window.BANNON_ARENA_2K.status()');
  }
  const WIDE = [0, 5.2, 9.5, 0, 2.2, -8];
  const RING = [6.5, 3.2, 6.5, 0, 0.4, 0];
  const HEX_TOP = [0, 17, 0.01, 0, 0, 0];
  const HEX_RING = [7.5, 2.5, 7.5, 0, 0.5, 0];

  // 0) editors: arena creator + show creator (details + match card + titles)
  if (ONLY === 'all' || ONLY === 'editors') {
    await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; window.setArenaPreset('BUC'); });
    await sleep(1500);
    await page.evaluate(() => { window.BANNON_CREATE_ARENA_2K26.open(); });
    await snapPanel('editor_create_a_arena_k2', { kind: 'editor' });
    await page.evaluate(() => { window.BANNON_CREATE_ARENA_2K26.close(); });
    await page.evaluate(() => { window.BANNON_CREATE_SHOW_2K26.open(); });
    await snapPanel('editor_create_a_show_details', { kind: 'editor' });
    await clickShowSection('Match Card');
    await snapPanel('editor_create_a_show_card', { kind: 'editor' });
    await clickShowSection('Championships & MITB');
    await snapPanel('editor_create_a_show_titles', { kind: 'editor' });
    await clickShowSection('Participants');
    await snapPanel('editor_create_a_show_participants', { kind: 'editor' });
    await clickShowSection('Power Rankings');
    await snapPanel('editor_create_a_show_rankings', { kind: 'editor' });
    await page.evaluate(() => { window.BANNON_CREATE_SHOW_2K26.close(); });
    await sleep(800);
  }
  // fight + camera override — only needed from the arena block on (see note above)
  if (ONLY === 'all' || ONLY === 'arenas' || ONLY === 'hex' || ONLY === 'runshow' || ONLY === 'rest' || ONLY === 'tail') {
    await page.evaluate(() => { window.MATCH_SETUP = { p1Name: 'STICK_UP', p2Name: 'GOLEM', p1Control: 'YOU', p2Control: 'YOU' }; new Function('return startFight')()(); });
    for (let i = 0; i < 40; i++) { const b = await G(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()'); if (b === true) break; await sleep(500); }
    await sleep(2000);
    // camera override (same pattern as capture_2k26_arenas.cjs)
    await page.evaluate(() => {
      const R = new Function('return renderer')();
      const o = R.render.bind(R);
      R.render = function (s, c) { const v = window.__CAM; if (v && c && c.isPerspectiveCamera) { c.position.set(v[0], v[1], v[2]); c.lookAt(v[3], v[4], v[5]); c.updateMatrixWorld(true); } return o(s, c); };
    });
  }
  // 1) K26 arenas on 2K19 geometry: RAW set, WM set, NXT set + procedural JCW
  if (ONLY === 'all' || ONLY === 'arenas' || ONLY === 'rest') {
    await hideUI(true);
    const cases = [
      ['RAW 2026 MSG', 'k26_raw2026msg_2k19', 'RAW'],
      ['WRESTLEMANIA 3', 'k26_wm3_2k19', 'WM'],
      ['RAW 93', 'k26_raw93_2k19', 'NXT'],
    ];
    for (const [name, slug, set] of cases) {
      await page.evaluate(n => { window.CURRENT_ENV = 'ARENA'; window.BANNON_CREATE_ARENA_2K26.applyProfile(n); }, name);
      const st = await wait2KReady(null, 180);
      console.log('[2k19]', name, '-> set', set, 'ready:', st && st.ready, 'states:', st && JSON.stringify(st.states));
      await snap(slug + '_wide', WIDE, { kind: 'arena-2k19', arena: name, set });
      await snap(slug + '_ring', RING, { kind: 'arena-2k19', arena: name, set });
    }
    // JCW Lunacy: no 2K19 set — procedural arena, 2K19 brick must stay idle
    await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; window.BANNON_CREATE_ARENA_2K26.applyProfile('JCW LUNACY'); });
    await sleep(2500);
    const jcw = await G(page, 'window.BANNON_ARENA_2K.status()');
    console.log('[2k19] JCW LUNACY is2K (expect false):', jcw && jcw.is2K);
    await snap('k26_jcw_procedural_wide', WIDE, { kind: 'arena-proc', arena: 'JCW LUNACY' });
    await hideUI(false);
  }
  // 2) six-sided Face Club ring, top-down proof
  if (ONLY === 'all' || ONLY === 'hex' || ONLY === 'rest' || ONLY === 'tail') {
    await hideUI(true);
    await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; window.setArenaPreset('FACE_CLUB_6'); });
    await sleep(2500);
    await snap('hex_faceclub_top', HEX_TOP, { kind: 'hex', preset: 'FACE_CLUB_6' });
    await snap('hex_faceclub_ring', HEX_RING, { kind: 'hex', preset: 'FACE_CLUB_6' });
    const hex = await G(page, '({hexActive:window.BANNON_CREATE_ARENA_2K26.isHexActive(), ropes:window.__ringRopes?window.__ringRopes.length:null, ropeRuns:window.__ringRopes?window.__ringRopes.map(function(r){return r.run;}).join(""):null})');
    console.log('[hex] FACE_CLUB_6', JSON.stringify(hex), '(expect hexActive:true, ropes:18, runs:hhhhhhhhhhhhhhhhhh)');
    await hideUI(false);
  }
  // 3) run the demo show: arena applies + match 1 starts in it
  if (ONLY === 'all' || ONLY === 'runshow' || ONLY === 'rest' || ONLY === 'tail') {
    await page.evaluate(() => {
      const S = window.BANNON_CREATE_SHOW_2K26;
      const s = S.loadShows()[window.__demoShowId];
      window.MATCH_SETUP = { p1Name: s.card[0].a, p2Name: s.card[0].b, p1Control: 'YOU', p2Control: 'YOU' };
      S.applyShow(s);
    });
    await sleep(2500);
    await page.evaluate(() => { new Function('return startFight')()(); });
    for (let i = 0; i < 30; i++) { const b = await G(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()'); if (b === true) break; await sleep(500); }
    await sleep(1500);
    await hideUI(true);
    await snap('runshow_raw2026msg_match', RING, { kind: 'runshow', show: 'FRIDAY NIGHT BANNON' });
    await hideUI(false);
  }
  // 4) kill switch: show brick off -> FAB hidden, panel stays shut
  if (ONLY === 'all' || ONLY === 'killswitch' || ONLY === 'rest' || ONLY === 'tail') {
    await page.evaluate(() => { window.BANNON_CREATE_SHOW_2K26.setEnabled(false); });
    await sleep(800);
    const ks = await G(page, '({enabled:window.BANNON_CREATE_SHOW_2K26.isEnabled(), fabVisible:(function(){ var bs = Array.from(document.querySelectorAll("button")); var f = bs.find(function(b){ return b.textContent === "CREATE-A-SHOW"; }); return f ? (f.style.display !== "none") : null; })()})');
    console.log('[killswitch] show brick:', JSON.stringify(ks), '(expect enabled:false, fabVisible:false)');
    await page.evaluate(() => { window.BANNON_CREATE_SHOW_2K26.setEnabled(true); });
  }
  await page.evaluate(() => { window.CURRENT_ENV = 'ARENA'; window.setArenaPreset('BUC'); });
  fs.writeFileSync(path.join(outDir, 'capture_arena_show.json'), JSON.stringify({ shots, pageErrors: errs.slice(0, 30) }, null, 1));
  await ctx.close(); await browser.close(); srv.close();
  console.log('done', shots.length, 'shots'); process.exit(0);
})().catch(e => { console.error('FATAL', e); process.exit(1); });
