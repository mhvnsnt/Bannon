// capture_standalone.cjs — standalone verification for BANNON_CROWD_2K.
// Builds harness/standalone.html from the template + the REAL brick file,
// serves the harness dir, and screenshots before/after with headless Chromium
// (SwiftShader). One fresh page per shot (no reloads — reloads hang under load).
// Output: ../evidence/*.png + ../evidence/metrics.json
const fs = require('fs');
const path = require('path');
const http = require('http');
const DIR = __dirname;
const WORK = path.join(DIR, '..');
const OUT = path.join(WORK, 'evidence');
fs.mkdirSync(OUT, { recursive: true });

// 1. assemble the standalone page with the REAL brick (byte-for-byte)
const template = fs.readFileSync(path.join(DIR, 'standalone_template.html'), 'utf8');
const brick = fs.readFileSync(path.join(WORK, 'brick', 'BANNON_CROWD_2K.html'), 'utf8');
if (!template.includes('<!--BRICK-->')) { console.error('template missing <!--BRICK--> marker'); process.exit(1); }
fs.writeFileSync(path.join(DIR, 'standalone.html'), template.replace('<!--BRICK-->', brick));
console.log('assembled standalone.html with brick (' + brick.length + ' bytes)');

// 2. static server
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.glb': 'model/gltf-binary', '.json': 'application/json' };
const server = http.createServer((req, res) => {
  try {
    const urlPath = decodeURIComponent(req.url.split('?')[0]);
    const file = path.join(DIR, urlPath === '/' ? 'standalone.html' : urlPath);
    if (!file.startsWith(DIR)) { res.writeHead(403); res.end(); return; }
    const data = fs.readFileSync(file);
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    res.end(data);
  } catch (e) { res.writeHead(404); res.end('not found'); }
});

const sleep = (ms) => new Promise(r => setTimeout(r, ms));

const SHOTS = [
  { name: 'before-wide', qs: 'mode=before&cam=wide' },
  { name: 'before-close', qs: 'mode=before&cam=close' },
  { name: 'before-entrance', qs: 'mode=before&cam=entrance' },
  { name: 'after-wide', qs: 'mode=after&quality=high&def=RAW&cam=wide' },
  { name: 'after-close', qs: 'mode=after&quality=high&def=RAW&cam=close' },
  { name: 'after-ringside-cheer', qs: 'mode=after&quality=high&def=RAW&cam=ringside&heat=0.85' },
  { name: 'after-wave', qs: 'mode=after&quality=high&def=RAW&cam=wide&wave=1&heat=0.4' },
  { name: 'after-mania-high', qs: 'mode=after&quality=high&def=WRESTLEMANIA&cam=high' },
  { name: 'after-medium-wide', qs: 'mode=after&quality=medium&def=RAW&cam=wide' },
  { name: 'after-medium-entrance', qs: 'mode=after&quality=medium&def=RAW&cam=entrance' },
  { name: 'after-entrance', qs: 'mode=after&quality=high&def=RAW&cam=entrance' },
  { name: 'after-ramp', qs: 'mode=after&quality=high&def=RAW&cam=ramp' },
  { name: 'after-low-wide', qs: 'mode=after&quality=low&def=RAW&cam=wide' },
];
// BANNON_SHOTS=name1,name2 — run only those shots (resume after a killed run).
const SHOT_FILTER = process.env.BANNON_SHOTS ? new Set(process.env.BANNON_SHOTS.split(',').map(s => s.trim()).filter(Boolean)) : null;
const SHOTS_TO_RUN = SHOT_FILTER ? SHOTS.filter(s => SHOT_FILTER.has(s.name)) : SHOTS;
if (SHOT_FILTER && SHOTS_TO_RUN.length === 0){ console.error('ABORT: BANNON_SHOTS matched no shots'); process.exit(1); }
if (SHOT_FILTER) console.log('shot filter: ' + SHOTS_TO_RUN.map(s => s.name).join(', '));

