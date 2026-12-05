// diag-hide-elbowpad.cjs — render the Tensai elbow close-up with the
// elbow pads hidden: if the black lump at the elbow vanishes,
// it is the pad poking through the jacket sleeve; if it stays,
// it is the sleeve itself.
//
//   node proof/diag-hide-elbowpad.cjs
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.glb': 'model/gltf-binary', '.css': 'text/css' };

function extractBricks() {
  for (const [html, js] of [['BANNON_CUSTOMIZE.html', 'brick.js'],
                            ['BANNON_BODY_MORPHS.html', 'bodymorphs.js']]) {
    const src = fs.readFileSync(path.join(WORKDIR, html), 'utf8');
    const m = src.match(/<script>([\s\S]*)<\/script>/);
    if (!m) throw new Error('no <script> in ' + html);
    fs.writeFileSync(path.join(WORKDIR, 'proof', js), m[1]);
  }
}
function findChromium() {
  const base = path.join(process.env.HOME, '.cache', 'ms-playwright');
  for (const d of fs.readdirSync(base).filter((x) => x.startsWith('chromium-') && !x.includes('headless')).sort().reverse()) {
    for (const c of [path.join(base, d, 'chrome-linux64', 'chrome'), path.join(base, d, 'chrome-linux', 'chrome')]) {
      if (fs.existsSync(c)) return c;
    }
  }
  throw new Error('no chromium build found under ' + base);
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
      } catch (e) { res.writeHead(500); res.end(String(e)); }
    });
    server.listen(0, '127.0.0.1', () => resolve(server));
  });
}

(async () => {
  extractBricks();
  const server = await serve();
  const port = server.address().port;
  const browser = await chromium.launch({ executablePath: findChromium(), args: ['--no-sandbox', '--use-gl=swiftshader'] });
  const page = await browser.newPage({ viewport: { width: 640, height: 800 } });
  page.on('pageerror', (e) => console.log('[pageerror]', String(e).split('\n')[0]));
  await page.goto('http://127.0.0.1:' + port + '/proof/ps3-proof.html', { waitUntil: 'load' });
  await page.waitForFunction(() => window.__ps3 && window.__ps3.ready, null, { timeout: 60000 });
  await page.evaluate((u) => window.ps3LoadTarget(u), 'assets/glb/target_tensai_blend.glb');
  await page.evaluate(() => window.ps3SetMorphAll('Body_Tensai', 1));
  await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), ['ELBOW_PADS', 'assets/glb/donor_elbow_pads.glb']);
  // Control: pads visible.
  await page.evaluate(() => window.ps3Camera('part:M_R_Elbowpad'));
  await page.screenshot({ path: path.join(WORKDIR, 'renders', 'diag-elbow-pads-on.png'), timeout: 180000 });
  // Test: pads hidden (camera stays on the close-up — do NOT re-frame,
  // ps3Camera falls back to full view when the part mesh is hidden).
  await page.evaluate(() => { window.ps3HideMesh('M_R_Elbowpad'); window.ps3HideMesh('M_L_Elbowpad'); });
  await page.screenshot({ path: path.join(WORKDIR, 'renders', 'diag-elbow-pads-off.png'), timeout: 180000 });
  console.log('shots written');
  await browser.close();
  server.close();
})().catch((e) => { console.error(e); process.exit(1); });
