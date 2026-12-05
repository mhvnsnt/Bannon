// diag-knee.cjs — one-shot diagnostic: swap KNEE_PADS onto the morphed
// Tensai target and report the fitted pad vs the morphed leg, station
// by station (window.ps3KneeDiag). Proof-only, not shipped.
//
//   node proof/diag-knee.cjs [padName] [target] [weight]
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
  const padName = process.argv[2] || 'M_R_Kneepad';
  const target = process.argv[3] || 'assets/glb/target_tensai_blend.glb';
  const weight = parseFloat(process.argv[4] || '1');
  const slot = padName.includes('Elbow') ? 'ELBOW_PADS' : 'KNEE_PADS';
  const donor = padName.includes('Elbow') ? 'assets/glb/donor_elbow_pads.glb' : 'assets/glb/donor_knee_pads.glb';
  extractBricks();
  const server = await serve();
  const port = server.address().port;
  const browser = await chromium.launch({ executablePath: findChromium(), args: ['--no-sandbox', '--use-gl=swiftshader'] });
  const page = await browser.newPage({ viewport: { width: 640, height: 800 } });
  page.on('pageerror', (e) => console.log('[pageerror]', String(e).split('\n')[0]));
  await page.goto('http://127.0.0.1:' + port + '/proof/ps3-proof.html', { waitUntil: 'load' });
  await page.waitForFunction(() => window.__ps3 && window.__ps3.ready, null, { timeout: 60000 });
  const lt = await page.evaluate((u) => window.ps3LoadTarget(u), target);
  console.log('target:', JSON.stringify(lt));
  if (target.includes('tensai')) {
    const sm = await page.evaluate((w) => window.ps3SetMorphAll('Body_Tensai', w), weight);
    console.log('morph:', JSON.stringify(sm));
  }
  // Capture pre-push pad positions: wrap _pushOutOfLimb to stash the
  // POSITION array at entry (after the anchor, before the push), then
  // call through to the original. window.__prePush[meshName] is a
  // plain array parallel to the position attribute.
  await page.evaluate(() => {
    window.__prePush = {};
    const B = window.BANNON_CUSTOMIZE;
    const orig = B._pushOutOfLimb;
    B._pushOutOfLimb = function (partMesh, targetRef, jointPos, morphedPos, profileMeshes) {
      try {
        const p = partMesh.geometry.attributes.position;
        window.__prePush[partMesh.name] = Array.from(p.array);
      } catch (e) {}
      return orig.call(this, partMesh, targetRef, jointPos, morphedPos, profileMeshes);
    };
  });
  const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), [slot, donor]);
  console.log('swap:', JSON.stringify(res && res.op));
  const diag = await page.evaluate((n) => window.ps3KneeDiag(n), padName);
  console.log(JSON.stringify(diag, null, 1));
  await browser.close();
  server.close();
})().catch((e) => { console.error(e); process.exit(1); });
