// Input diagnostic: does the game respond to (a) synthetic KeyboardEvents
// dispatched to the canvas (the touch pad's mechanism) vs (b) trusted CDP
// key events (page.keyboard)? Boots KoC2, waits for the memcard prompt,
// then tries each and screenshots after each step.
const puppeteer = require('puppeteer');
const fs = require('fs');
const OUT = '/home/ubuntu/ps2test';
fs.mkdirSync(OUT, { recursive: true });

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
  page.on('pageerror', (e) => console.log('[pageerror] ' + e.message));

  await page.goto('http://localhost/play-ps2.html?game=koc2&autotest=1&debug=1', { waitUntil: 'domcontentloaded', timeout: 60000 });
  console.log('loaded, waiting 45s for the memcard prompt...');
  await new Promise((r) => setTimeout(r, 45000));

  // Install a plain DOM recorder on the canvas.
  await page.evaluate(() => {
    window.__keylog = [];
    const c = document.getElementById('outputCanvas');
    c.addEventListener('keydown', (e) => window.__keylog.push('down:' + e.code + ':trusted=' + e.isTrusted));
    c.addEventListener('keyup', (e) => window.__keylog.push('up:' + e.code + ':trusted=' + e.isTrusted));
    window.__activeEl = () => (document.activeElement ? document.activeElement.id || document.activeElement.tagName : 'none');
  });
  const shot = async (name) => { await page.screenshot({ path: OUT + '/input-' + name + '.png' }); };
  const keylog = async () => await page.evaluate(() => ({ log: window.__keylog, active: window.__activeEl() }));

  await shot('0-prompt');
  console.log('baseline: ' + JSON.stringify(await keylog()));

  // Step 1: synthetic ArrowUp via the page's own hook (touch-pad mechanism).
  console.log('STEP 1: synthetic __ps2press ArrowUp (300ms)');
  await page.evaluate(() => window.__ps2press('ArrowUp', 300));
  await new Promise((r) => setTimeout(r, 3000));
  console.log('after synthetic: ' + JSON.stringify(await keylog()));
  await shot('1-after-synthetic-up');

  // Step 2: synthetic KeyZ (Cross) via the hook.
  console.log('STEP 2: synthetic __ps2press KeyZ (300ms)');
  await page.evaluate(() => window.__ps2press('KeyZ', 300));
  await new Promise((r) => setTimeout(r, 3000));
  console.log('after synthetic Z: ' + JSON.stringify(await keylog()));
  await shot('2-after-synthetic-z');

  // Step 3: trusted CDP key — focus the canvas first, then press ArrowUp.
  console.log('STEP 3: click canvas to focus, then trusted CDP ArrowUp');
  await page.click('#outputCanvas');
  await new Promise((r) => setTimeout(r, 500));
  await page.keyboard.press('ArrowUp');
  await new Promise((r) => setTimeout(r, 3000));
  console.log('after trusted up: ' + JSON.stringify(await keylog()));
  await shot('3-after-trusted-up');

  // Step 4: trusted CDP KeyZ (Cross).
  console.log('STEP 4: trusted CDP KeyZ');
  await page.keyboard.press('KeyZ');
  await new Promise((r) => setTimeout(r, 3000));
  console.log('after trusted Z: ' + JSON.stringify(await keylog()));
  await shot('4-after-trusted-z');

  // Step 5: trusted CDP KeyX (Circle — Japanese confirm button).
  console.log('STEP 5: trusted CDP KeyX (Circle = JP confirm)');
  await page.keyboard.press('KeyX');
  await new Promise((r) => setTimeout(r, 3000));
  console.log('after trusted X: ' + JSON.stringify(await keylog()));
  await shot('5-after-trusted-x');

  const final = await page.evaluate(() => window.__ps2test);
  console.log('ps2test state=' + final.state + ' fps-last=' + JSON.stringify(final.fps.slice(-3)) + ' reads=' + final.discReads);
  fs.writeFileSync(OUT + '/input-diag.json', JSON.stringify({ keylog: await keylog(), ps2test: final }, null, 2));
  await browser.close();
  console.log('DONE');
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
