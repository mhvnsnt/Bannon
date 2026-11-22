// Headless PSP (PPSSPP via EmulatorJS, threaded) test driver.
// Usage: node psp-test.js [runName] [seconds]
// Measures UNIQUE VISUAL FPS: an in-page rAF sampler hashes the game
// canvas every frame and counts distinct frames per second (60 = full
// speed visually; static screens read 0, which is correct for them).
const puppeteer = require('puppeteer');
const fs = require('fs');

const runName = process.argv[2] || 'psp1';
const totalSec = parseInt(process.argv[3] || '180', 10);
const OUT = '/dev/shm/ps2shots';
fs.mkdirSync(OUT, { recursive: true });

const SAMPLER = `
(function () {
  if (window.__pspfps) return 'already';
  var cv = document.querySelector('#game canvas');
  if (!cv) return 'no-canvas';
  window.__pspfps = { samples: [], running: true };
  var off = document.createElement('canvas'); off.width = 32; off.height = 18;
  var ctx = off.getContext('2d');
  var lastHash = 0, count = 0;
  var lastSec = Math.floor(performance.now() / 1000);
  function hash(d) {
    var h = 0;
    for (var i = 0; i < d.length; i += 4) { h = (h * 31 + d[i] + d[i + 1] * 2 + d[i + 2] * 3) | 0; }
    return h;
  }
  function tick() {
    if (!window.__pspfps.running) return;
    try {
      ctx.drawImage(cv, 0, 0, 32, 18);
      var h = hash(ctx.getImageData(0, 0, 32, 18).data);
      if (h !== lastHash) { count++; lastHash = h; }
    } catch (e) {}
    var sec = Math.floor(performance.now() / 1000);
    if (sec !== lastSec) { window.__pspfps.samples.push(count); count = 0; lastSec = sec; }
    requestAnimationFrame(tick);
  }
  requestAnimationFrame(tick);
  return 'started';
})()`;

(async () => {
  const browser = await puppeteer.launch({
    headless: 'new',
    args: [
      '--no-sandbox',
      '--disable-dev-shm-usage',
      '--use-angle=swiftshader',
      '--enable-unsafe-swiftshader',
      '--autoplay-policy=no-user-gesture-required',
      '--window-size=900,700',
    ],
  });
  const page = await browser.newPage();
  await page.setViewport({ width: 900, height: 700 });
  page.on('console', (m) => { const t = m.text(); if (/error|Error|fail|FPS|ppsspp/i.test(t)) console.log('[page ' + m.type() + '] ' + t.slice(0, 300)); });
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  page.on('requestfailed', (r) => console.log('[reqfail] ' + r.url().slice(0, 120) + ' :: ' + (r.failure() || {}).errorText));

  await page.goto('http://localhost/play-psp-test.html?game=tekken6&autostart=1', { waitUntil: 'domcontentloaded', timeout: 60000 });
  console.log('page loaded, waiting for emulator canvas...');

  const t0 = Date.now();
  const log = [];
  let samplerState = 'pending';
  let lastShot = 0;
  const shotEvery = 15;

  while (Date.now() - t0 < totalSec * 1000) {
    const elapsed = (Date.now() - t0) / 1000;
    if (samplerState === 'pending' || samplerState === 'no-canvas') {
      samplerState = await page.evaluate(SAMPLER).catch(() => 'eval-error');
      if (samplerState === 'started') console.log('--- sampler started at t=' + Math.round(elapsed) + 's');
    }
    if (elapsed - lastShot >= shotEvery) {
      lastShot = elapsed;
      const st = await page.evaluate(() => ({
        emu: !!window.EJS_emulator,
        fps: window.__pspfps ? window.__pspfps.samples.slice(-6) : null,
        status: document.getElementById('status') ? document.getElementById('status').textContent : '',
        canvas: !!document.querySelector('#game canvas'),
      })).catch(() => null);
      if (st) {
        log.push({ t: Math.round(elapsed), ...st });
        console.log('--- t=' + Math.round(elapsed) + 's emu=' + st.emu + ' canvas=' + st.canvas + ' fps=' + JSON.stringify(st.fps) + ' status=' + JSON.stringify(st.status.slice(0, 80)));
      }
      await page.screenshot({ path: OUT + '/' + runName + '-t' + Math.round(elapsed) + 's.png' });
    }
    await new Promise((r) => setTimeout(r, 2000));
  }

  const fps = await page.evaluate(() => (window.__pspfps ? window.__pspfps.samples : [])).catch(() => []);
  // Drop the first 30 samples (boot/loading) for the steady-state average.
  const steady = fps.slice(30);
  const avg = steady.length ? steady.reduce((a, b) => a + b, 0) / steady.length : 0;
  const summary = {
    run: runName, totalSec,
    fpsSamples: fps.length,
    fpsAvgAll: fps.length ? Math.round(fps.reduce((a, b) => a + b, 0) / fps.length * 10) / 10 : 0,
    fpsAvgSteady: Math.round(avg * 10) / 10,
    fpsSteadyPct: Math.round(avg / 60 * 1000) / 10,
    fpsMinSteady: steady.length ? Math.min(...steady) : null,
    fpsMaxSteady: steady.length ? Math.max(...steady) : null,
    rawSamples: fps,
    log,
  };
  fs.writeFileSync(OUT + '/' + runName + '.json', JSON.stringify(summary, null, 2));
  console.log('SUMMARY ' + JSON.stringify(summary, null, 2));
  await browser.close();
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
