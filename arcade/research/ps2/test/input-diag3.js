// Input diagnostic 3: drive KoC2 INTO A MATCH and measure in-match FPS.
// Path (proven by nav2): memcard prompt -> Up + Circle, then Start/Circle
// through title -> Mode Select -> Exhibition -> Singles -> character picks
// -> match. Screenshots after every step; 60s of FPS sampling in the match.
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
    await page.screenshot({ path: OUT + '/nav3-' + name + '.png' });
    const st = await page.evaluate(() => ({ fps: window.__ps2test.fps.slice(-3), reads: window.__ps2test.discReads, mb: Math.round(window.__ps2test.discBytes / 1048576) }));
    console.log('shot ' + name + ': fps=' + JSON.stringify(st.fps) + ' reads=' + st.reads + ' MB=' + st.mb);
  };
  const press = async (code, ms, waitAfter) => {
    await page.evaluate((c, m) => window.__ps2press(c, m), code, ms || 300);
    await new Promise((r) => setTimeout(r, waitAfter || 5000));
  };

  await shot('0-prompt');
  await press('ArrowUp', 300, 3000);
  await shot('1-up');
  await press('KeyX', 300, 8000);
  await shot('2-prompt-gone');
  await press('Enter', 300, 5000);
  await shot('3-start1');
  await press('KeyX', 300, 5000);
  await shot('4-circle1');
  await press('KeyX', 300, 5000);
  await shot('5-circle2');
  await press('Enter', 300, 5000);
  await shot('6-start2');
  await press('KeyX', 300, 5000);
  await shot('7-circle3');
  await press('KeyX', 300, 5000);
  await shot('8-circle4');
  await press('KeyX', 300, 8000);
  await shot('9-circle5');
  await press('KeyX', 300, 8000);
  await shot('10-circle6');
  await press('KeyX', 300, 10000);
  await shot('11-circle7');
  await press('KeyX', 300, 10000);
  await shot('12-circle8');
  console.log('MATCH WINDOW: idle 60s for FPS sampling');
  const fpsBefore = await page.evaluate(() => window.__ps2test.fps.length);
  await new Promise((r) => setTimeout(r, 30000));
  await shot('13-match-30s');
  await new Promise((r) => setTimeout(r, 30000));
  await shot('14-match-60s');

  const final = await page.evaluate(() => window.__ps2test);
  const matchFps = final.fps.slice(fpsBefore);
  const mAvg = matchFps.length ? matchFps.reduce((a, b) => a + b, 0) / matchFps.length : 0;
  const summary = {
    state: final.state,
    fpsAllAvg: Math.round(final.fps.reduce((a, b) => a + b, 0) / final.fps.length * 10) / 10,
    matchFpsSamples: matchFps.length,
    matchFpsAvg: Math.round(mAvg * 10) / 10,
    matchFpsPct: Math.round(mAvg / 60 * 1000) / 10,
    matchFpsMin: matchFps.length ? Math.min(...matchFps) : null,
    matchFpsMax: matchFps.length ? Math.max(...matchFps) : null,
    matchFpsRaw: matchFps,
    discReads: final.discReads,
    discMB: Math.round(final.discBytes / 1048576),
    errors: final.errors,
  };
  fs.writeFileSync(OUT + '/input-diag3.json', JSON.stringify(summary, null, 2));
  console.log('DONE ' + JSON.stringify(summary));
  await browser.close();
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
