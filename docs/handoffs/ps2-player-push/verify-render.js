// verify-render.js — verify the Render HTTPS PS2 player in a real browser.
// Adapted from the Phase 5 script (~/workspace/koc2-disk-decision/phase5-verify.js):
// same harness, but the base URL comes from argv instead of localhost.
// Run ON the Oracle VM (Puppeteer + Chrome already at /home/ubuntu/ps2test):
//   NODE_PATH=/home/ubuntu/ps2test/node_modules node verify-render.js https://<site>.onrender.com/play-ps2.html
// Outputs (all under /dev/shm/ps2render — the VM root disk is near-full):
//   <game>-title.png  title screenshots, <game>-t30.png, render-results.json
// Success = both games reach state 'running' with no SAB gate, title visible,
// discReads > 0, errors empty. Also records crossOriginIsolated + the page's
// COOP/COEP response headers (the SAB gate depends on them).
const puppeteer = require('puppeteer');
const fs = require('fs');

const BASE = process.argv[2];
if (!BASE || !BASE.startsWith('https://')) {
  console.error('usage: node verify-render.js https://<site>.onrender.com/play-ps2.html');
  process.exit(2);
}
const OUT = '/dev/shm/ps2render';
fs.mkdirSync(OUT, { recursive: true });
fs.mkdirSync(OUT + '/tmp', { recursive: true });

const GAMES = ['koc2', 'koc2hybrid'];
const BOOT_TIMEOUT_MS = 240000;
const POLL_MS = 5000;
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function testGame(browser, gameId) {
  const page = await browser.newPage();
  await page.setViewport({ width: 800, height: 760 });
  const net = { manifest: [], pieces206: 0, piecesOther: [], headers: {} };
  page.on('response', (res) => {
    const u = res.url();
    if (u === BASE || u.startsWith(BASE + '?')) {
      const h = res.headers();
      net.headers = { coop: h['cross-origin-opener-policy'] || null, coep: h['cross-origin-embedder-policy'] || null, status: res.status() };
    }
    if (u.includes('raw.githubusercontent.com')) {
      const s = res.status();
      if (u.includes('.manifest.json')) net.manifest.push(s);
      else if (u.includes('.part')) { if (s === 206) net.pieces206++; else net.piecesOther.push(s + ' ' + u.slice(-60)); }
    }
  });
  page.on('pageerror', (e) => console.log(`[${gameId} pageerror] ${e.message}`));

  const url = `${BASE}?game=${gameId}&autotest=1`;
  console.log(`[${gameId}] goto ${url}`);
  await page.goto(url, { waitUntil: 'domcontentloaded', timeout: 60000 });
  const iso = await page.evaluate(() => ({ sab: typeof SharedArrayBuffer !== 'undefined', isolated: !!window.crossOriginIsolated })).catch(() => ({ sab: null, isolated: null }));
  console.log(`[${gameId}] SAB=${iso.sab} crossOriginIsolated=${iso.isolated}`);

  let state = 'init';
  const t0 = Date.now();
  while (Date.now() - t0 < BOOT_TIMEOUT_MS) {
    const t = await page.evaluate(() => window.__ps2test).catch(() => null);
    if (t) {
      if (t.state !== state) {
        state = t.state;
        console.log(`[${gameId}] state=${state} at ${((Date.now() - t0) / 1000).toFixed(0)}s reads=${t.discReads} bytes=${t.discBytes}`);
      }
      if (state === 'running' || state === 'error' || state === 'no-sab') break;
    }
    await sleep(POLL_MS);
  }

  const result = { game: gameId, state, bootSecs: Math.round((Date.now() - t0) / 1000), sab: iso.sab, isolated: iso.isolated, headers: net.headers };
  const dump = async (tag) => {
    const t = await page.evaluate(() => window.__ps2test).catch(() => null);
    if (t) { result.ps2test = t; }
    await page.screenshot({ path: `${OUT}/${gameId}-${tag}.png` });
    return t;
  };

  if (state === 'running') {
    await sleep(10000); await dump('t10');
    await sleep(20000); await dump('title');
    await sleep(30000);
    const t = await dump('t60');
    result.net = net;
    if (t) {
      const fps = t.fps || [];
      result.fpsCount = fps.length;
      result.fpsLast = fps.slice(-5);
      result.fpsAvg = fps.length ? +(fps.reduce((a, b) => a + b, 0) / fps.length).toFixed(1) : null;
      result.discReads = t.discReads;
      result.discBytes = t.discBytes;
      result.errors = t.errors;
    }
    console.log(`[${gameId}] RUNNING fps=${result.fpsCount} avg=${result.fpsAvg} reads=${result.discReads} bytes=${result.discBytes} errors=${JSON.stringify(result.errors)} net206pieces=${net.pieces206} manifest=${JSON.stringify(net.manifest)}`);
  } else {
    await dump('fail');
    result.net = net;
    const t = result.ps2test;
    if (t) { result.errors = t.errors; result.discReads = t.discReads; result.discBytes = t.discBytes; }
    console.log(`[${gameId}] FAILED state=${state} errors=${JSON.stringify(result.errors)}`);
  }
  await page.close();
  return result;
}

(async () => {
  const browser = await puppeteer.launch({
    headless: 'new',
    userDataDir: OUT + '/profile',
    args: [
      '--no-sandbox',
      '--disable-dev-shm-usage',
      '--use-angle=swiftshader',
      '--enable-unsafe-swiftshader',
      '--autoplay-policy=no-user-gesture-required',
      '--window-size=800,760',
      '--no-first-run',
      '--disable-default-apps',
      '--crash-dumps-dir=' + OUT,
    ],
  });
  const results = [];
  for (const g of GAMES) {
    try { results.push(await testGame(browser, g)); }
    catch (e) { console.error(`[${g}] FATAL ${e.stack}`); results.push({ game: g, state: 'harness-error', error: String(e) }); }
  }
  fs.writeFileSync(OUT + '/render-results.json', JSON.stringify(results, null, 2));
  await browser.close();
  console.log('DONE');
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
