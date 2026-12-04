// debug_brick.cjs — minimal probe: load the staged page, dump console + pageerrors,
// check whether the brick script tag exists in the DOM and whether the module loaded.
const http = require('http');
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const HOME = process.env.HOME;
const CLONE = path.join(HOME, 'workspace/bannon-upgrade');
const STAGED = path.join(__dirname, 'stage-land/BANNON_v150.html');
const STAGED_URL = '/BANNON_v150.html';
const PORT = 8948;
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.glb': 'model/gltf-binary', '.png': 'image/png', '.jpg': 'image/jpeg', '.css': 'text/css',
  '.wasm': 'application/wasm' };
const srv = http.createServer((req, res) => {
  let p = decodeURIComponent(req.url.split('?')[0]);
  if (p === '/') p = STAGED_URL;
  const f = (p === STAGED_URL) ? STAGED : path.join(CLONE, p);
  if (!fs.existsSync(f) || fs.statSync(f).isDirectory()) { res.writeHead(404); return res.end('nf'); }
  res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream', 'Cache-Control': 'no-cache' });
  fs.createReadStream(f).pipe(res);
});
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

(async () => {
  await new Promise((r) => srv.listen(PORT, r));
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
      '--proxy-bypass-list=<-loopback>', '--disable-dev-shm-usage'],
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true });
  const page = await ctx.newPage();
  page.on('console', (m) => { const t = m.text(); if (/ROSTER_SELECT|error|Error/i.test(t)) console.log('[console.' + m.type() + '] ' + t.slice(0, 300)); });
  page.on('pageerror', (e) => console.log('[pageerror] ' + String(e.message).slice(0, 500)));
  const rapierDir = path.join(CLONE, 'node_modules/@dimforge/rapier3d-compat');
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
  await page.goto(`http://127.0.0.1:${PORT}${STAGED_URL}`, { waitUntil: 'commit', timeout: 120000 });
  for (let i = 0; i < 30; i++) {
    await sleep(10000);
    const p = await page.evaluate(() => ({
      gs: (typeof gameState !== 'undefined') ? gameState : '?',
      scripts: document.scripts.length,
      brickScript: Array.from(document.scripts).some((s) => (s.textContent || '').includes('BANNON_GODWITHIN_ROSTER_SELECT')),
      brick: !!(window.BANNON_GODWITHIN_ROSTER_SELECT),
      gw: !!(window.BANNON_GODWITHIN),
      startFight: typeof window.startFight,
      pmBtn: !!document.getElementById('pmGodWithin'),
      pmVisible: !!(document.getElementById('pmGodWithin') && document.getElementById('pmGodWithin').offsetParent),
      readyState: document.readyState,
    })).catch((e) => ({ evalErr: String(e).slice(0, 200) }));
    console.log('[' + ((i + 1) * 10) + 's] ' + JSON.stringify(p));
    if (p.brick) break;
  }
  await browser.close();
  srv.close();
  process.exit(0);
})().catch((e) => { console.error('DEBUG ERROR', e); process.exit(2); });
