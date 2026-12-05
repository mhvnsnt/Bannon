// shoot-ps7.cjs — runs the PS-7 beard proof and screenshots it.
//
//   node proof/shoot-ps7.cjs [--batch nash|goatee|layering|roundtrip|albert|all]
//
// Serves the workdir over HTTP, loads proof/ps7-proof.html in headless
// Chromium (playwright-core + the cached chromium build), drives the
// beard cases, asserts the op results + texture-sample deltas, and
// screenshots each case into renders/. Exit 0 = all ops ok and all
// assertions pass.
//
// The brick is re-extracted from the workdir HTML on every run, so the
// proof always tests the current brick bytes.
//
// Cases:
//   nash      — Kevin Nash (Big Cash): before shots, then gray full
//               beard (front + 3/4 + posed). The acceptance case.
//   goatee    — Nash, gray goatee (front).
//   layering  — Nash, gray full beard + face paint: both layers live.
//   roundtrip — Nash, gray full beard: save state, reset, re-apply.
//   albert    — Albert (different head/skin): gray full beard
//               (front + 3/4) — the shared-template transfer proof.
const fs = require('fs');
const path = require('path');
const http = require('http');
const { chromium } = require('playwright-core');

const WORKDIR = path.resolve(__dirname, '..');
const RENDERS = path.join(WORKDIR, 'renders');

const NASH = 'assets/glb/nash_default.glb';
const ALBERT = 'assets/glb/target_albert.glb';
const GRAY = '#8a8378'; // warm gray — the Big Cash beard tint

const MIME = {
  '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.glb': 'model/gltf-binary',
  '.css': 'text/css',
};

function extractBrick() {
  const src = fs.readFileSync(path.join(WORKDIR, 'BANNON_CUSTOMIZE.html'), 'utf8');
  const m = src.match(/<script>([\s\S]*)<\/script>/);
  if (!m) throw new Error('no <script> in BANNON_CUSTOMIZE.html');
  fs.writeFileSync(path.join(WORKDIR, 'proof', 'brick.js'), m[1]);
  console.log('brick extracted: BANNON_CUSTOMIZE.html -> brick.js (' + m[1].length + ' bytes)');
}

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

async function screenshotWithRetry(page, file, attempts = 3) {
  let lastErr;
  for (let i = 0; i < attempts; i++) {
    try {
      await page.screenshot({ path: file, timeout: 180000 });
      return;
    } catch (e) {
      lastErr = e;
      console.log('  screenshot attempt ' + (i + 1) + ' failed (' + String(e.message).split('\n')[0] + '), retrying...');
      await page.waitForTimeout(2000);
    }
  }
  throw lastErr;
}

