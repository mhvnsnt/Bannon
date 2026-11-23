// diag2_uvmap.cjs — paint a labelled 4x4 UV grid over the whole outfit
// texture and render it, so the model itself shows which UV cell each
// surface samples. Decisive for the waistband-front question: the
// raycast says the waistband front is UV (0.97, 0.40), but a logo
// drawn there does not appear on the waistband in the render.
//
// Run: node proof/diag2_uvmap.cjs
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const RENDERS = path.join(WORKDIR, 'renders');

const MIME = {
  '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.glb': 'model/gltf-binary',
  '.css': 'text/css',
};

function findChromium() {
  const base = path.join(process.env.HOME, '.cache', 'ms-playwright');
  const cands = [];
  for (const d of fs.readdirSync(base).filter((x) => x.startsWith('chromium-') && !x.includes('headless')).sort().reverse()) {
    cands.push(path.join(base, d, 'chrome-linux64', 'chrome'));
    cands.push(path.join(base, d, 'chrome-linux', 'chrome'));
  }
  for (const c of cands) {
    if (fs.existsSync(c)) return c;
  }
  throw new Error('no chromium build found under ' + base);
}

function extractBrick() {
  const html = fs.readFileSync(path.join(WORKDIR, 'BANNON_CUSTOMIZE.html'), 'utf8');
  const m = html.match(/<script>([\s\S]*?)<\/script>/);
  if (!m) throw new Error('no <script> block in BANNON_CUSTOMIZE.html');
  fs.writeFileSync(path.join(WORKDIR, 'proof', 'brick.js'), m[1]);
  console.log('brick extracted: ' + m[1].length + ' bytes');
}

function serve() {
  return new Promise((resolve) => {
    const server = http.createServer((req, res) => {
      try {
        const urlPath = decodeURIComponent(new URL(req.url, 'http://x').pathname);
        const file = path.join(WORKDIR, urlPath);
        if (!file.startsWith(WORKDIR) || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
          res.writeHead(404); res.end('not found: ' + urlPath); return;
        }
        res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
        fs.createReadStream(file).pipe(res);
      } catch (e) {
        res.writeHead(500); res.end(String(e));
      }
    });
    server.listen(0, '127.0.0.1', () => resolve(server));
  });
}

(async () => {
  extractBrick();
  const server = await serve();
  const port = server.address().port;
  const url = 'http://127.0.0.1:' + port + '/proof/proof.html';
  const browser = await chromium.launch({
    executablePath: findChromium(),
    args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'],
  });
  const page = await browser.newPage({ viewport: { width: 900, height: 1200 } });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  try {
    await page.goto(url, { waitUntil: 'load', timeout: 60000 });
    await page.waitForFunction(() => window.__proof && (window.__proof.ready || window.__proof.error),
      null, { timeout: 180000 });
    const boot = await page.evaluate(() => ({ ready: window.__proof.ready, error: window.__proof.error }));
    if (!boot.ready) { console.error('BOOT FAILED: ' + boot.error); process.exitCode = 2; return; }

    await page.evaluate(() => window.runStage(0));
    await page.evaluate(() => window.runStage(1));

    // Paint the 4x4 labelled grid over the whole outfit texture.
    // Cell (col,row): col = u quarter 0-3 (left->right), row = v quarter
    // 0-3 (TOP->bottom of the canvas image = v 0->1 when flipY=false).
    // Label is the cell's (u,v) quarter, e.g. "U3V1".
    const painted = await page.evaluate(() => {
      const B = window.BANNON_CUSTOMIZE;
      const mesh = window.__diag.meshByName('M_Outfit');
      const colors = [
        ['#e6194B', '#3cb44b', '#ffe119', '#4363d8'],
        ['#f58231', '#911eb4', '#42d4f4', '#f032e6'],
        ['#bfef45', '#fabed4', '#469990', '#dcbeff'],
        ['#9A6324', '#fffac8', '#800000', '#aaffc3'],
      ];
      const g = document.createElement('canvas');
      g.width = 1024; g.height = 1024;
      const ctx = g.getContext('2d');
      for (let row = 0; row < 4; row++) {
        for (let col = 0; col < 4; col++) {
          ctx.fillStyle = colors[row][col];
          ctx.fillRect(col * 256, row * 256, 256, 256);
          ctx.fillStyle = '#000';
          ctx.font = 'bold 72px sans-serif';
          ctx.textAlign = 'center';
          ctx.fillText('U' + col + 'V' + row, col * 256 + 128, row * 256 + 140);
        }
      }
      return B._composite(mesh, [{ image: g, u: 0.5, v: 0.5, w: 1, h: 1, opacity: 1 }]);
    });
    console.log('grid painted: ' + painted);

    await page.evaluate(() => window.setCamera('full'));
    await page.waitForTimeout(300);
    await page.screenshot({ path: path.join(RENDERS, 'diag2-uvmap-front.png'), timeout: 180000 });
    console.log('  shot diag2-uvmap-front.png');
    await page.evaluate(() => window.setCamera('outfit'));
    await page.waitForTimeout(300);
    await page.screenshot({ path: path.join(RENDERS, 'diag2-uvmap-outfit.png'), timeout: 180000 });
    console.log('  shot diag2-uvmap-outfit.png');
    await page.evaluate(() => {
      const f = window.__diag.fighter();
      f.model.rotation.y = Math.PI;
      window.__diag.render();
    });
    await page.evaluate(() => window.setCamera('full'));
    await page.waitForTimeout(300);
    await page.screenshot({ path: path.join(RENDERS, 'diag2-uvmap-back.png'), timeout: 180000 });
    console.log('  shot diag2-uvmap-back.png');
  } finally {
    await browser.close();
    server.close();
  }
  console.log('DIAG2 DONE');
})().catch((e) => { console.error('diag2 crashed:', e); process.exit(2); });
