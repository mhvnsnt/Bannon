// smoke-ar.cjs — boot smoke for the physics replacement (BANNON_MOVEMENT
// v1.0.9 + BANNON_ACTIVERAGDOLL v1.0.0) on the physics lane's test overlay.
// Serves ./test-root, loads the game at 412x915, waits for the menu, then
// runs BOTH bricks' selfTest() + stats() in-page and screenshots the menu.
// Proves the bricks load, install their wraps, and don't break boot.
// NOTE: the Rapier world (window.__bpw) is created lazily at fight start,
// so the AR selfTest's 'gravity -9.81' check is EXPECTED to fail at menu
// (world not created yet) and pass in-fight (the watchdog sets it once the
// world exists). The full capture run verifies it live.
// Usage: NODE_PATH=~/workspace/.pw-tmp/node_modules BANNON_CHROMIUM=<chrome> node smoke-ar.cjs
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = process.env.SMOKE_ROOT || path.join(__dirname, 'test-root');
const OUT = process.env.SMOKE_OUT || path.join(__dirname, 'smoke');
const PORT = parseInt(process.env.SMOKE_PORT || '8937', 10);
fs.mkdirSync(OUT, { recursive: true });

const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.fbx':'application/octet-stream','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain',
  '.jgz':'application/octet-stream','.wasm':'application/wasm' };
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
const sleep = ms => new Promise(r => setTimeout(r, ms));

(async () => {
  const { chromium } = require('playwright');
  const srv = await serve(PORT);
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const pageErrors = [];
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  page.setDefaultTimeout(120000); // evaluates get 120s under load (see note below)
  page.on('pageerror', e => pageErrors.push(String(e.message).split('\n')[0].slice(0, 200)));
  page.on('console', m => { if (m.type() === 'error') pageErrors.push('console: ' + m.text().slice(0, 160)); });

  const rapierDir = path.join(ROOT, 'node_modules/@dimforge/rapier3d-compat');
  const esFile = path.join(rapierDir, 'rapier.es.js');
  const wasmFile = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');
  if (fs.existsSync(esFile) && fs.existsSync(wasmFile)) {
    await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', async (route) => {
      await route.fulfill({ contentType: 'text/javascript', body: fs.readFileSync(esFile) });
    });
    await page.route('**/rapier_wasm3d_bg.wasm', async (route) => {
      await route.fulfill({ contentType: 'application/wasm', body: fs.readFileSync(wasmFile) });
    });
  }
  await page.route('**/assets/models/crowd/*', route => route.abort('failed'));
  await page.route('**/assets/models/arena_props/*', route => route.abort('failed'));
  await page.route('**/health', route => route.abort('failed'));
  await page.route('**/api/forge*', route => route.abort('failed'));

  console.log('[' + t() + 's] goto overlay');
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });

  // Under load the page's main thread is busy parsing megabytes of JS for
  // minutes, and a page.evaluate cannot run until it frees up. Poll with a
  // SHORT race (20s) and a LONG deadline (600s): a busy page costs 20s per
  // miss, and the loop gets many chances to catch the responsive moment.
  // (Long 120s evaluate timeouts burn the deadline in ~2 iterations —
  // smoke run 4 died that way. A 15s race was run 2's design, killed by a
  // VM restart, not by the design.) ONE evaluate per iteration (poll +
  // booted checks combined) to halve the evaluate load. NOTE: Playwright
  // 1.55's page.evaluate takes only (fn, arg) — a 3rd options arg THROWS
  // "Too many arguments" (smoke run 3 died exactly that way).
  const evRace = (fn, ms) => Promise.race([
    page.evaluate(fn).catch(() => ({ timeout: true })),
    sleep(ms).then(() => ({ timeout: true }))
  ]);
  let menuAt = null;
  const dl = Date.now() + 600000;
  for (let i = 0; i < 120 && Date.now() < dl; i++) {
    await sleep(5000);
    const p = await evRace(() => {
      try{
        return { gs: (typeof gameState !== 'undefined') ? gameState : null,
                 rs: document.readyState,
                 bootGone: document.getElementById('bootScreen') === null,
                 mv: !!(window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.__installed),
                 ar: !!(window.BANNON_ACTIVERAGDOLL && window.BANNON_ACTIVERAGDOLL.stats && window.BANNON_ACTIVERAGDOLL.stats.installed) };
      }catch(e){ return { err: String(e.message).slice(0, 80) }; }
    }, 20000);
    if (i % 6 === 0) console.log('[' + t() + 's] boot poll:', JSON.stringify(p));
    if (p.gs === 'menu' && p.bootGone && p.mv && p.ar) { menuAt = t(); console.log('[' + t() + 's] MENU reached (bootScreen removed, both bricks installed)'); break; }
  }
  if (!menuAt) console.log('MENU NOT REACHED in 600s');

  await sleep(3000);
  // Post-menu evals: the page is responsive by now (menu confirmed), so a
  // plain evaluate with a 60s race is plenty.
  const ev60 = (fn) => Promise.race([
    page.evaluate(fn).catch(e => ({ error: 'eval error: ' + String(e.message).slice(0, 80) })),
    sleep(60000).then(() => ({ error: 'eval timeout 60s' }))
  ]);
  const mvTest = await ev60(() => {
    try{ return window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.selfTest() : { error: 'no namespace' }; }
    catch(e){ return { error: String(e.message).slice(0, 200) }; }
  });
  console.log('MV SELFTEST:', JSON.stringify(mvTest, null, 1));
  const arTest = await ev60(() => {
    try{ return window.BANNON_ACTIVERAGDOLL ? window.BANNON_ACTIVERAGDOLL.selfTest() : { error: 'no namespace' }; }
    catch(e){ return { error: String(e.message).slice(0, 200) }; }
  });
  console.log('AR SELFTEST:', JSON.stringify(arTest, null, 1));
  const arStats = await ev60(() => {
    try{ return window.BANNON_ACTIVERAGDOLL ? window.BANNON_ACTIVERAGDOLL.statsSummary() : { error: 'no namespace' }; }
    catch(e){ return { error: String(e.message).slice(0, 200) }; }
  });
  console.log('AR STATS:', JSON.stringify(arStats, null, 1));
  const physState = await ev60(() => {
    try{
      const w = window.__bpw;
      return { bpwExists: !!w, gravityY: w && w.gravity ? w.gravity.y : null,
               stepARIsAR: !!(window.BPHYS && window.BPHYS.stepAR && window.BPHYS.stepAR.__activeragdoll === 1),
               buildARWrapped: !!(window.BPHYS && window.BPHYS.buildAR),
               rapierReady: !!window.RAPIER_READY, realPhys: !!window.REAL_PHYS, rkBody: !!window.RK_BODY };
    }catch(e){ return { error: String(e.message).slice(0, 200) }; }
  });
  console.log('PHYS STATE:', JSON.stringify(physState));
  console.log('PAGE ERRORS:', JSON.stringify(pageErrors.slice(0, 10)));

  const CDP = await page.context().newCDPSession(page);
  try {
    const { data } = await CDP.send('Page.captureScreenshot', { format: 'png' });
    fs.writeFileSync(path.join(OUT, 'menu.png'), Buffer.from(data, 'base64'));
    console.log('SHOT menu.png');
  } catch (e) { console.log('SHOT FAILED'); }

  fs.writeFileSync(path.join(OUT, 'smoke_report.json'), JSON.stringify(
    { menuAt, mvTest, arTest, arStats, physState, pageErrors: pageErrors.slice(0, 20) }, null, 1));
  await ctx.close();
  await browser.close(); srv.close();
  console.log('SMOKE DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
