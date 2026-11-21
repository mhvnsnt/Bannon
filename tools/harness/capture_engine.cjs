// capture_engine.cjs — engine test for BANNON_SCALE_2K: loads the REAL BANNON_v150.html
// (from the crowd lane's repo copy, served read-only) with the brick appended in-memory,
// starts a fight, and verifies the ring rescale + brick status + no console errors.
// Baseline (no brick) vs scaled screenshots, ringside cam.
//   node capture_engine.cjs
// Output: ../evidence/engine_*.png + ../evidence/engine_metrics.json
// NOTE: serves the repo copy read-only; the brick-appended HTML lives only in memory.
const fs = require('fs');
const path = require('path');
const http = require('http');
const DIR = __dirname;
const WORK = path.join(DIR, '..');
const OUT = path.join(WORK, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
const REPO = '/home/hatch/workspace/bannon-2k-crowd/repo';
const BRICK = fs.readFileSync(path.join(WORK, 'BANNON_SCALE_2K.html'), 'utf8');
const ENGINE = fs.readFileSync(path.join(REPO, 'BANNON_v150.html'), 'utf8');
if (!ENGINE.includes('</html>')) { console.error('engine file has no </html>'); process.exit(1); }
const ENGINE_SCALED = ENGINE.replace('</html>', BRICK + '\n</html>');
console.log('engine bytes: ' + ENGINE.length + ' scaled bytes: ' + ENGINE_SCALED.length);

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json', '.glb': 'model/gltf-binary', '.png': 'image/png', '.jpg': 'image/jpeg', '.css': 'text/css', '.wasm': 'application/wasm' };
// The crowd lane's checkout has no assets/vendor/ — serve THREE + GLTFLoader
// from the harness lib so the engine boots (CDN fallbacks also work: no
// --no-proxy-server on the launch args, the sandbox proxy handles them).
const VENDOR = {
  '/assets/vendor/three.min.js': path.join(DIR, 'lib', 'three.min.js'),
  '/assets/vendor/GLTFLoader.js': path.join(DIR, 'lib', 'GLTFLoader.js'),
};
const server = http.createServer((req, res) => {
  try {
    const u = new URL(req.url, 'http://x');
    const urlPath = decodeURIComponent(u.pathname);
    if (urlPath === '/BANNON_v150.html') {
      const body = u.searchParams.get('plain') === '1' ? ENGINE : ENGINE_SCALED;
      res.writeHead(200, { 'Content-Type': 'text/html' });
      res.end(body);
      return;
    }
    if (VENDOR[urlPath]) {
      res.writeHead(200, { 'Content-Type': 'text/javascript' });
      res.end(fs.readFileSync(VENDOR[urlPath]));
      return;
    }
    const file = path.join(REPO, urlPath);
    if (!file.startsWith(REPO)) { res.writeHead(403); res.end(); return; }
    const data = fs.readFileSync(file);
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    res.end(data);
  } catch (e) { res.writeHead(404); res.end('not found'); }
});
const sleep = (ms) => new Promise(r => setTimeout(r, ms));
const G = (page, e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));

