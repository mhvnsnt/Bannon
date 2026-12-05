// probe_drawer.cjs — verify the run-#5 theory: does the template picker become
// usable BEFORE the creation drawer (#cawBtn/#cawWrap) is built (build() waits
// for DOMContentLoaded)? Logs readyState + templates + hub tile + cawBtn over time.
const URL = process.env.BANNON_URL || 'http://127.0.0.1:8766/BANNON_v150.html';
const sleep = ms => new Promise(r => setTimeout(r, ms));
(async () => {
  const { chromium } = require('playwright-core');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0) / 1000).toFixed(1);
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
  const page = await ctx.newPage();
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  let tplAt = null, btnAt = null;
  for (let i = 0; i < 90; i++) {
    const s = await page.evaluate(() => ({
      rs: document.readyState,
      tpl: !!(window.BANNON_CAW_TEMPLATES && window.BANNON_CAW_TEMPLATES.all().length === 200),
      hub: !!document.getElementById('btnHubCreationSuite'),
      btn: !!document.getElementById('cawBtn'),
      wrap: !!document.getElementById('cawWrap')
    })).catch(() => ({ rs: '?', tpl: false, hub: false, btn: false, wrap: false }));
    if (s.tpl && s.hub && tplAt === null) { tplAt = t(); console.log('[' + tplAt + 's] TEMPLATES+HUB READY rs=' + s.rs + ' cawBtn=' + s.btn + ' cawWrap=' + s.wrap); }
    if (s.btn && btnAt === null) { btnAt = t(); console.log('[' + btnAt + 's] cawBtn APPEARED rs=' + s.rs); }
    if (i % 10 === 0) console.log('[' + t() + 's] rs=' + s.rs + ' tpl=' + s.tpl + ' hub=' + s.hub + ' btn=' + s.btn + ' wrap=' + s.wrap);
    if (tplAt !== null && btnAt !== null) break;
    await sleep(2000);
  }
  console.log('RESULT: templates+hub at ' + tplAt + 's, cawBtn at ' + btnAt + 's, gap=' + ((btnAt - tplAt).toFixed(1)) + 's');
  await browser.close();
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exitCode = 2; });
