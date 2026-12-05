// smoke.cjs — quick boot check for the BANNON_MOVEMENT brick on the test overlay.
// Serves fix/test-root, loads the game at 412x915, waits for the menu, then
// runs BANNON_MOVEMENT.selfTest() + stats() in-page and screenshots the menu.
// Proves the brick loads, installs its wraps, and doesn't break boot.
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = process.env.SMOKE_ROOT || '/home/hatch/workspace/bannon-movement/fix/test-root';
const OUT = process.env.SMOKE_OUT || '/home/hatch/workspace/bannon-movement/fix/smoke';
const PORT = parseInt(process.env.SMOKE_PORT || '8936', 10);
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

  let menuAt = null;
  const dl = Date.now() + 300000;
  for (let i = 0; i < 60 && Date.now() < dl; i++) {
    await sleep(5000);
    const p = await page.evaluate(() => {
      try{
        const bs = document.getElementById('bootScreen');
        return { gs: (typeof gameState !== 'undefined') ? gameState : null,
                 bootVisible: !!(bs && bs.offsetParent !== null),
                 mv: !!(window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.__installed) };
      }catch(e){ return { err: String(e.message).slice(0, 80) }; }
    }).catch(() => ({ timeout: true }));
    if (i % 6 === 0) console.log('[' + t() + 's] boot poll:', JSON.stringify(p));
    // TRUE boot signal: BOOT.hide() REMOVES the bootScreen element from the
    // DOM (after the readyState phase, i.e. after ALL scripts parsed —
    // including this brick, the last block). offsetParent is useless here
    // (bootScreen is position:fixed, so offsetParent is always null) and
    // btnFight is visible in the static HTML before boot completes.
    const booted = await page.evaluate(() => {
      try{
        return { bootGone: document.getElementById('bootScreen') === null,
                 mv: !!(window.BANNON_MOVEMENT && window.BANNON_MOVEMENT.__installed) };
      } catch(e){ return { bootGone: false, mv: false }; }
    }).catch(() => ({ bootGone: false, mv: false }));
    if (p.gs === 'menu' && booted.bootGone && booted.mv) { menuAt = t(); console.log('[' + t() + 's] MENU reached (bootScreen removed, brick installed)'); break; }
  }
  if (!menuAt) console.log('MENU NOT REACHED in 300s');

  // Give the 2.5s delayed update wrap time to install (menu takes >>2.5s anyway).
  await sleep(3000);
  const selfTest = await page.evaluate(() => {
    try{ return window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.selfTest() : { error: 'no namespace' }; }
    catch(e){ return { error: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ error: 'eval timeout: ' + String(e.message).slice(0, 80) }));
  console.log('SELFTEST:', JSON.stringify(selfTest, null, 1));
  const stats = await page.evaluate(() => {
    try{ return window.BANNON_MOVEMENT ? window.BANNON_MOVEMENT.stats() : { error: 'no namespace' }; }
    catch(e){ return { error: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ error: 'eval timeout' }));
  console.log('STATS:', JSON.stringify(stats, null, 1));
  // Load a GEN_ clip live and confirm the sweeper rebases it.
  const clipCheck = await page.evaluate(async () => {
    try{
      if (typeof window.loadClipFor !== 'function') return { error: 'no loadClipFor' };
      const c = await window.loadClipFor('GEN_WALK_FWD');
      await new Promise(r => setTimeout(r, 2500)); // sweeper runs every 2s
      const clip = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips.GEN_WALK_FWD : null;
      if (!clip) return { error: 'clip not in STUDIO.clips' };
      return { rebased: !!clip.__mvRebased, pelvisK0: clip.keys[0].pose.pelvis,
               ftLK0: clip.keys[0].pose.ftL, hasOrig: !!clip.__mvOrig };
    }catch(e){ return { error: String(e.message).slice(0, 200) }; }
  }).catch(e => ({ error: 'eval timeout: ' + String(e.message).slice(0, 80) }));
  console.log('CLIPCHECK:', JSON.stringify(clipCheck));
  console.log('PAGE ERRORS:', JSON.stringify(pageErrors.slice(0, 10)));

  const CDP = await page.context().newCDPSession(page);
  try {
    const { data } = await CDP.send('Page.captureScreenshot', { format: 'png' });
    fs.writeFileSync(path.join(OUT, 'menu.png'), Buffer.from(data, 'base64'));
    console.log('SHOT menu.png');
  } catch (e) { console.log('SHOT FAILED'); }

  fs.writeFileSync(path.join(OUT, 'smoke_report.json'), JSON.stringify(
    { menuAt, selfTest, stats, clipCheck, pageErrors: pageErrors.slice(0, 20) }, null, 1));
  await ctx.close();
  await browser.close(); srv.close();
  console.log('SMOKE DONE at ' + t() + 's');
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