(async () => {
  await new Promise(r => server.listen(0, '127.0.0.1', r));
  const port = server.address().port;
  console.log('serving on 127.0.0.1:' + port);
  const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright-core');
  const exe = ['/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome', '/opt/meta-chromium/chrome'].find(p => fs.existsSync(p));
  if (!exe) { console.error('no chromium found'); process.exit(1); }
  const browser = await chromium.launch({ executablePath: exe, timeout: 300000, args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'] });
  const metrics = {};
  try { Object.assign(metrics, JSON.parse(fs.readFileSync(path.join(OUT, 'engine_metrics.json'), 'utf8'))); } catch (e) { /* first run */ }
  const VARIANTS = process.env.VARIANT ? [process.env.VARIANT] : ['scaled', 'baseline'];
  for (const variant of VARIANTS) {
    const t0 = Date.now();
    const page = await browser.newPage({ viewport: { width: 1280, height: 720 } });
    page.setDefaultTimeout(300000);
    const errors = [];
    page.on('pageerror', e => errors.push('PAGEERROR: ' + String(e.message || e).slice(0, 200)));
    page.on('console', m => { if (m.type() === 'error') errors.push('CONSOLE-ERROR: ' + m.text().slice(0, 200)); });
    // CDN FALLBACKS HANG THE PARSER: the engine's document.write fallbacks inject
    // parser-blocking <script src> tags for jsdelivr/unpkg/cdnjs/esm.sh/raw-github.
    // Through the sandbox proxy those fetches hang for minutes, so the parser stalls
    // mid-file (diag: readyState 'loading', 50/240 scripts, no bricks) while the
    // game boots from the parsed prefix. Abort them fast — the engine tolerates
    // every one of those libs missing (typeof guards + local fallbacks).
    for (const host of ['cdn.jsdelivr.net', 'unpkg.com', 'cdnjs.cloudflare.com', 'esm.sh', 'raw.githubusercontent.com']) {
      await page.route('**/' + host + '/**', route => route.abort()).catch(() => {});
    }
    try {
      const url = 'http://127.0.0.1:' + port + '/BANNON_v150.html' + (variant === 'baseline' ? '?plain=1' : '');
      await page.goto(url, { waitUntil: 'commit', timeout: 120000 });
      // WAIT FOR THE PARSER, not just gameState: gameState's INITIAL value is
      // 'menu' (line 2424), so a bare menu wait fires minutes before the late
      // bricks parse. The parse is slow here (4.3 MB, huge scripts, 1.5 CPUs)
      // and CDN stalls used to freeze it mid-file entirely. Canary: the last
      // script in the file (this brick when scaled, the crowd brick when plain).
      const canary = variant === 'scaled' ? 'BANNON_SCALE_2K' : 'BANNON_CROWD_2K';
      const end = Date.now() + 600000;
      let parsed = false;
      while (Date.now() < end) {
        const st = await G(page, '({rs: document.readyState, n: document.scripts.length, c: (typeof window.' + canary + ' !== "undefined"), gs: (typeof gameState !== "undefined" ? gameState : null)})');
        if (st && st.c === true && st.gs === 'menu') { parsed = true; break; }
        await sleep(2000);
      }
      console.log('[' + variant + '] parse wait done, parsed=' + parsed + ' (canary ' + canary + ')');
      await sleep(3000);
      const brickHere = await G(page, 'typeof window.BANNON_SCALE_2K');
      const boot = await G(page, 'window.__BOOTCHECK || null');
      const parse = await G(page, '({readyState: document.readyState, scripts: document.scripts.length, crowd: typeof window.BANNON_CROWD_2K, arena: typeof window.BANNON_ARENA_2K})');
      console.log('[' + variant + '] brick present: ' + brickHere + ' gameState: ' + await G(page, 'typeof gameState!=="undefined"?gameState:null') + ' boot: ' + JSON.stringify(boot) + ' parse: ' + JSON.stringify(parse));
      await page.evaluate(() => { window.MATCH_SETUP = { p1Name: 'STICK_UP', p2Name: 'GOLEM', p1Control: 'YOU', p2Control: 'YOU' }; new Function('return startFight')()(); });
      for (let i = 0; i < 40; i++) {
        const b = await G(page, '(function(){ var P = window.BANNON_PHASE; if (!P) return true; if (!P.officialMatch()) P.ringBell(); return P.officialMatch(); })()');
        if (b === true) break;
        await sleep(500);
      }
      await sleep(4000); // let the scale brick's 500ms sweep run + ring rescale apply
      await page.evaluate(() => {
        const st = document.createElement('style'); st.id = '__scalecap';
        st.textContent = 'body > *:not(#gameCanvas):not(canvas){visibility:hidden !important}';
        document.head.appendChild(st);
        const R = new Function('return renderer')();
        const o = R.render.bind(R);
        R.render = function(s, c){ const v = window.__CAM; if (v && c && c.isPerspectiveCamera){ c.position.set(v[0], v[1], v[2]); c.lookAt(v[3], v[4], v[5]); c.updateMatrixWorld(true); } return o(s, c); };
      });
      const status = await G(page, 'window.BANNON_SCALE_2K ? window.BANNON_SCALE_2K.status() : null');
      const ring = await G(page, '({halfX:(function(){try{return new Function("return ARENA_HALF")();}catch(e){return null;}})(), halfZ:(function(){try{return new Function("return ARENA_HALF_Z")();}catch(e){return null;}})(), ringRX: window.__ringRX, ringRZ: window.__ringRZ, ropes: (window.__ringRopes||[]).map(function(r){return {ry:+r.ry.toFixed(2), ext:+r.ext.toFixed(2), run:r.run};}), ref: (window.BANNON_REF && window.BANNON_REF.state && window.BANNON_REF.state.g) ? +window.BANNON_REF.state.g.scale.x.toFixed(4) : null})');
      metrics[variant] = { status, ring, consoleErrors: errors.slice(0, 8) };
      console.log('[' + variant + '] status: ' + JSON.stringify(status));
      console.log('[' + variant + '] ring: ' + JSON.stringify(ring));
      await page.evaluate(c => { window.__CAM = c; }, [6.5, 3.2, 6.5, 0, 0.4, 0]);
      await sleep(1800);
      const cdp = await page.context().newCDPSession(page);
      const { data } = await cdp.send('Page.captureScreenshot', { format: 'png' });
      fs.writeFileSync(path.join(OUT, 'engine_' + variant + '_ringside.png'), Buffer.from(data, 'base64'));
      console.log('SHOT engine_' + variant + '_ringside (' + ((Date.now()-t0)/1000).toFixed(1) + 's)');
      if (errors.length) console.log('  page issues: ' + errors.slice(0, 5).join(' | '));
    } catch (e) {
      console.log('FAIL ' + variant + ': ' + String(e.message || e).slice(0, 300));
      metrics[variant] = { error: String(e.message || e).slice(0, 300), consoleErrors: errors.slice(0, 5) };
    } finally {
      await page.close().catch(() => {});
    }
  }
  fs.writeFileSync(path.join(OUT, 'engine_metrics.json'), JSON.stringify(metrics, null, 2));
  await browser.close();
  server.close();
  console.log('DONE — see ' + OUT);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); server.close(); process.exit(1); });
