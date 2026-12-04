// Input diagnostic 2: navigate KoC2 with CIRCLE (KeyX) as confirm.
// Boots, dismisses the memcard prompt (Up + Circle), then walks menus
// with Circle/Start, screenshotting after every step.
const puppeteer = require('puppeteer');
const fs = require('fs');
const OUT = '/dev/shm/ps2shots';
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

  const shot = async (name) => {
    await page.screenshot({ path: OUT + '/nav2-' + name + '.png' });
    const st = await page.evaluate(() => ({ fps: window.__ps2test.fps.slice(-3), reads: window.__ps2test.discReads, mb: Math.round(window.__ps2test.discBytes / 1048576) }));
    console.log('shot ' + name + ': fps=' + JSON.stringify(st.fps) + ' reads=' + st.reads + ' MB=' + st.mb);
  };
  const press = async (code, ms, waitAfter) => {
    await page.evaluate((c, m) => window.__ps2press(c, m), code, ms || 300);
    await new Promise((r) => setTimeout(r, waitAfter || 4000));
  };

  await shot('0-prompt');
  console.log('A: ArrowUp (select YES)');
  await press('ArrowUp', 300, 3000);
  await shot('A-up');
  console.log('B: KeyX Circle (confirm YES)');
  await press('KeyX', 300, 8000);
  await shot('B-circle');
  console.log('C: Enter Start');
  await press('Enter', 300, 5000);
  await shot('C-start');
  console.log('D: KeyX Circle');
  await press('KeyX', 300, 5000);
  await shot('D-circle1');
  console.log('E: KeyX Circle');
  await press('KeyX', 300, 5000);
  await shot('E-circle2');
  console.log('F: KeyX Circle');
  await press('KeyX', 300, 5000);
  await shot('F-circle3');
  console.log('G: ArrowDown + KeyX');
  await press('ArrowDown', 300, 2000);
  await press('KeyX', 300, 5000);
  await shot('G-down-circle');
  console.log('H: KeyX Circle');
  await press('KeyX', 300, 5000);
  await shot('H-circle4');
  console.log('I: KeyX Circle');
  await press('KeyX', 300, 5000);
  await shot('I-circle5');
  console.log('J: idle 20s (FPS sampling)');
  await new Promise((r) => setTimeout(r, 20000));
  await shot('J-idle');

  const final = await page.evaluate(() => window.__ps2test);
  fs.writeFileSync(OUT + '/input-diag2.json', JSON.stringify({ ps2test: { state: final.state, fps: final.fps, reads: final.discReads, bytes: final.discBytes, errors: final.errors } }, null, 2));
  console.log('DONE state=' + final.state + ' fpsAvg=' + (final.fps.reduce((a, b) => a + b, 0) / final.fps.length).toFixed(1) + ' reads=' + final.discReads);
  await browser.close();
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
