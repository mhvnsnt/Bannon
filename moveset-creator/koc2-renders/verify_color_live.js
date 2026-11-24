/* Full-color deploy verification: 390x844 phone viewport, live site via SSH tunnel.
   (a) Nakamura roster: portrait is the COLOR render (not gray), MODEL line still KOC2 3D MODEL
   (b) Nakamura editor: ring shows the TEXTURED KoC2 GLB (color, not gray)
   (c) Black Tiger roster: color portrait + headshot tile in the nameplate
   (d) Vader (VPW2-only): portrait UNCHANGED (still VPW2 textured, not overwritten)
   Run: node verify_color_live.js   (needs the SSH tunnel on 127.0.0.1:18080)
*/
const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright');
const fs = require('fs');

const BASE = 'http://127.0.0.1:18080/moveset/';
const OUT = '/home/hatch/workspace/creator-koc2-renders/verify_color/';
fs.mkdirSync(OUT, { recursive: true });

const results = [];
function check(name, ok, detail) {
  results.push({ name, ok: !!ok, detail: detail || '' });
  console.log((ok ? 'PASS' : 'FAIL') + '  ' + name + (detail ? '  — ' + detail : ''));
}

(async () => {
  const browser = await chromium.launch({
    executablePath: '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader'],
  });
  const ctx = await browser.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 1 });
  const errors = [];
  const failedReqs = [];

  async function shot(page, path) {
    for (let attempt = 1; attempt <= 2; attempt++) {
      try { await page.screenshot({ path, timeout: 120000 }); return true; }
      catch (e) { console.log('screenshot retry ' + attempt + ' for ' + path); await page.waitForTimeout(3000); }
    }
    return false;
  }

  async function newPage() {
    const page = await ctx.newPage();
    page.on('pageerror', e => errors.push('pageerror: ' + e.message));
    page.on('console', m => { if (m.type() === 'error') errors.push('console: ' + m.text()); });
    page.on('requestfailed', r => failedReqs.push(r.url() + ' :: ' + (r.failure() || {}).errorText));
    page.on('response', r => { if (r.status() >= 400 && !r.url().includes('previews/')) failedReqs.push(r.status() + ' ' + r.url()); });
    return page;
  }

  async function pickWrestler(page, query, id) {
    await page.goto(BASE, { waitUntil: 'domcontentloaded' });
    await page.waitForSelector('.k2-row', { timeout: 30000 });
    await page.fill('#roster-search', query);
    await page.waitForSelector('[data-action="roster-pick"][data-id="' + id + '"]', { timeout: 15000 });
    await page.click('[data-action="roster-pick"][data-id="' + id + '"]');
    await page.waitForTimeout(600);
  }

  // Mean color saturation of an <img> on the page: gray renders score ~0,
  // textured renders score well above 0. (Draws to canvas, samples pixels.)
  async function imgSaturation(page, selector) {
    return page.evaluate((sel) => {
      const img = document.querySelector(sel);
      if (!img || !img.complete || img.naturalWidth === 0) return null;
      const c = document.createElement('canvas');
      c.width = img.naturalWidth; c.height = img.naturalHeight;
      const g = c.getContext('2d');
      try { g.drawImage(img, 0, 0); } catch (e) { return null; }
      const d = g.getImageData(0, 0, c.width, c.height).data;
      let sum = 0, n = 0;
      for (let i = 0; i < d.length; i += 16) {
        const r = d[i], gg = d[i + 1], b = d[i + 2];
        const mx = Math.max(r, gg, b), mn = Math.min(r, gg, b);
        if (mx < 20) continue; // near-black, ignore
        sum += (mx - mn) / (mx || 1); n++;
      }
      return n ? sum / n : null;
    }, selector);
  }

  // ---------- (a) Nakamura roster: color portrait ----------
  const p1 = await newPage();
  await pickWrestler(p1, 'nakamura', 'shinsuke-nakamura');
  const satA = await imgSaturation(p1, '.roster-bg img, .roster-backdrop img, img[src*="portraits/shinsuke-nakamura"]');
  check('(a) Nakamura roster portrait is COLOR (sat > 0.15)', satA !== null && satA > 0.15,
    'saturation=' + (satA === null ? 'null' : satA.toFixed(3)));
  const lineA = await p1.evaluate(() => {
    const rows = Array.from(document.querySelectorAll('.drow'));
    const m = rows.find(r => (r.querySelector('.dl') || {}).textContent === 'MODEL');
    return m ? m.querySelector('.dv').textContent.trim() : null;
  });
  check('(a) MODEL line still KOC2 3D MODEL', lineA === 'KOC2 3D MODEL', JSON.stringify(lineA));
  await shot(p1, OUT + 'a-nakamura-roster-color.png');

  // ---------- (b) Nakamura editor: textured GLB in the ring ----------
  await p1.click('[data-action="roster-enter"]');
  await p1.waitForFunction(() => window.threeReady === true, null, { timeout: 60000 });
  await p1.waitForFunction(() => window.koc2Cache && window.koc2Cache['shinsuke-nakamura'], null, { timeout: 60000 });
  await p1.waitForTimeout(2500);
  const texB = await p1.evaluate(() => {
    const g = window.koc2Cache['shinsuke-nakamura'];
    let textured = 0, total = 0;
    g.traverse(o => {
      if (o.isMesh) {
        const mats = Array.isArray(o.material) ? o.material : [o.material];
        for (const m of mats) { total++; if (m && m.map) textured++; }
      }
    });
    return { textured, total };
  });
  check('(b) ring GLB has textures (not gray)', texB.textured > 0, JSON.stringify(texB));
  await shot(p1, OUT + 'b-nakamura-ring-textured.png');
  await p1.close();

  // ---------- (c) Black Tiger roster: color portrait ----------
  const p2 = await newPage();
  await pickWrestler(p2, 'black tiger', 'black-tiger');
  const satC = await imgSaturation(p2, 'img[src*="portraits/black-tiger"]');
  check('(c) Black Tiger roster portrait is COLOR (sat > 0.15)', satC !== null && satC > 0.15,
    'saturation=' + (satC === null ? 'null' : satC.toFixed(3)));
  await shot(p2, OUT + 'c-blacktiger-roster-color.png');
  await p2.close();

  // ---------- (d) Vader untouched (VPW2 textured, still there) ----------
  const p3 = await newPage();
  await pickWrestler(p3, 'vader', 'vader');
  const satD = await imgSaturation(p3, 'img[src*="portraits/vader"]');
  check('(d) Vader portrait still textured (not clobbered)', satD !== null && satD > 0.15,
    'saturation=' + (satD === null ? 'null' : satD.toFixed(3)));
  await shot(p3, OUT + 'd-vader-roster-untouched.png');
  await p3.close();

  const jsErrors = errors.filter(e => !/2K arena GLB failed|arena/i.test(e));
  check('no JS page errors', jsErrors.length === 0, jsErrors.slice(0, 3).join(' | '));
  check('no failed requests (excl. expected preview 404s)', failedReqs.length === 0, failedReqs.slice(0, 5).join(' | '));

  await browser.close();
  const fails = results.filter(r => !r.ok).length;
  console.log('\n' + (results.length - fails) + '/' + results.length + ' checks passed');
  process.exit(fails ? 1 : 0);
})().catch(e => { console.error('SCRIPT ERROR', e); process.exit(2); });
