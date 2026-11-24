/* Part B live verification: 390x844 phone viewport against the live site.
   (a) roster MODEL line flipped for a KoC2 wrestler
   (b) KoC2 3D model in the ring on the edit view
   (c) VPW2-only wrestler: Bannon fallback + honest MODEL line
   (d) preview path: real tap -> pending chip (no clips exist yet) + stubbed-clip
       swap test proving begin()/stopPreview() swap Bannon in/out
   Run: node verify_live.js   (from anywhere; playwright required by abs path)
*/
const { chromium } = require('/home/hatch/workspace/.pw-tmp/node_modules/playwright');
const fs = require('fs');

const BASE = 'http://127.0.0.1:18080/moveset/'; // SSH tunnel -> Oracle VM :80 (avoids egress-proxy + HTTPS-upgrade issues)
const OUT = '/home/hatch/workspace/creator-koc2-renders/part-b/verify/';
fs.mkdirSync(OUT, { recursive: true });

const results = [];
function check(name, ok, detail) {
  results.push({ name, ok: !!ok, detail: detail || '' });
  console.log((ok ? 'PASS' : 'FAIL') + '  ' + name + (detail ? '  — ' + detail : ''));
}

(async () => {
  // Localhost via the SSH tunnel: direct connection, no proxy needed.
  const browser = await chromium.launch({
    executablePath: '/home/hatch/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome',
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader'],
  });
  const ctx = await browser.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 1 });
  const errors = [];
  const failedReqs = [];


  async function shot(page, path) {
    for (let attempt = 1; attempt <= 2; attempt++) {
      try {
        await page.screenshot({ path, timeout: 120000 });
        return true;
      } catch (e) {
        console.log('screenshot retry ' + attempt + ' for ' + path + ': ' + String(e.message).split('\n')[0]);
        await page.waitForTimeout(3000);
      }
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

  async function detailModelLine(page) {
    return page.evaluate(() => {
      const rows = Array.from(document.querySelectorAll('.drow'));
      const m = rows.find(r => (r.querySelector('.dl') || {}).textContent === 'MODEL');
      return m ? m.querySelector('.dv').textContent.trim() : null;
    });
  }


  // JS-dispatched tap: the app uses a delegated document click handler, so
  // el.click() reaches it identically. (Playwright's actionability check
  // never settles on the re-rendering editor panels.)
  async function tap(page, selector) {
    const ok = await page.evaluate((sel) => {
      const el = document.querySelector(sel);
      if (!el) return false;
      el.click();
      return true;
    }, selector);
    if (!ok) throw new Error('tap target missing: ' + selector);
  }

  async function enterEditor(page) {
    await page.click('[data-action="roster-enter"]');
    await page.waitForFunction(() => window.threeReady === true, null, { timeout: 60000 });
    await page.waitForTimeout(1500);
  }

  // ---------- (a)+(b) Nakamura: KoC2 wrestler ----------
  const p1 = await newPage();
  await pickWrestler(p1, 'nakamura', 'shinsuke-nakamura');
  const lineA = await detailModelLine(p1);
  check('(a) roster MODEL line for Nakamura', lineA === 'KOC2 3D MODEL', JSON.stringify(lineA));
  await shot(p1, OUT + 'a-nakamura-roster.png');

  await enterEditor(p1);
  await p1.waitForFunction(
    () => window.koc2Cache && window.koc2Cache['shinsuke-nakamura'],
    null, { timeout: 60000 });
  await p1.waitForTimeout(2500); // let the ring/arena settle
  const dispB = await p1.evaluate(() => ({
    childIsKoc2: window.modelGroup && window.modelGroup.children.length === 1 &&
      window.modelGroup.children[0] === window.koc2Cache['shinsuke-nakamura'],
    bannonLoaded: !!window.bannonModel,
    koc2Pos: window.koc2Cache['shinsuke-nakamura'] ? window.koc2Cache['shinsuke-nakamura'].position.toArray() : null,
    koc2Scale: window.koc2Cache['shinsuke-nakamura'] ? window.koc2Cache['shinsuke-nakamura'].scale.x : null,
  }));
  check('(b) ring displays Nakamura KoC2 GLB', dispB.childIsKoc2, JSON.stringify(dispB));
  await shot(p1, OUT + 'b-nakamura-ring.png');

  // ---------- (d1) real tap on a filled slot: pending chip, no crash, KoC2 stays ----------
  await tap(p1, '[data-action="cat"][data-cat="standing"]');
  await p1.waitForTimeout(400);
  await tap(p1, '[data-action="sub"][data-sub="front"]');
  await p1.waitForSelector('[data-action="slot"]', { timeout: 15000 });
  await p1.waitForTimeout(800);
  const slotInfo = await p1.evaluate(() => {
    const cards = Array.from(document.querySelectorAll('[data-action="slot"]'));
    const filled = cards.find(c => (c.textContent || '').trim().length > 0);
    return { n: cards.length, firstSlot: filled ? filled.dataset.slot : null };
  });
  let chipText = null, stillKoc2 = null;
  if (slotInfo.firstSlot) {
    await tap(p1, '[data-action="slot"][data-slot="' + slotInfo.firstSlot + '"]');
    await p1.waitForTimeout(2500); // fetch data/previews/<id>.json -> 404 -> pending chip
    chipText = await p1.evaluate(() => {
      const c = document.getElementById('pv-chip');
      return c ? (c.classList.contains('hidden') ? '(hidden)' : c.textContent.trim()) : '(no chip el)';
    });
    stillKoc2 = await p1.evaluate(() =>
      window.modelGroup && window.modelGroup.children[0] === window.koc2Cache['shinsuke-nakamura']);
  }
  check('(d1) real move tap shows pending chip (no clips yet)', chipText && chipText.indexOf('NO PREVIEW CLIP YET') === 0,
    'chip=' + JSON.stringify(chipText) + ' slots=' + slotInfo.n);
  check('(d1) KoC2 display untouched by no-clip tap', stillKoc2 === true, 'stillKoc2=' + stillKoc2);

  // ---------- (d2) stubbed-clip swap test: begin() swaps Bannon in, stop restores KoC2 ----------
  const swap1 = await p1.evaluate(() => {
    window.previewCache['__partb_test__'] = {
      duration: 30, loop: true,
      performers: [{ role: 'attacker', tracks: { Hips: [{ t: 0, q: [0, 0, 0, 1] }, { t: 30, q: [0, 0, 0, 1] }] } }],
    };
    window.startPreview('__partb_test__', { quiet: true });
    return new Promise(res => setTimeout(() => res({
      previewSwap: window.previewSwap,
      playing: !!(window.preview && window.preview.moveId === '__partb_test__'),
      childIsBannon: window.modelGroup && window.modelGroup.children[0] === window.bannonModel,
      chip: (document.getElementById('pv-chip') || {}).textContent || '',
    }), 900));
  });
  check('(d2) preview begin swaps display to Bannon', swap1.previewSwap === true && swap1.childIsBannon === true && swap1.playing,
    JSON.stringify(swap1));
  await shot(p1, OUT + 'd-preview-bannon.png');
  const swap2 = await p1.evaluate(() => {
    window.stopPreview();
    return new Promise(res => setTimeout(() => res({
      previewSwap: window.previewSwap,
      preview: window.preview,
      childIsKoc2: window.modelGroup && window.modelGroup.children[0] === window.koc2Cache['shinsuke-nakamura'],
    }), 700));
  });
  check('(d2) preview stop restores KoC2 display', swap2.previewSwap === false && swap2.preview === null && swap2.childIsKoc2 === true,
    JSON.stringify(swap2));
  await shot(p1, OUT + 'd-preview-restored.png');
  await p1.close();

  // ---------- (c) Vader: VPW2-only, no KoC2 GLB ----------
  const p2 = await newPage();
  await pickWrestler(p2, 'vader', 'vader');
  const lineC = await detailModelLine(p2);
  check('(c) roster MODEL line for Vader', lineC === 'NO 3D MODEL YET', JSON.stringify(lineC));
  await shot(p2, OUT + 'c-vader-roster.png');
  await enterEditor(p2);
  await p2.waitForFunction(() => !!window.bannonModel, null, { timeout: 60000 });
  await p2.waitForTimeout(2500);
  const dispC = await p2.evaluate(() => ({
    childIsBannon: window.modelGroup && window.modelGroup.children.length === 1 &&
      window.modelGroup.children[0] === window.bannonModel,
    koc2Attempted: Object.keys(window.koc2Loading || {}).length > 0 || Object.keys(window.koc2Cache || {}).length > 0,
  }));
  check('(c) ring falls back to Bannon for Vader', dispC.childIsBannon === true && dispC.koc2Attempted === false,
    JSON.stringify(dispC));
  await shot(p2, OUT + 'c-vader-ring.png');
  await p2.close();

  // ---------- errors ----------
  const jsErrors = errors.filter(e => !/2K arena GLB failed|arena/i.test(e));
  check('no JS page errors', jsErrors.length === 0, jsErrors.slice(0, 3).join(' | '));
  check('no failed requests (excl. expected preview 404s)', failedReqs.length === 0, failedReqs.slice(0, 5).join(' | '));

  await browser.close();
  const fails = results.filter(r => !r.ok).length;
  console.log('\n' + (results.length - fails) + '/' + results.length + ' checks passed');
  process.exit(fails ? 1 : 0);
})().catch(e => { console.error('SCRIPT ERROR', e); process.exit(2); });
