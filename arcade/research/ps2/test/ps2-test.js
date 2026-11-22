// Headless Play! / KoC2 test driver (runs on the Oracle VM).
// Usage: node ps2-test.js [runName] [seconds] [keyScript]
//   runName: prefix for screenshots/json (default run1)
//   seconds: total run time (default 150)
//   keyScript: JSON file with [{t: <seconds>, code: 'KeyZ', ms: 150}, ...]
//              keys are pressed via the page's __ps2press hook.
const puppeteer = require('puppeteer');
const fs = require('fs');

const runName = process.argv[2] || 'run1';
const totalSec = parseInt(process.argv[3] || '150', 10);
const keyFile = process.argv[4];
const OUT = '/home/ubuntu/ps2test';
fs.mkdirSync(OUT, { recursive: true });

let keyScript = [];
if (keyFile && fs.existsSync(keyFile)) {
  keyScript = JSON.parse(fs.readFileSync(keyFile, 'utf8'));
  console.log('key script: ' + keyScript.length + ' presses');
}

(async () => {
  const browser = await puppeteer.launch({
    headless: 'new',
    args: [
      '--no-sandbox',
      '--disable-dev-shm-usage',
      '--use-angle=swiftshader',
      '--enable-unsafe-swiftshader',
      '--autoplay-policy=no-user-gesture-required',
      '--window-size=800,760',
    ],
  });
  const page = await browser.newPage();
  await page.setViewport({ width: 800, height: 760 });
  page.on('console', (m) => console.log('[page ' + m.type() + '] ' + m.text().slice(0, 400)));
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));
  page.on('requestfailed', (r) => console.log('[reqfail] ' + r.url().slice(0, 120) + ' :: ' + (r.failure() || {}).errorText));

  await page.goto('http://localhost/play-ps2.html?game=koc2&autotest=1&debug=1', { waitUntil: 'domcontentloaded', timeout: 60000 });
  console.log('page loaded, autotest booting');

  const t0 = Date.now();
  const log = [];
  let keyIdx = 0;
  let lastShot = 0;
  const shotEvery = 15; // seconds between screenshots

  while (Date.now() - t0 < totalSec * 1000) {
    const elapsed = (Date.now() - t0) / 1000;
    // Fire due key presses.
    while (keyIdx < keyScript.length && keyScript[keyIdx].t <= elapsed) {
      const k = keyScript[keyIdx];
      await page.evaluate((code, ms) => window.__ps2press(code, ms), k.code, k.ms || 150);
      console.log('--- key t=' + elapsed.toFixed(0) + 's: ' + k.code);
      keyIdx++;
    }
    if (elapsed - lastShot >= shotEvery) {
      lastShot = elapsed;
      const st = await page.evaluate(() => window.__ps2test).catch(() => null);
      if (st) {
        log.push({ t: Math.round(elapsed), state: st.state, fps: st.fps.slice(-6), errors: st.errors.slice(-3), discReads: st.discReads, discBytes: st.discBytes });
        console.log('--- t=' + Math.round(elapsed) + 's state=' + st.state + ' fps=' + JSON.stringify(st.fps.slice(-6)) + ' reads=' + st.discReads + ' bytes=' + st.discBytes + ' errors=' + JSON.stringify(st.errors.slice(-2)));
      }
      await page.screenshot({ path: OUT + '/' + runName + '-t' + Math.round(elapsed) + 's.png' });
    }
    await new Promise((r) => setTimeout(r, 1000));
  }

  const final = await page.evaluate(() => window.__ps2test).catch(() => null);
  const fps = final ? final.fps : [];
  const avg = fps.length ? (fps.reduce((a, b) => a + b, 0) / fps.length) : 0;
  const summary = {
    run: runName,
    totalSec,
    state: final ? final.state : 'no-state',
    fpsSamples: fps.length,
    fpsAvg: Math.round(avg * 10) / 10,
    fpsAvgPct: Math.round(avg / 60 * 1000) / 10,
    fpsMin: fps.length ? Math.min(...fps) : null,
    fpsMax: fps.length ? Math.max(...fps) : null,
    discReads: final ? final.discReads : null,
    discBytes: final ? final.discBytes : null,
    errors: final ? final.errors : ['no-state'],
    log,
  };
  fs.writeFileSync(OUT + '/' + runName + '.json', JSON.stringify(summary, null, 2));
  console.log('SUMMARY ' + JSON.stringify(summary, null, 2));
  await browser.close();
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
