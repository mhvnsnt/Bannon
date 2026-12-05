// diag_cdp.cjs — lane i4i diagnostic: is the run-3 evaluate hang evaluate-specific or CDP-wide?
// Loads the same probe page, then every 10s tries (1) a trivial evaluate and (2) a screenshot,
// logging which succeeds. Bounded: 8 min max, then exits.
const fs = require('fs');
const path = require('path');
const URL = process.env.BANNON_URL || 'http://127.0.0.1:8126/desk/BANNON_v150.html';
const OUT = path.join(__dirname, 'evidence-i4i3');
fs.mkdirSync(OUT, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

(async () => {
  const { chromium } = require('playwright-core');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const say = (m) => console.log('[' + t() + 's] ' + m);
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true });
  const page = await ctx.newPage();
  page.on('pageerror', e => say('PAGEERROR: ' + String(e && e.message || e)));
  page.on('crash', () => say('PAGE CRASHED'));
  page.on('dialog', async d => { say('DIALOG: ' + d.type() + ' ' + d.message()); await d.dismiss(); });
  page.on('load', () => say('LOAD event'));
  const race = (p, ms, label) => Promise.race([
    p.then(v => ({ ok: true, v })).catch(e => ({ ok: false, err: String(e && e.message || e).slice(0, 200) })),
    sleep(ms).then(() => ({ ok: false, timeout: true }))
  ]);
  say('goto ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  for (let i = 0; i < 48; i++){
    const evR = await race(page.evaluate(() => ({
      t: Date.now(), ready: document.readyState,
      boot: !!document.getElementById('bootScreen'),
      phase: (document.getElementById('bootPhase') || {}).textContent || null,
      sf: typeof window.startFight === 'function',
      desk: typeof window.BANNON_DESK !== 'undefined'
    })), 20000, 'eval');
    say('i=' + i + ' EVAL ' + JSON.stringify(evR.ok ? evR.v : evR));
    const shotR = await race(page.screenshot({ path: path.join(OUT, 'diag_' + String(i).padStart(2, '0') + '.png') }), 20000, 'shot');
    say('i=' + i + ' SHOT ' + JSON.stringify(shotR.ok ? 'ok' : shotR));
    await sleep(10000);
  }
  say('DIAG DONE');
  await browser.close();
  process.exit(0);
})();