(async () => {
  const batch = (process.argv.find((a) => a.startsWith('--batch=')) || '--batch=all').split('=')[1];
  extractBrick();
  fs.mkdirSync(RENDERS, { recursive: true });
  const server = await serve();
  const port = server.address().port;
  const url = 'http://127.0.0.1:' + port + '/proof/ps7-proof.html';
  console.log('serving ' + WORKDIR + ' at ' + url + ' (batch ' + batch + ')');

  const browser = await chromium.launch({
    executablePath: findChromium(),
    args: ['--no-sandbox', '--disable-gpu', '--use-gl=swiftshader'],
  });
  const page = await browser.newPage({ viewport: { width: 640, height: 800 } });
  page.on('console', (m) => { if (m.type() === 'error') console.log('[page:error] ' + m.text()); });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));

  const results = [];
  let failures = 0;
  function assert(cond, label, extra) {
    if (cond) console.log('  ASSERT PASS ' + label);
    else {
      console.log('  ASSERT FAIL ' + label + (extra !== undefined ? ' — ' + JSON.stringify(extra) : ''));
      failures++;
    }
  }
  async function shot(cam, file) {
    await page.evaluate((c) => window.ps7Camera(c), cam);
    await page.waitForTimeout(300);
    await screenshotWithRetry(page, path.join(RENDERS, file));
  }
  async function loadTarget(urlPath) {
    const r = await page.evaluate((u) => window.ps7LoadTarget(u), urlPath);
    console.log('target ' + urlPath + ': ' + JSON.stringify(r));
    if (!r.ok) failures++;
    return r;
  }
  async function landmarks(tag) {
    const lm = await page.evaluate(() => window.ps7HeadLandmarks());
    console.log('LANDMARKS ' + tag + ': ' + JSON.stringify(lm));
    assert(lm.ok === true, tag + ': landmarks ok', lm);
    // The shared UV template: chin tip (0.5, 0.997), nose tip (0.5, 0.456).
    assert(lm.chin && Math.abs(lm.chin.u - 0.5) < 0.02 && Math.abs(lm.chin.v - 0.997) < 0.01,
      tag + ': chin tip at (0.5, 0.997)', lm.chin);
    // The nose tip is a rounded cluster, so the max-z vertex varies by
    // head (Punk 0.456, Nash 0.464, Albert 0.469) — ±0.02. The chin is
    // the exact anchor (0.997 on every head); the beard's top edge
    // (mustache v 0.505) sits well below the nose either way.
    assert(lm.nose && Math.abs(lm.nose.u - 0.5) < 0.02 && Math.abs(lm.nose.v - 0.456) < 0.02,
      tag + ': nose tip at (0.5, 0.456)', lm.nose);
    return lm;
  }
  async function beard(style, color, tag, expectCheek) {
    const r = await page.evaluate(([s, c]) => window.ps7Beard(s, c), [style, color]);
    console.log('BEARD ' + tag + ': ok=' + r.ok + ' deltas=' + JSON.stringify(r.deltas) +
      ' beard=' + JSON.stringify(r.beard));
    assert(r.ok === true, tag + ': addBeard ok', r.result);
    assert(r.beard && r.beard.style === style && r.beard.color === color,
      tag + ': getBeard returns the style + color', r.beard);
    assert(r.deltas && r.deltas.chin > 0.10, tag + ': chin changed (beard core landed)', r.deltas);
    // The cheek point (0.30, 0.60) is inside the FULL beard's stubble
    // but outside the goatee/mustache polygons — expect a change only
    // for styles that cover it.
    if (expectCheek === false) {
      assert(r.deltas && r.deltas.cheek < 0.02, tag + ': cheek untouched (style does not cover it)', r.deltas);
    } else {
      assert(r.deltas && r.deltas.cheek > 0.05, tag + ': cheek changed (stubble landed)', r.deltas);
    }
    assert(r.deltas && r.deltas.lip < 0.02, tag + ': lips untouched (exclusion works)', r.deltas);
    assert(r.deltas && r.deltas.forehead < 0.02, tag + ': forehead untouched (control)', r.deltas);
    assert(r.comboVisible === false, tag + ': M_Combinations hidden (texture beard supersedes it)', r.comboVisible);
    return r;
  }

  try {
    await page.goto(url, { waitUntil: 'load', timeout: 60000 });
    await page.waitForFunction(() => window.__ps7 && (window.__ps7.ready || window.__ps7.error),
      null, { timeout: 180000 });
    const boot = await page.evaluate(() => ({ ready: window.__ps7.ready, error: window.__ps7.error,
      log: window.__ps7.log, status: window.__ps7.status }));
    if (!boot.ready) {
      console.error('BOOT FAILED: ' + boot.error + '\nlog: ' + JSON.stringify(boot.log));
      process.exitCode = 2;
      return;
    }
    console.log('brick status: ' + JSON.stringify(boot.status));

    if (batch === 'nash' || batch === 'all') {
      console.log('== nash: Big Cash gray full beard (acceptance case) ==');
      await loadTarget(NASH);
      await landmarks('nash');
      await shot('front', 'ps7-nash-before-front.png');
      await shot('34', 'ps7-nash-before-34.png');
      // Control: the card hidden, no beard yet — the pure-texture
      // before (as-shipped Nash carries the white M_Combinations card
      // over the chin, which hides the texture beard).
      await page.evaluate(() => window.ps7HideMesh('M_Combinations'));
      await shot('front', 'ps7-nash-before-nocard-front.png');
      await beard('full', GRAY, 'nash-full-gray');
      await shot('front', 'ps7-nash-full-gray-front.png');
      await shot('34', 'ps7-nash-full-gray-34.png');
      await page.evaluate(() => window.ps7Pose(true));
      await shot('front', 'ps7-nash-full-gray-posed.png');
      await page.evaluate(() => window.ps7Pose(false));
      // Removal restores the shipped look (card visible again).
      const rem = await page.evaluate(() => window.ps7RemoveBeard());
      console.log('REMOVE nash: ' + JSON.stringify(rem));
      assert(rem.ok === true, 'nash: removeBeard ok', rem.result);
      assert(rem.beard === null, 'nash: beard gone after remove', rem.beard);
      assert(rem.comboVisible === true, 'nash: card restored after remove', rem.comboVisible);
      await shot('front', 'ps7-nash-removed-front.png');
      results.push({ case: 'nash', ok: true });
    }

    if (batch === 'goatee' || batch === 'all') {
      console.log('== goatee: Nash gray goatee ==');
      await loadTarget(NASH);
      await beard('goatee', GRAY, 'nash-goatee-gray', false);
      await shot('front', 'ps7-nash-goatee-gray-front.png');
      results.push({ case: 'goatee', ok: true });
    }

    if (batch === 'layering' || batch === 'all') {
      console.log('== layering: Nash gray full beard + face paint ==');
      await loadTarget(NASH);
      await beard('full', GRAY, 'nash-layering-beard');
      const ly = await page.evaluate(() => window.ps7Layering());
      console.log('LAYERING: ' + JSON.stringify(ly));
      assert(ly.ok === true, 'layering: setFacePaint ok', ly.paint);
      assert(ly.beard && ly.beard.style === 'full', 'layering: beard still present', ly.beard);
      assert(ly.paintState !== null, 'layering: paint state present', ly.paintState);
      assert(ly.layerCount === 2, 'layering: 2 layers on M_Head (beard + paint)', ly.layerCount);
      await shot('front', 'ps7-nash-beard-paint-front.png');
      results.push({ case: 'layering', ok: ly.ok === true });
    }

    if (batch === 'roundtrip' || batch === 'all') {
      console.log('== roundtrip: Nash gray full beard save/reset/re-apply ==');
      await loadTarget(NASH);
      await beard('full', GRAY, 'nash-roundtrip-beard');
      const rt = await page.evaluate(() => window.ps7RoundTrip());
      console.log('ROUNDTRIP: ' + JSON.stringify(rt));
      assert(rt.had === 'full', 'roundtrip: state had the beard', rt);
      assert(rt.goneAfterReset === true, 'roundtrip: reset clears the beard', rt);
      assert(rt.back === 'full' && rt.backColor === GRAY,
        'roundtrip: re-apply brings the beard back', rt);
      assert(rt.comboVisible === false,
        'roundtrip: re-apply hides the card again', rt.comboVisible);
      await shot('front', 'ps7-nash-roundtrip-front.png');
      results.push({ case: 'roundtrip', ok: rt.back === 'full' });
    }

    if (batch === 'albert' || batch === 'all') {
      console.log('== albert: gray full beard on a different head ==');
      await loadTarget(ALBERT);
      await landmarks('albert');
      await shot('front', 'ps7-albert-before-front.png');
      await beard('full', GRAY, 'albert-full-gray');
      await shot('front', 'ps7-albert-full-gray-front.png');
      await shot('34', 'ps7-albert-full-gray-34.png');
      results.push({ case: 'albert', ok: true });
    }

    fs.writeFileSync(path.join(RENDERS, 'ps7-results-' + batch + '.json'),
      JSON.stringify({ batch, failures, results }, null, 1));
    console.log('results: ' + results.map((r) => r.case + '=' + (r.ok ? 'OK' : 'FAIL')).join(' '));
  } finally {
    await browser.close();
    server.close();
  }
  console.log(failures === 0 ? 'PS-7 PROOF PASSED (batch ' + batch + ')' : `PS-7 PROOF FAILED (${failures} failures)`);
  process.exitCode = failures === 0 ? 0 : 1;
})().catch((e) => { console.error('shooter crashed:', e); process.exit(2); });
