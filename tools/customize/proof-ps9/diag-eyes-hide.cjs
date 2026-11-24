// diag-eyes-hide.cjs — hide each eye-area mesh in turn (no swap)
// and screenshot the head. If hiding Albert's own M_transB_eyeshadow
// restores normal eyes, that mesh (opaque in this pipeline) is
// covering the eyeballs -- the blank-eyes cause.
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const MIME = { '.html': 'text/html', '.js': 'text/javascript',
  '.json': 'application/json', '.png': 'image/png', '.glb': 'model/gltf-binary' };

function findChromium() {
  const base = path.join(process.env.HOME, '.cache', 'ms-playwright');
  for (const d of fs.readdirSync(base).filter((x) => x.startsWith('chromium-') && !x.includes('headless')).sort().reverse()) {
    for (const c of [path.join(base, d, 'chrome-linux64', 'chrome'), path.join(base, d, 'chrome-linux', 'chrome')]) {
      if (fs.existsSync(c)) return c;
    }
  }
  throw new Error('no chromium');
}

(async () => {
  const server = http.createServer((req, res) => {
    try {
      const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
      const file = path.join(WORKDIR, urlPath);
      if (!file.startsWith(WORKDIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
        res.writeHead(404); res.end('nf'); return;
      }
      res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
      fs.createReadStream(file).pipe(res);
    } catch (e) { res.writeHead(500); res.end(String(e)); }
  });
  await new Promise((r) => server.listen(0, '127.0.0.1', r));
  const port = server.address().port;
  const browser = await chromium.launch({ executablePath: findChromium(),
    args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'] });
  const page = await browser.newPage({ viewport: { width: 640, height: 800 } });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  try {
    await page.goto('http://127.0.0.1:' + port + '/proof/ps9-proof.html', { waitUntil: 'load', timeout: 60000 });
    await page.waitForFunction(() => window.__ps3 && (window.__ps3.ready || window.__ps3.error), null, { timeout: 180000 });
    await page.evaluate((u) => window.ps3LoadTarget(u), 'assets/glb/target_albert.glb');
    await page.evaluate(() => window.ps3Camera('head'));
    await page.waitForTimeout(300);
    // Hide the eyeshadow, screenshot; unhide is not available, so
    // reload the target between hides.
    await page.evaluate(() => window.ps3HideMesh('M_transB_eyeshadow'));
    await page.waitForTimeout(300);
    await page.screenshot({ path: path.join(WORKDIR, 'renders', 'ps9-diag-eyes-noeyeshadow.png') });
    console.log('shot: noeyeshadow');
    await page.evaluate((u) => window.ps3LoadTarget(u), 'assets/glb/target_albert.glb');
    await page.evaluate(() => window.ps3Camera('head'));
    await page.evaluate(() => window.ps3HideMesh('M_Eyelash'));
    await page.waitForTimeout(300);
    await page.screenshot({ path: path.join(WORKDIR, 'renders', 'ps9-diag-eyes-noeyelash.png') });
    console.log('shot: noeyelash');
  } finally {
    await browser.close();
    server.close();
  }
})().catch((e) => { console.error('diag crashed:', e); process.exit(2); });
