// diag3_meshes.cjs — list every mesh on the fighter after the outfit
// swap (name, visible, bbox), then hide M_Combinations and re-render:
// if the waistband then shows the donor tights, M_Combinations was
// covering them.
//
// Run: node proof/diag3_meshes.cjs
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

    const meshes = await page.evaluate(() => {
      const f = window.__diag.fighter();
      const out = [];
      f.model.traverse((o) => {
        if (!o.isMesh) return;
        const box = new THREE.Box3().setFromObject(o);
        out.push({ name: o.name, visible: o.visible !== false,
          min: { x: +box.min.x.toFixed(2), y: +box.min.y.toFixed(2), z: +box.min.z.toFixed(2) },
          max: { x: +box.max.x.toFixed(2), y: +box.max.y.toFixed(2), z: +box.max.z.toFixed(2) },
          mat: o.material && o.material.name,
          hasMap: !!(o.material && o.material.map) });
      });
      return out;
    });
    meshes.forEach((m) => console.log(JSON.stringify(m)));

    // Hide M_Combinations (if visible) and re-render the outfit shot.
    const hid = await page.evaluate(() => {
      const f = window.__diag.fighter();
      let n = 0;
      f.model.traverse((o) => {
        if (o.isMesh && o.name === 'M_Combinations' && o.visible !== false) {
          o.visible = false; n++;
        }
      });
      return n;
    });
    console.log('hid M_Combinations meshes: ' + hid);
    await page.evaluate(() => window.setCamera('outfit'));
    await page.waitForTimeout(300);
    await page.screenshot({ path: path.join(RENDERS, 'diag3-no-combinations.png'), timeout: 180000 });
    console.log('  shot diag3-no-combinations.png');
  } finally {
    await browser.close();
    server.close();
  }
  console.log('DIAG3 DONE');
})().catch((e) => { console.error('diag3 crashed:', e); process.exit(2); });
