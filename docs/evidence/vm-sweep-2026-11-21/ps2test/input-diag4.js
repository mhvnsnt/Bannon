// Input diagnostic 4: finish the drive into a MATCH and measure in-match FPS.
// Replicates nav3's proven path to the corner popup, then confirms through
// it, picks wrestlers at character select, and samples 90s of match FPS.
// (Start presses included in the match window to skip entrances if any.)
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
    await page.screenshot({ path: OUT + '/nav4-' + name + '.png' });
    const st = await page.evaluate(() => ({ fps: window.__ps2test.fps.slice(-3), reads: window.__ps2test.discReads, mb: Math.round(window.__ps2test.discBytes / 1048576) }));
    console.log('shot ' + name + ': fps=' + JSON.stringify(st.fps) + ' reads=' + st.reads + ' MB=' + st.mb);
  };
  const press = async (code, ms, waitAfter) => {
    await page.evaluate((c, m) => window.__ps2press(c, m), code, ms || 300);
    await new Promise((r) => setTimeout(r, waitAfter || 5000));
  };

  // Proven nav3 path to the corner popup.
  await press('ArrowUp', 300, 3000);
  await press('KeyX', 300, 8000);
  await press('Enter', 300, 5000);
  await press('KeyX', 300, 5000);
  await press('KeyX', 300, 5000);
  await press('Enter', 300, 5000);
  await press('KeyX', 300, 5000);
  await press('KeyX', 300, 5000);
  await press('KeyX', 300, 8000);
  await press('KeyX', 300, 8000);
  await shot('10-submenu');
  await press('KeyX', 300, 10000);
  await shot('11-popup');
  await press('KeyX', 300, 10000);
  await shot('12-popup2');
  // Past the popup: confirm corner, pick wrestlers.
  console.log('Confirming corner + picking wrestlers...');
  await press('KeyX', 300, 15000);
  await shot('13-corner-done');
  await press('KeyX', 300, 10000);
  await shot('14-pick1');
  await press('KeyX', 300, 10000);
  await shot('15-pick2');
  await press('KeyX', 300, 15000);
  await shot('16-pick3');
  await press('Enter', 300, 10000);
  await shot('17-start');
  await press('KeyX', 300, 15000);
  await shot('18-after');
  console.log('MATCH WINDOW: 90s FPS sampling (Start pressed twice to skip entrances)');
  const fpsBefore = await page.evaluate(() => window.__ps2test.fps.length);
  await press('Enter', 300, 1000);
  await new Promise((r) => setTimeout(r, 29000));
  await shot('19-match-30s');
  await press('Enter', 300, 1000);
  await new Promise((r) => setTimeout(r, 29000));
  await shot('20-match-60s');
  await new Promise((r) => setTimeout(r, 30000));
  await shot('21-match-90s');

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
  fs.writeFileSync(OUT + '/input-diag4.json', JSON.stringify(summary, null, 2));
  console.log('DONE ' + JSON.stringify(summary));
  await browser.close();
})().catch((e) => { console.error('FATAL ' + e.stack); process.exit(1); });
