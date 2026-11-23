// debug.cjs — load the proof page, log every request/response, dump state.
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const MIME = {
  '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.glb': 'model/gltf-binary', '.css': 'text/css',
};

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      const file = path.join(WORKDIR, urlPath);
      if (!file.startsWith(WORKDIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
        console.log('404 ' + urlPath);
        res.writeHead(404); res.end('not found'); return;
      }
      res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
      fs.createReadStream(file).pipe(res);
    } catch (e) { res.writeHead(500); res.end(String(e)); }
  });
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  const port = server.address().port;
  const base = path.join(process.env.HOME, '.cache', 'ms-playwright', 'chromium-1255', 'chrome-linux64', 'chrome');
  const browser = await chromium.launch({ executablePath: base, args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'] });
  const page = await browser.newPage({ viewport: { width: 900, height: 1200 } });
  page.on('console', (m) => console.log('[console:' + m.type() + '] ' + m.text()));
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message + '\n' + (e.stack || '')));
  page.on('requestfailed', (r) => console.log('[reqfail] ' + r.url() + ' ' + (r.failure() || {}).errorText));
  await page.goto('http://127.0.0.1:' + port + '/proof/proof.html', { waitUntil: 'load', timeout: 60000 });
  console.log('loaded, waiting 25s...');
  await page.waitForTimeout(25000);
  const state = await page.evaluate(() => ({
    hasTHREE: typeof THREE !== 'undefined',
    threeRev: typeof THREE !== 'undefined' ? THREE.REVISION : null,
    hasGLTFLoader: typeof THREE !== 'undefined' && !!THREE.GLTFLoader,
    hasBrick: !!window.BANNON_CUSTOMIZE,
    proof: window.__proof || null,
    hud: (document.getElementById('hud') || {}).textContent,
    canvases: document.querySelectorAll('canvas').length,
  }));
  console.log(JSON.stringify(state, null, 1));
  await browser.close();
  server.close();
})().catch((e) => { console.error('debug crashed:', e); process.exit(2); });
