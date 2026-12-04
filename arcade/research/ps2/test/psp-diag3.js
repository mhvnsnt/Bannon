// PSP diagnostic 3: confirm whether the core is dead.
// Calls gameManager.functions.getFrameNum() twice 10s apart and
// captures full pageerror stacks.
const puppeteer = require('puppeteer');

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
  const errs = [];
  page.on('pageerror', (e) => errs.push((e.stack || e.message).slice(0, 800)));
  page.on('console', (m) => { if (m.type() === 'error') errs.push('[console.error] ' + m.text().slice(0, 300)); });

  await page.goto('http://localhost/play-psp-test.html?game=tekken6&autostart=1', { waitUntil: 'domcontentloaded', timeout: 60000 });
  console.log('loaded, waiting 30s...');
  await new Promise((r) => setTimeout(r, 30000));
  const f1 = await page.evaluate(() => {
    try { return window.EJS_emulator.gameManager.functions.getFrameNum(); }
    catch (e) { return 'ERR:' + e.message; }
  }).catch((e) => 'EVALERR:' + e.message);
  console.log('frameNum t=30s: ' + f1);
  await new Promise((r) => setTimeout(r, 10000));
  const f2 = await page.evaluate(() => {
    try { return window.EJS_emulator.gameManager.functions.getFrameNum(); }
    catch (e) { return 'ERR:' + e.message; }
  }).catch((e) => 'EVALERR:' + e.message);
  console.log('frameNum t=40s: ' + f2);
  console.log('=== ERRORS (' + errs.length + ') ===');
  errs.forEach((e) => console.log(e));
  await browser.close();
  console.log('DONE');
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