(async () => {
  await new Promise(r => server.listen(0, '127.0.0.1', r));
  const port = server.address().port;
  console.log('serving harness on 127.0.0.1:' + port);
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
  for (const shot of SHOTS_TO_RUN) {
    const t0 = Date.now();
    const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
    page.setDefaultTimeout(300000); // SwiftShader frames of 2M tris take 10s+ under load
    const errors = [];
    page.on('pageerror', e => errors.push('PAGEERROR: ' + String(e.message || e).slice(0, 200)));
    page.on('console', m => { if (m.type() === 'error' || m.type() === 'warning') errors.push(m.type().toUpperCase() + ': ' + m.text().slice(0, 200)); });
    try {
      await page.goto('http://127.0.0.1:' + port + '/standalone.html?' + shot.qs, { waitUntil: 'load', timeout: 120000 });
      await page.waitForFunction(() => window.__harnessReady === true, null, { timeout: 120000 });
      // bowl must be loaded for after-shots (seats sit on it)
      if (shot.qs.includes('mode=after')) {
        await page.waitForFunction(() => window.__bowlReady === true || window.__bowlReady === 'failed', null, { timeout: 180000 });
      }
      // force 3 fresh frames (heat/wave animate with wall-clock time)
      for (let f = 0; f < 3; f++) {
        await page.evaluate(() => window.__renderOnce());
        await sleep(1000);
      }
      const st = await page.evaluate(() => ({ crowd: (window.__crowdStatus ? window.__crowdStatus() : null), renderer: (window.__rendererInfo ? window.__rendererInfo() : null), bowl: window.__bowlReady, oldFans: window.__oldCrowdFans || null, ramp: (window.__rampCheck ? window.__rampCheck() : null), oldRamp: (window.__oldRampCheck ? window.__oldRampCheck() : null) }));
      metrics[shot.name] = st;
      // persist per shot — a killed run keeps what it shot
      try{
        let m = {};
        try{ m = JSON.parse(fs.readFileSync(path.join(OUT, 'metrics.json'), 'utf8')); }catch(e){}
        m[shot.name] = st;
        fs.writeFileSync(path.join(OUT, 'metrics.json'), JSON.stringify(m, null, 2));
      }catch(e){ console.log('WARN metrics persist failed: ' + e.message); }
      const cdp = await page.context().newCDPSession(page);
      const { data } = await cdp.send('Page.captureScreenshot', { format: 'png' });
      fs.writeFileSync(path.join(OUT, shot.name + '.png'), Buffer.from(data, 'base64'));
      console.log('SHOT ' + shot.name + ' (' + ((Date.now()-t0)/1000).toFixed(1) + 's) fans=' + (st.crowd && st.crowd.fans) + ' calls=' + (st.renderer && st.renderer.calls) + ' tris=' + (st.renderer && st.renderer.triangles) + ' bowl=' + st.bowl + ' rampOn=' + (st.ramp && st.ramp.onRamp) + ' rampTrueZ=' + (st.ramp && st.ramp.onRampTrueZ) + ' rampHigh=' + (st.ramp && st.ramp.onRampHigh) + ' oldRampOn=' + (st.oldRamp && st.oldRamp.onRamp));
      if (errors.length) console.log('  page issues: ' + errors.slice(0, 5).join(' | '));
    } catch (e) {
      console.log('FAIL ' + shot.name + ': ' + String(e.message || e).slice(0, 300));
      metrics[shot.name] = { error: String(e.message || e).slice(0, 300), consoleErrors: errors.slice(0, 5) };
    } finally {
      await page.close().catch(() => {});
    }
  }
  // Merge with any prior metrics (a killed run keeps what it shot).
  const METRICS_PATH = path.join(OUT, 'metrics.json');
  let existingMetrics = {};
  try{ existingMetrics = JSON.parse(fs.readFileSync(METRICS_PATH, 'utf8')); }catch(e){}
  fs.writeFileSync(METRICS_PATH, JSON.stringify(Object.assign(existingMetrics, metrics), null, 2));
  console.log('metrics written (merged with ' + Object.keys(existingMetrics).length + ' prior shot(s))');
  await browser.close();
  server.close();
  console.log('DONE — see ' + OUT);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); server.close(); process.exit(1); });
