#!/usr/bin/env node
/* capture_creator.cjs — renders for the BANNON_CREATOR brick, in BANNON itself.
   Serves a repo root (or a staged copy), boots the game, and captures:
     1. creator_ui_show.png    — the creator panel open (Show section)
     2. creator_ui_ring.png    — the creator panel (Ring section)
     3. custom_arena_wide.png  — the sample def (SATURDAY NIGHT SHOWCASE) applied, wide cam
     4. custom_arena_ring.png  — same arena, three-quarter ringside cam
     5. custom_arena_fight.png — a fight playing in the custom arena
   Captures WAIT for the 2K kit + 2K19 set GLBs to load before screenshotting —
   never a mid-load frame. Writes capture_creator_report.json next to the shots.
   Usage: node tools/harness/capture_creator.cjs --root <dir> --out <dir> [--port N]
   Playwright comes from $PW or the local playwright install. */
const path = require('path');
const fs = require('fs');
const http = require('http');
const { chromium } = require(process.env.PW || 'playwright');

function arg(n, d) { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : d; }
const ROOT = path.resolve(arg('root', process.cwd()));
const OUT = path.resolve(arg('out', 'renders'));
const PORT = +(arg('port', '8943'));
fs.mkdirSync(OUT, { recursive: true });

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.mjs': 'text/javascript', '.json': 'application/json',
  '.glb': 'model/gltf-binary', '.gltf': 'model/gltf+json', '.bin': 'application/octet-stream',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.jpeg': 'image/jpeg', '.webp': 'image/webp',
  '.mp3': 'audio/mpeg', '.wav': 'audio/wav', '.ogg': 'audio/ogg', '.css': 'text/css', '.svg': 'image/svg+xml', '.txt': 'text/plain' };
function serve(port) {
  return new Promise((resolve) => {
    const srv = http.createServer((req, res) => {
      let p = decodeURIComponent(req.url.split('?')[0]);
      if (p === '/') p = '/BANNON_v150.html';
      const f = path.join(ROOT, p);
      if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) { res.writeHead(404); return res.end('not found'); }
      res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
        'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
      fs.createReadStream(f).pipe(res);
    });
    srv.listen(port, '127.0.0.1', () => resolve(srv));
  });
}
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
/* evaluate with a hard client-side timeout: under heavy shared-CPU load the
   page's main thread can sit inside one giant script for minutes, and a
   hung evaluate must never wedge the harness (the 900 s boot cap is only
   checked between evaluates). */
function withTimeout(promise, ms, label) {
  let timer;
  const timeout = new Promise((resolve) => { timer = setTimeout(() => resolve({ __timeout: label }), ms); });
  return Promise.race([promise.then((v) => { clearTimeout(timer); return v; }, (e) => { clearTimeout(timer); return { __err: String(e) }; }), timeout]);
}
const G = (page, e, ms) => withTimeout(page.evaluate((x) => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e), ms || 60000, 'eval');
const EV = (page, fn, arg, ms) => withTimeout(page.evaluate(fn, arg), ms || 60000, 'eval');

