// diag-eyes.cjs — isolate the blank/rolled-eyes appearance in the
// PS-9 head closeups. Loads Albert fresh, screenshots the head with
// NO swap (baseline), then after swapping MAKE_UP, EYE, TEETH
// (one slot per screenshot). Also dumps the eye joints' rotations
// after each swap (if the brick's head-fit path rotates J_Eye_*,
// the numbers show it).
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
    const eyeJoints = await page.evaluate(() => window.ps3EyeJoints ? window.ps3EyeJoints() : 'no-hook');
    console.log('eye joints hook:', JSON.stringify(eyeJoints));
    async function headShot(tag) {
      await page.evaluate(() => window.ps3Camera('head'));
      await page.waitForTimeout(300);
      await page.screenshot({ path: path.join(WORKDIR, 'renders', 'ps9-diag-eyes-' + tag + '.png') });
      const ej = await page.evaluate(() => window.ps3EyeJoints ? window.ps3EyeJoints() : 'no-hook');
      console.log(tag, 'eyeJoints:', JSON.stringify(ej));
      const ms = await page.evaluate(() => window.ps3MorphState ? window.ps3MorphState() : 'no-hook');
      console.log(tag, 'morphState:', JSON.stringify(ms));
      const es = await page.evaluate(() => window.ps3EyeMeshSample ? window.ps3EyeMeshSample() : 'no-hook');
      console.log(tag, 'eyeMesh:', JSON.stringify(es));
    }
    await headShot('baseline');
    const PLAN = JSON.parse(fs.readFileSync(path.join(WORKDIR, 'repo', 'tools', 'mcd2glb', 'swap_gate_pool.json'), 'utf8'));
    for (const slot of ['MAKE_UP', 'EYE', 'TEETH']) {
      const donor = PLAN.slots[slot].donor_file;
      const res = await page.evaluate(([s, d]) => window.ps3RunSlot(s, d), [slot, 'assets/glb/' + donor]);
      console.log(slot, 'swap ok:', res.ok, 'meshes:', JSON.stringify(res.result && res.result.meshes));
      await headShot(slot.toLowerCase());
    }
  } finally {
    await browser.close();
    server.close();
  }
})().catch((e) => { console.error('diag crashed:', e); process.exit(2); });
