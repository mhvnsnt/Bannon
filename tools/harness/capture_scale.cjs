// capture_scale.cjs — proof screenshots for BANNON_SCALE_2K.
// Builds harness/standalone.html from the template + the REAL brick file,
// serves the harness dir (+ the 2K26 GLBs under /models/), and screenshots
// before/after with headless Chromium (SwiftShader). One fresh page per shot.
//   GLB_DIR=<dir with characters/ + arena/> node capture_scale.cjs
// Output: ../evidence/*.png + ../evidence/metrics.json
const fs = require('fs');
const path = require('path');
const http = require('http');
const DIR = __dirname;
const WORK = path.join(DIR, '..');
const OUT = path.join(WORK, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
const GLB_DIR = process.env.GLB_DIR || '/home/hatch/workspace/bannon-2k26-models/converted';

// 1. assemble the standalone page with the REAL brick (byte-for-byte)
const template = fs.readFileSync(path.join(DIR, 'standalone_template.html'), 'utf8');
const brick = fs.readFileSync(path.join(WORK, 'BANNON_SCALE_2K.html'), 'utf8');
if (!template.includes('<!--BRICK-->')) { console.error('template missing <!--BRICK--> marker'); process.exit(1); }
fs.writeFileSync(path.join(DIR, 'standalone.html'), template.replace('<!--BRICK-->', brick));
console.log('assembled standalone.html with brick (' + brick.length + ' bytes)');

// 2. static server (harness dir + /models/ -> GLB_DIR)
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.glb': 'model/gltf-binary', '.json': 'application/json', '.png': 'image/png' };
const server = http.createServer((req, res) => {
  try {
    const urlPath = decodeURIComponent(req.url.split('?')[0]);
    let file;
    if (urlPath.startsWith('/models/')) file = path.join(GLB_DIR, urlPath.slice('/models/'.length));
    else file = path.join(DIR, urlPath === '/' ? 'standalone.html' : urlPath);
    const data = fs.readFileSync(file);
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    res.end(data);
  } catch (e) { res.writeHead(404); res.end('not found: ' + req.url); }
});

const sleep = (ms) => new Promise(r => setTimeout(r, ms));

const SHOTS_ALL = [
  { name: 'scale_after_trio_side', qs: 'mode=after&shot=trio-side' },
  { name: 'scale_before_trio_side', qs: 'mode=before&shot=trio-side' },
  { name: 'scale_after_trio_ringside', qs: 'mode=after&shot=trio-ringside' },
  { name: 'scale_after_tall_short', qs: 'mode=after&shot=tall-short' },
  { name: 'scale_after_crowd_chair', qs: 'mode=after&shot=crowd-chair' },
  { name: 'scale_after_ring_top', qs: 'mode=after&shot=ring-top' },
];
// SHOTS=comma-list runs only those shots (short runs survive the sandbox kill window)
const SHOTS = process.env.SHOTS
  ? SHOTS_ALL.filter(s => process.env.SHOTS.split(',').includes(s.name))
  : SHOTS_ALL;

(async () => {
  await new Promise(r => server.listen(0, '127.0.0.1', r));
  const port = server.address().port;
  console.log('serving harness on 127.0.0.1:' + port + ' (GLB_DIR=' + GLB_DIR + ')');
  const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright-core');
  const exeCandidates = [
    '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    '/opt/meta-chromium/chrome',
  ];
  let exe = exeCandidates.find(p => fs.existsSync(p));
  if (!exe) { console.error('no chromium found'); process.exit(1); }
  console.log('chromium: ' + exe);
  const browser = await chromium.launch({ executablePath: exe, timeout: 300000, args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--no-sandbox', '--no-proxy-server', '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'] });
  const metrics = {};
  try { Object.assign(metrics, JSON.parse(fs.readFileSync(path.join(OUT, 'metrics.json'), 'utf8'))); } catch (e) { /* first run */ }
  for (const shot of SHOTS) {
    const t0 = Date.now();
    const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
    page.setDefaultTimeout(300000);
    const errors = [];
    page.on('pageerror', e => errors.push('PAGEERROR: ' + String(e.message || e).slice(0, 200)));
    page.on('console', m => { if (m.type() === 'error') errors.push('CONSOLE-ERROR: ' + m.text().slice(0, 200)); });
    try {
      await page.goto('http://127.0.0.1:' + port + '/standalone.html?' + shot.qs, { waitUntil: 'load', timeout: 120000 });
      await page.waitForFunction(() => window.__harnessReady === true, null, { timeout: 180000 });
      for (let f = 0; f < 2; f++) {
        await page.evaluate(() => window.__renderOnce());
        await sleep(800);
      }
      const st = await page.evaluate(() => ({ check: window.__scaleCheck || null, err: window.__harnessError || null,
        brick: (typeof window.BANNON_SCALE_2K !== 'undefined' ? window.BANNON_SCALE_2K.status() : null) }));
      metrics[shot.name] = st;
      const cdp = await page.context().newCDPSession(page);
      const { data } = await cdp.send('Page.captureScreenshot', { format: 'png' });
      fs.writeFileSync(path.join(OUT, shot.name + '.png'), Buffer.from(data, 'base64'));
      console.log('SHOT ' + shot.name + ' (' + ((Date.now()-t0)/1000).toFixed(1) + 's)');
      if (st.check) console.log('  check: ' + JSON.stringify(st.check));
      if (st.err) console.log('  HARNESS ERROR: ' + st.err);
      if (errors.length) console.log('  page issues: ' + errors.slice(0, 5).join(' | '));
    } catch (e) {
      console.log('FAIL ' + shot.name + ': ' + String(e.message || e).slice(0, 300));
      metrics[shot.name] = { error: String(e.message || e).slice(0, 300), consoleErrors: errors.slice(0, 5) };
    } finally {
      await page.close().catch(() => {});
    }
  }
  fs.writeFileSync(path.join(OUT, 'metrics.json'), JSON.stringify(metrics, null, 2));
  await browser.close();
  server.close();
  console.log('DONE — see ' + OUT);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); server.close(); process.exit(1); });