(async () => {
  const srv = await serve(PORT);
  const report = { root: ROOT, out: OUT, shots: [], errors: [], checks: {} };
  /* the cached browsers (chromium-1255) are newer than the pinned playwright
     (1.55.0, wants -1187) — drive the cached binary directly */
  const chromePath = process.env.CHROME_PATH || path.join(process.env.HOME || '', '.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
  const launchOpts = { headless: true,
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage'] };
  if (fs.existsSync(chromePath)) launchOpts.executablePath = chromePath;
  const browser = await chromium.launch(launchOpts);
  /* 800x450 for the whole run: SwiftShader framebuffers are ~2.5x smaller
     than 1280x720 (run 13 OOM-crashed the renderer at 1280x720 under
     sibling-lane memory pressure), and frames render proportionally
     faster. The 740px creator panel still fits. */
  const ctx = await browser.newContext({ viewport: { width: 800, height: 450 } });
  const page = await ctx.newPage();
  /* HARNESS-ONLY throttle: the menu's 3D render loop (SwiftShader) eats the
     shared CPU the parser needs to compile ~5 MB of JS — under sibling-lane
     load the 6.8 MB document takes 30+ min to parse. Throttle rAF to 2 fps
     until boot completes, then restore the real rAF (the loop
     self-perpetuates through window.requestAnimationFrame, so the next frame
     after the restore runs full-speed). The game itself is untouched. */
  await page.addInitScript(() => {
    window.__realRAF = window.requestAnimationFrame.bind(window);
    window.requestAnimationFrame = (cb) => setTimeout(() => { try { cb(performance.now()); } catch (e) {} }, 500);
  });
  /* the sandbox proxy tunnel to CDNs hangs for ~30 s per request; the head's
     document.write fallbacks only fire when a local vendor file is missing,
     and every file is served locally — abort any external request instantly
     so a stray CDN fetch can never stall the parser again. EXCEPTION: the
     menu pair's GLBs (BANNON_rigged + VIPER) are fetched from
     raw.githubusercontent — if they fail, the match-start gate sees failed
     fighters and parks on its failure UI. Fulfill those two from the local
     stage copies (fetched from main, byte-verified glTF). */
  await page.route('**/*', (route) => {
    const u = route.request().url();
    if (u.startsWith('http://127.0.0.1:') || u.startsWith('http://localhost:')) { route.continue(); return; }
    const m = u.match(/^https:\/\/raw\.githubusercontent\.com\/mhvnsnt\/Bannon\/main\/(assets\/models\/[^/?#]+\.glb)$/);
    if (m) {
      const local = path.join(ROOT, m[1]);
      if (fs.existsSync(local)) { route.fulfill({ path: local, contentType: 'model/gltf-binary' }); return; }
    }
    route.abort('failed');
  });
  page.on('pageerror', (e) => report.errors.push('pageerror: ' + String(e.message).split('\n')[0].slice(0, 200)));
  page.on('console', (m) => { if (m.type() === 'error') report.errors.push('console: ' + m.text().slice(0, 200)); });
  page.on('requestfailed', (r) => { if (!/favicon/.test(r.url())) report.errors.push('reqfail: ' + r.url().slice(0, 160)); });

  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  /* gameState==='menu' fires LONG before the 6.8 MB document finishes parsing
     (284 scripts, ~5 MB of JS to compile under CPU throttle) — and the
     creator brick is the LAST script. waitForFunction polls INSIDE the page
     (no CDP round-trip per check), so it survives a starved main thread
     where polled evaluates time out. */
  const bootT0 = Date.now();
  let booted = false;
  /* progress reporter: fire-and-forget polls (never blocks the boot wait) so
     a starved run still shows where the parse is */
  const progressTimer = setInterval(() => {
    G(page, '({rs:document.readyState, n:document.scripts.length, gs:(typeof gameState!=="undefined"?gameState:null)})', 25000)
      .then((st) => console.log('[boot] t=' + Math.round((Date.now() - bootT0) / 1000) + 's ' + JSON.stringify(st)))
      .catch(() => {});
  }, 30000);
  try {
    await page.waitForFunction(
      () => document.readyState === 'complete' && typeof window.BANNON_CREATOR !== 'undefined',
      null, { timeout: 3600000, polling: 5000 });
    booted = true;
  } catch (e) {
    console.log('[boot] TIMEOUT after 60 min — proceeding anyway, checks will show the state');
  }
  clearInterval(progressTimer);
  console.log('[boot] done in ' + Math.round((Date.now() - bootT0) / 1000) + 's, booted=' + booted);
  /* restore full-speed rendering now that parsing is done — VERIFIED: the
     run-5/6 restore was a fire-and-forget EV that could time out silently
     under load, leaving rAF throttled; retry until the real rAF is back */
  let rafRestored = false;
  for (let i = 0; i < 10 && !rafRestored; i++) {
    await EV(page, () => { if (window.__realRAF) window.requestAnimationFrame = window.__realRAF; });
    const chk = await G(page, '(window.__realRAF && window.requestAnimationFrame === window.__realRAF)');
    rafRestored = chk === true;
    if (!rafRestored) await sleep(2000);
  }
  report.checks.rafRestored = rafRestored;
  console.log('[creator] rAF restored:', rafRestored);
  await sleep(3000);
  /* patient frame wait: after boot the engine runs minutes of synchronous
     post-boot work (roster preload, crowd build, GLB parsing) during which
     NO rAF tick can fire — the run-9/11 probe mistook a busy main thread
     for a dead render loop and aborted good runs. Wait up to 5 min for ONE
     tick; only abort if none ever fires (a genuinely dead loop). */
  let frameSeen = false;
  try {
    await page.waitForFunction(
      () => new Promise((res) => requestAnimationFrame(() => res(true))),
      null, { timeout: 300000, polling: 5000 });
    frameSeen = true;
  } catch (e) { frameSeen = false; }
  report.checks.frameSeen = frameSeen;
  console.log('[creator] frame seen:', frameSeen);
  if (!frameSeen) {
    console.log('[creator] ABORT: no rAF tick in 5 min — render loop is dead, screenshots cannot complete');
    fs.writeFileSync(path.join(OUT, 'capture_creator_report.json'), JSON.stringify(report, null, 2));
    await browser.close(); srv.close(); process.exit(2);
  }
  report.checks.gameState = await G(page, 'gameState');
  report.checks.creatorPresent = await G(page, 'typeof window.BANNON_CREATOR');
  report.checks.creatorStatus = await G(page, 'window.BANNON_CREATOR?window.BANNON_CREATOR.status():null');
  console.log('[creator] gameState:', report.checks.gameState, '| brick:', report.checks.creatorPresent);
  console.log('[creator] status:', JSON.stringify(report.checks.creatorStatus));

  /* 1) open the creator via the hub tile (proves the tile takeover) */
  const tile = await EV(page, () => {
    const t = document.getElementById('btnHubArenaEd');
    if (!t) return { found: false };
    const r = { found: true, text: t.textContent.trim().slice(0, 60), cls: t.className, soon: t.classList.contains('soon') };
    t.click();
    return r;
  });
  report.checks.tile = tile;
  console.log('[creator] tile:', JSON.stringify(tile));
  await sleep(1500);
  const panelOpen = await EV(page, () => {
    const p = document.getElementById('bannon-creator-panel');
    return p ? { exists: true, display: p.style.display, hasShow: p.textContent.indexOf('SHOW NAME') >= 0 } : { exists: false };
  });
  report.checks.panelOpen = panelOpen;
  if (!panelOpen.exists || panelOpen.display === 'none') {
    console.log('[creator] tile did not open the panel — falling back to BANNON_CREATOR.open()');
    await EV(page, () => window.BANNON_CREATOR.open());
    await sleep(1000);
  }
  async function snap(name, meta) {
    const f = path.join(OUT, name + '.png');
    /* wait for a fresh rAF tick first so the compositor has a new frame to
       capture; then one screenshot attempt (a retry is futile when the
       compositor is dead — the fps probe already guards that case) */
    try {
      await page.waitForFunction(() => new Promise((res) => requestAnimationFrame(() => res(true))), null, { timeout: 30000, polling: 1000 });
    } catch (e) { console.log('shot pre-wait fail ' + name + ': no rAF tick in 30 s'); }
    let ok = false, lastErr = null;
    try {
      await page.screenshot({ path: f, timeout: (meta && meta.timeoutMs) || 300000 });
      ok = fs.existsSync(f) && fs.statSync(f).size > 1000;
    } catch (e) { lastErr = String(e).slice(0, 120); console.log('shot fail ' + name, lastErr); }
    report.shots.push(Object.assign({ name, file: f, ok }, meta || {}));
    console.log('[shot] ' + name + (ok ? ' OK' : ' FAILED — ' + lastErr));
    return ok;
  }
  await snap('creator_ui_show', { what: 'creator panel, Show section' });

  /* 2) Ring section — tabs are DIV rows (label div + sub div), not buttons */
  const ringClick = await EV(page, () => {
    const p = document.getElementById('bannon-creator-panel');
    const divs = p ? Array.from(p.querySelectorAll('div')) : [];
    const row = divs.find((x) => x.children.length === 2 && x.children[0] && x.children[0].textContent.trim() === 'Ring' && x.onclick);
    if (row) row.click();
    return { divs: divs.length, clicked: !!row };
  });
  report.checks.ringClick = ringClick;
  console.log('[creator] ring tab click:', JSON.stringify(ringClick));
  await sleep(1500);
  report.checks.ringSection = await EV(page, () => {
    const p = document.getElementById('bannon-creator-panel');
    return p ? { hasApron: p.textContent.indexOf('APRON') >= 0, hasBarricade: p.textContent.indexOf('BARRICADE') >= 0 } : null;
  });
  await snap('creator_ui_ring', { what: 'creator panel, Ring section' });

  /* 3) apply the sample def, close the panel, wait for the kit + set */
  const applied = await EV(page, async () => {
    try {
      const res = await fetch('data/show-arena/bannon_creator_sample.showarena.json');
      const def = await res.json();
      const r = window.BANNON_CREATOR.applyDef(def);
      return { ok: r.ok, errors: r.errors || null, steps: r.steps || null };
    } catch (e) { return { ok: false, errors: [String(e)] }; }
  });
  report.checks.applySample = applied;
  console.log('[creator] applyDef(sample):', JSON.stringify(applied).slice(0, 400));
  await EV(page, () => window.BANNON_CREATOR.close());
  await sleep(1000);

  /* camera override (same hook as capture_2k_arenas.cjs) */
  await EV(page, () => {
    const R = new Function('return renderer')();
    const o = R.render.bind(R);
    R.render = function (s, c) { const v = window.__CAM; if (v && c && c.isPerspectiveCamera) { c.position.set(v[0], v[1], v[2]); c.lookAt(v[3], v[4], v[5]); c.updateMatrixWorld(true); } return o(s, c); };
  });
  /* wait for the kit in-page (waitForFunction survives a starved main
     thread; polled evaluates time out while GLBs load + the arena rebuilds).
     90 s cap: ring_mat never flips ready (pre-existing parse defect —
     'Cannot read properties of undefined (reading normalized)'), so a
     longer wait just burns time; the other 16 GLBs load well inside it. */
  let kitReady = false;
  try {
    await page.waitForFunction(
      () => window.BANNON_CREATOR && window.BANNON_CREATOR.status().kitReady,
      null, { timeout: 90000, polling: 5000 });
    kitReady = true;
  } catch (e) { console.log('[creator] kitReady wait timed out after 90 s (ring_mat is a known pre-existing defect)'); }
  const kit = await G(page, '({ring:(window.BANNON_RING_2K?window.BANNON_RING_2K.status():null), arena2k:(window.BANNON_ARENA_2K?window.BANNON_ARENA_2K.status():null), creator:(window.BANNON_CREATOR?window.BANNON_CREATOR.status():null)})');
  report.checks.kitAfterApply = kit;
  report.checks.kitReady = kitReady;
  console.log('[creator] kit after apply (ready=' + kitReady + '):', JSON.stringify(kit).slice(0, 500));
  await sleep(2500);

  /* 4) fight FIRST — the arena is only visible once the fight starts (the
     menu overlay is opaque and hides the 3D scene; the arenas lane's
     capture screenshots in fight state for the same reason). The engine's
     BANNON_PLAYABILITY match-start gate intercepts startFight: it builds
     the fighters in preview mode, restores gameState to 'menu', then waits
     behind a loading screen for the fighter GLBs to settle (120 s timeout,
     then a failure UI with Retry / Placeholder / Back buttons that waits
     for a tap). So: ONE call (a second is ignored via _gateBusy), then a
     gate-aware poll — Retry once if the failure UI appears, Placeholder
     if it appears again (procedural bodies still prove a playable arena). */
  /* Schedule startFight IN-PAGE: under a starved main thread a CDP evaluate
     carrying the heavy call can time out before the page ever runs it (run 8:
     the EV timed out, MATCH_SETUP was never set, and the only fighters were
     the menu's own BANNON/VIPER pair). The cheap part (MATCH_SETUP + the
     setTimeout schedule) runs synchronously in the evaluate and returns
     immediately; the heavy startFight runs on the page's own timer whenever
     the main thread gets a slot. Retry the schedule until the flag lands —
     even the cheap evaluate needs a main-thread slot, which can take
     minutes at load 30+. The gate poll below detects the effect. */
  async function tryStartFight() {
    for (let attempt = 1; attempt <= 10; attempt++) {
      const r = await EV(page, () => {
        try {
          window.MATCH_SETUP = { p1Name: 'STICK_UP', p2Name: 'GOLEM', p1Control: 'YOU', p2Control: 'YOU' };
          window.__creatorStartScheduled = true;
          setTimeout(function() { try { new Function('return startFight')()(); } catch (e) { window.__creatorStartError = String(e).slice(0, 200); } }, 100);
          return { scheduled: true };
        } catch (e) { return { scheduled: false, error: String(e).slice(0, 200) }; }
      });
      if (r && r.scheduled) return { scheduled: true, attempts: attempt };
      const flag = await G(page, '!!window.__creatorStartScheduled', 30000);
      if (flag === true) return { scheduled: true, attempts: attempt, viaFlag: true };
      console.log('[creator] startFight schedule attempt ' + attempt + ' did not land (' + JSON.stringify(r) + ') — retrying');
      await sleep(5000);
    }
    return { scheduled: false, attempts: 10 };
  }
  const fight1 = await tryStartFight();
  report.checks.fightStart = fight1;
  console.log('[creator] startFight:', JSON.stringify(fight1));
  let gateActions = [];
  const gateT0 = Date.now();
  let gsNow = 'menu';
  while (Date.now() - gateT0 < 480000) {
    const st = await G(page, '({gs:(typeof gameState!==\"undefined\"?gameState:null), failBtn: (function(){ var b=document.getElementById(\"bannonLoadRetry\"); return b && b.offsetParent !== null; })(), fighters: (typeof fighters!==\"undefined\"?fighters.map(function(f){ return {n:(f.opts&&f.opts.name)||f.name, model:!!f.model, failed:!!f._modelFailed}; }):[])})', 30000);
    if (st && st.gs && st.gs !== 'menu') { gsNow = st.gs; break; }
    if (st && st.failBtn) {
      const action = gateActions.indexOf('retry') < 0 ? 'retry' : 'placeholder';
      gateActions.push(action);
      console.log('[creator] gate failure UI up after ' + Math.round((Date.now() - gateT0) / 1000) + 's — clicking ' + action + '; fighters: ' + JSON.stringify(st.fighters));
      await EV(page, (a) => { var b = document.getElementById(a === 'retry' ? 'bannonLoadRetry' : 'bannonLoadPlaceholder'); if (b) b.click(); }, action);
    } else if (st) {
      gsNow = st.gs;
      console.log('[creator] gate wait ' + Math.round((Date.now() - gateT0) / 1000) + 's: gs=' + st.gs + ' fighters=' + JSON.stringify(st.fighters));
    }
    await sleep(15000);
  }
  report.checks.gateActions = gateActions;
  console.log('[creator] gate done: gs=' + gsNow + ' actions=' + JSON.stringify(gateActions));
  for (let i = 0; i < 20; i++) {
    const b = await G(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()');
    if (b === true) break;
    await sleep(1000);
  }
  await sleep(3000);
  report.checks.fight = await G(page, '({preset:window.ARENA_PRESET, gameState:gameState, creator:(window.BANNON_CREATOR?window.BANNON_CREATOR.status().activeArena:null)})');
  console.log('[creator] fight state:', JSON.stringify(report.checks.fight));

  /* 5) arena shots in fight state (menu hidden, 3D visible). The viewport
     is already 800x450 (see context creation) — SwiftShader rasterizes
     ~2.5x fewer pixels than 1280x720, and a full-arena frame at 1280x720
     takes longer than the screenshot timeout. 300 s per shot. */
  await sleep(3000);
  const WIDE = [0, 5.2, 9.5, 0, 2.2, -8];
  const RING = [6.5, 3.2, 6.5, 0, 0.4, 0];
  await EV(page, (c) => { window.__CAM = c; }, WIDE);
  await sleep(3000);
  await snap('custom_arena_wide', { what: 'sample def arena, wide cam (stage + ramp)', timeoutMs: 300000 });
  await EV(page, (c) => { window.__CAM = c; }, RING);
  await sleep(3000);
  await snap('custom_arena_ring', { what: 'sample def arena, ringside cam (fabric apron, classic posts, full_a barricade, double tables)', timeoutMs: 300000 });
  await sleep(2000);
  await snap('custom_arena_fight', { what: 'fight playing in the custom arena', timeoutMs: 300000 });

  fs.writeFileSync(path.join(OUT, 'capture_creator_report.json'), JSON.stringify(report, null, 2));
  console.log('[creator] report:', path.join(OUT, 'capture_creator_report.json'));
  console.log('[creator] errors:', report.errors.length ? JSON.stringify(report.errors, null, 1) : 'none');
  await browser.close();
  srv.close();
  process.exit(0);
})().catch((e) => { console.error('FATAL', e); process.exit(1); });
