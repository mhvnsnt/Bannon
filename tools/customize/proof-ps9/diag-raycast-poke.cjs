// diag-raycast-poke.cjs — POSITIVE CONTROL for ps9Raycast (S4c).
// Loads Albert, swaps TIGHTS (Cody), poses, then sinks a small patch
// of the trunks (front-right hip, bind-space sphere r=4 cm, x/z x0.80)
// so the skin pokes through locally while the surrounding trunks
// still cover. The raycast MUST flag the poking verts (forward miss
// + reverse hit + covered neighbours). If it reads 0 here, the
// neighbour test is too strict and the gate has a false-negative.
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
    const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), ['TIGHTS', 'assets/glb/donor_tights.glb']);
    console.log('swap ok:', res.ok);
    await page.evaluate(() => window.ps3Pose(true));
    await page.evaluate(() => window.ps3Camera('full'));
    await page.waitForTimeout(300);
    const base = await page.evaluate(() => window.ps9Raycast());
    console.log('BASELINE:', JSON.stringify({ tested: base.tested, exposed: base.exposed, bareSkipped: base.bareSkipped }));
    const sink = await page.evaluate(() => window.ps9SinkPatch(0.10, 1.00, 0.12, 0.04, 0.80));
    console.log('SUNK:', JSON.stringify(sink));
    const poked = await page.evaluate(() => window.ps9Raycast());
    console.log('POKED:', JSON.stringify({ tested: poked.tested, exposed: poked.exposed,
      bareSkipped: poked.bareSkipped, cluster: poked.cluster,
      mean_d_mm: poked.mean_d_mm, diagnosis: poked.diagnosis,
      samples: (poked.samples || []).slice(0, 8) }));
    // Screenshot the poked trunks for the eye-check.
    await page.evaluate(() => window.ps3Camera('part:M_Tights'));
    await page.waitForTimeout(300);
    await page.screenshot({ path: path.join(WORKDIR, 'renders', 'ps9-raycast-poke-control.png') });
    console.log('screenshot: renders/ps9-raycast-poke-control.png');
  } finally {
    await browser.close();
    server.close();
  }
})().catch((e) => { console.error('diag crashed:', e); process.exit(2); });
