// debug-brick.cjs — why doesn't the BANNON_MOVEMENT script block execute?
// Loads the overlay page, dumps document.scripts (what the HTML parser
// actually found), all console output, and the namespace check.
const http = require('http');
const fs = require('fs');
const path = require('path');
const ROOT = '/home/hatch/workspace/bannon-movement/fix/test-root';
const PORT = 8937;
const MIME = { '.html':'text/html','.js':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.png':'image/png','.jpg':'image/jpeg','.css':'text/css',
  '.wasm':'application/wasm','.bin':'application/octet-stream' };
const srv = http.createServer((req, res) => {
  let p = decodeURIComponent(req.url.split('?')[0]);
  if (p === '/') p = '/BANNON_v150.html';
  const f = path.join(ROOT, p);
  if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
  res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream', 'Cache-Control': 'no-cache' });
  fs.createReadStream(f).pipe(res);
});
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const { chromium } = require('playwright');
  await new Promise(r => srv.listen(PORT, r));
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--disable-dev-shm-usage']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 } });
  const page = await ctx.newPage();
  const logs = [];
  page.on('console', m => logs.push(m.type() + ': ' + m.text().slice(0, 200)));
  page.on('pageerror', e => logs.push('PAGEERROR: ' + String(e.message).slice(0, 200)));
  const rapierDir = path.join(ROOT, 'node_modules/@dimforge/rapier3d-compat');
  const esFile = path.join(rapierDir, 'rapier.es.js');
  const wasmFile = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');
  if (fs.existsSync(esFile) && fs.existsSync(wasmFile)) {
    await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', r => r.fulfill({ contentType: 'text/javascript', body: fs.readFileSync(esFile) }));
    await page.route('**/rapier_wasm3d_bg.wasm', r => r.fulfill({ contentType: 'application/wasm', body: fs.readFileSync(wasmFile) }));
  }
  await page.route('**/assets/models/crowd/*', r => r.abort('failed'));
  await page.route('**/assets/models/arena_props/*', r => r.abort('failed'));
  await page.route('**/health', r => r.abort('failed'));
  await page.route('**/api/forge*', r => r.abort('failed'));

  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  // Wait for the menu button (real boot), up to 300s.
  let menu = false;
  for (let i = 0; i < 60 && !menu; i++){
    await sleep(5000);
    menu = await page.evaluate(() => {
      try{ const b = document.getElementById('btnFight'); return !!(b && b.offsetParent !== null); }
      catch(e){ return false; }
    }).catch(() => false);
    if (i % 6 === 0) console.log('poll ' + (i * 5) + 's menu=' + menu);
  }
  console.log('MENU:', menu);
  const info = await page.evaluate(() => {
    const scripts = Array.from(document.scripts);
    const tail = scripts.slice(-4).map(s => ({
      len: (s.textContent || '').length,
      head: (s.textContent || '').slice(0, 100),
      src: s.src || null
    }));
    const mvScript = scripts.find(s => (s.textContent || '').includes('BANNON_MOVEMENT — BEGIN'));
    return {
      scriptCount: scripts.length,
      tail,
      mvScriptFound: !!mvScript,
      mvScriptLen: mvScript ? mvScript.textContent.length : null,
      mvNamespace: !!window.BANNON_MOVEMENT,
      playabilityLate: logsCheck(),
      gameState: (typeof gameState !== 'undefined') ? gameState : null
    };
    function logsCheck(){ return null; }
  });
  console.log('PAGE INFO:', JSON.stringify(info, null, 1));
  console.log('--- console lines mentioning MOVEMENT / PLAYABILITY / error ---');
  for (const l of logs){
    if (/MOVEMENT|PLAYABILITY|PAGEERROR|Uncaught|SyntaxError/i.test(l)) console.log(' ', l);
  }
  console.log('--- total console lines:', logs.length);
  await ctx.close();
  await browser.close(); srv.close();
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
