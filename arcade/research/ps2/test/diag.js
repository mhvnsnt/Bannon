// Diagnostic: what is Play! hanging on? Loads the page, waits, dumps
// testlog, __ps2test, console lines, resource timings, WebGL2/SAB checks.
const puppeteer = require('puppeteer');
const fs = require('fs');
const OUT = '/home/ubuntu/ps2test';

(async () => {
  const browser = await puppeteer.launch({
    headless: 'new',
    args: [
      '--no-sandbox',
      '--disable-dev-shm-usage',
      '--use-angle=swiftshader',
      '--enable-unsafe-swiftshader',
      '--autoplay-policy=no-user-gesture-required',
      '--window-size=800,1200',
    ],
  });
  const page = await browser.newPage();
  await page.setViewport({ width: 800, height: 1200 });
  const consoleLines = [];
  page.on('console', (m) => consoleLines.push('[' + m.type() + '] ' + m.text()));
  page.on('pageerror', (e) => consoleLines.push('[pageerror] ' + e.message));
  page.on('requestfailed', (r) => consoleLines.push('[reqfail] ' + r.url() + ' :: ' + (r.failure() || {}).errorText));
  page.on('workercreated', (w) => consoleLines.push('[worker created] ' + w.url()));
  page.on('workerdestroyed', (w) => consoleLines.push('[worker destroyed] ' + w.url()));

  await page.goto('http://localhost/play-ps2.html?game=koc2&autotest=1&debug=1', { waitUntil: 'domcontentloaded', timeout: 60000 });
  console.log('loaded, waiting 30s...');
  await new Promise((r) => setTimeout(r, 30000));

  const dump = await page.evaluate(() => {
    const res = performance.getEntriesByType('resource').map((e) => ({
      name: e.name.replace('http://localhost', ''),
      dur: Math.round(e.duration),
      size: e.transferSize,
      start: Math.round(e.startTime),
    }));
    let webgl2 = null;
    try { webgl2 = !!document.createElement('canvas').getContext('webgl2'); } catch (e) { webgl2 = 'err:' + e.message; }
    return {
      testlog: document.getElementById('testlog').textContent,
      ps2test: window.__ps2test,
      sab: typeof SharedArrayBuffer !== 'undefined',
      isolated: window.crossOriginIsolated,
      webgl2,
      cores: navigator.hardwareConcurrency,
      playGlobal: typeof window.Play,
      resources: res,
      statusText: document.getElementById('status').textContent,
    };
  });
  console.log('=== DUMP ===');
  console.log(JSON.stringify(dump, null, 2));
  console.log('=== CONSOLE (' + consoleLines.length + ' lines) ===');
  consoleLines.slice(-80).forEach((l) => console.log(l.slice(0, 500)));
  fs.writeFileSync(OUT + '/diag.json', JSON.stringify({ dump, consoleLines }, null, 2));
  await page.screenshot({ path: OUT + '/diag-full.png', fullPage: true });
  await browser.close();
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
