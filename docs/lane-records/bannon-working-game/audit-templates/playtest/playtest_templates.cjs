// playtest_templates.cjs — CAW template flow (lane i1) at phone conditions, 412x915.
// Runs ON the Oracle VM against the full-asset playtest site (http://127.0.0.1:8766/).
//   NODE_PATH=/home/ubuntu/bannon-scale-probe/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1200/chrome-linux64/chrome \
//   node playtest_templates.cjs
// Two phases:
//   PHASE 1 — assertions only (no screenshots): boot -> picker -> Template 3000
//     (body + moveset pre-fill) -> INFO provenance -> Template 3100 (body-only).
//     All proof is DOM/state text, logged. Screenshots are NOT needed for PASS.
//   PHASE 2 — visual proof, best-effort, on a FRESH page: re-drive the flow and
//     screenshot the picker + both editors. Each screenshot is raced against a
//     45s client-side timeout (Playwright's own screenshot timeout does NOT fire
//     against this page under SwiftShader — runs #2/#3 hung 8-12 min inside
//     page.screenshot with timeout set). A hung shot logs and moves on; phase 2
//     never affects the phase-1 verdict.
// Exit 0 only if phase 1 passes fully.
const fs = require('fs');
const path = require('path');
const URL = process.env.BANNON_URL || 'http://127.0.0.1:8766/BANNON_v150.html';
const OUT = __dirname;
const SHOTS = path.join(OUT, 'shots');
fs.mkdirSync(SHOTS, { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));
const FAILS = [];
function check(name, cond, detail) {
  console.log('  [' + (cond ? 'PASS' : 'FAIL') + '] ' + name + (detail ? ' — ' + detail : ''));
  if (!cond) FAILS.push(name);
}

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
  global.__cawBrowser = browser;
  const newPage = async () => {
    const ctx = await browser.newContext({ viewport: { width: 412, height: 915 }, isMobile: true, hasTouch: true, deviceScaleFactor: 1 });
    const page = await ctx.newPage();
    page.on('pageerror', e => console.log('  PAGEERROR: ' + String(e.message || e).slice(0, 200)));
    page.on('console', m => { if (m.type() === 'error') console.log('  console.error: ' + m.text().slice(0, 200)); });
    // A modal dialog blocks the renderer main thread AND all CDP evaluates
    // (run #6's renderer sat at 0.0% CPU for 27 min with an evaluate pending).
    page.on('dialog', d => { console.log('  DIALOG (' + d.type() + '): ' + d.message().slice(0, 200)); d.dismiss().catch(() => {}); });
    return { ctx, page };
  };
  async function boot(page) {
    await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
    for (let i = 0; i < 120; i++) {
      const s = await page.evaluate(() => ({
        rs: document.readyState,
        tpl: !!(window.BANNON_CAW_TEMPLATES && window.BANNON_CAW_TEMPLATES.all().length === 200),
        hub: !!document.getElementById('btnHubCreationSuite'),
        // The creation drawer builds at DOMContentLoaded; the picker is usable
        // before that (run #5: the 3000 pick fired with no #cawBtn, so
        // startEditor had nothing to click and the editor never opened).
        btn: !!document.getElementById('cawBtn')
      })).catch(() => ({ rs: '?', tpl: false, hub: false, btn: false }));
      if (i % 6 === 0) console.log('  [' + t() + 's] readyState=' + s.rs + ' templates=' + s.tpl + ' hubTile=' + s.hub + ' cawBtn=' + s.btn);
      if (s.tpl && s.hub && s.btn) return true;
      await sleep(5000);
    }
    return false;
  }
  // JS clicks: Playwright's click waits for element STABILITY, and the menu hub tile
  // animates for minutes (run #3's hub click took ~6 min; run #4 timed out at 60s).
  // The game's handlers are plain click listeners, so el.click() is faithful.
  async function jsclick(pg, sel) {
    await pg.evaluate(s => { const el = document.querySelector(s); if (!el) throw new Error('missing ' + s); el.click(); }, sel);
  }
  async function openPicker(page) {
    // The hub tile's handler may attach late (menu init is deferred); a click
    // before attach is a no-op (run #8). Retry the click until the suite opens.
    let opened = false;
    for (let i = 0; i < 6 && !opened; i++) {
      await jsclick(page, '#btnHubCreationSuite');
      try { await page.waitForSelector('[data-cs="0"]', { state: 'visible', timeout: 20000 }); opened = true; }
      catch (e) { console.log('  hub click retry ' + (i + 1) + ' [' + t() + 's]'); }
    }
    if (!opened) await page.waitForSelector('[data-cs="0"]', { state: 'visible', timeout: 60000 });
    await jsclick(page, '[data-cs="0"]'); // CREATE A WRESTLER
    await page.waitForSelector('[data-cf="new"]', { state: 'visible', timeout: 180000 });
    await jsclick(page, '[data-cf="new"]'); // CREATE NEW
    await page.waitForFunction(() => document.querySelectorAll('[data-cf="tpl2k"]').length === 200, null, { timeout: 180000 });
  }
  async function openInfoTab(page) {
    await page.evaluate(() => {
      const b = [...document.querySelectorAll('#cawWrap button')].find(x => x.textContent.trim() === 'INFO');
      if (b) b.click();
    });
    await sleep(700);
  }
  async function shot(page, name) {
    console.log('  shot ' + name + ' [' + t() + 's]');
    try { await page.evaluate(() => { document.querySelectorAll('canvas').forEach(c => { c.style.display = 'none'; }); }); } catch (e) {}
    await sleep(500);
    const res = await Promise.race([
      page.screenshot({ path: path.join(SHOTS, name), timeout: 45000 }).then(() => 'ok'),
      sleep(45000).then(() => 'CLIENT-TIMEOUT')
    ]).catch(e => 'ERR ' + String(e.message || e).slice(0, 120));
    console.log('  shot ' + name + ': ' + res);
    return res === 'ok';
  }

  // ============ PHASE 1: assertions ============
  console.log('== PHASE 1: assertions == [' + t() + 's]');
  const p1 = await newPage();
  const page = p1.page;
  const booted = await boot(page);
  check('booted (templates 200 + hub tile + drawer)', booted);
  if (!booted) { process.exitCode = 1; await browser.close(); return; }
  const n = await page.evaluate(() => window.BANNON_CAW_TEMPLATES.all().length);
  const nms = await page.evaluate(() => window.BANNON_CAW_TEMPLATES.all().filter(x => x.has_moveset).length);
  check('templates loaded (200)', n === 200, 'got ' + n);
  check('templates with movesets (100)', nms === 100, 'got ' + nms);

  console.log('== open picker == [' + t() + 's]');
  await openPicker(page);
  const tiles = await page.evaluate(() => document.querySelectorAll('[data-cf="tpl2k"]').length);
  check('picker shows 200 template tiles', tiles === 200, 'got ' + tiles);
  const t3000 = await page.evaluate(() => document.querySelector('[data-cf="tpl2k"][data-id="3000"]').innerText);
  const t3100pre = await page.evaluate(() => document.querySelector('[data-cf="tpl2k"][data-id="3100"]').innerText);
  console.log('  tile 3000 text: ' + JSON.stringify(t3000));
  console.log('  tile 3100 text: ' + JSON.stringify(t3100pre));
  check('tile 3000 shows sig moves', t3000.includes('DDT 1') && t3000.includes('Rock Bottom 1'));
  check('tile 3000 shows 106 slots', t3000.includes('106 slots'));
  check('tile 3100 marked BODY ONLY', t3100pre.includes('BODY ONLY'));

  console.log('== pick Template 3000 (moveset) == [' + t() + 's]');
  await jsclick(page, '[data-cf="tpl2k"][data-id="3000"]');
  await page.waitForSelector('#cawWrap', { state: 'visible', timeout: 180000 });
  await sleep(1000);
  const st = await page.evaluate(() => {
    const f = (typeof fighterFor === 'function') ? fighterFor('p1') : window.fighters[0];
    const ms = JSON.parse(localStorage.getItem('bannon_caw_movesets_v1') || '{}');
    return { shape: f.shape, spec: { cawTemplate: f.spec && f.spec.cawTemplate, movesetTemplate: f.spec && f.spec.movesetTemplate },
             msKeys: Object.keys(ms), ms: ms.BANNON || null };
  });
  console.log('  fighter after 3000: ' + JSON.stringify(st));
  check('body fem=0 (M_ATHLETIC)', st.shape.fem === 0, JSON.stringify(st.shape));
  check('body musc=0.7', st.shape.musc === 0.7, JSON.stringify(st.shape));
  check('body fat=0.18', st.shape.fat === 0.18, JSON.stringify(st.shape));
  check('body height=1.0', st.shape.height === 1.0, JSON.stringify(st.shape));
  check('spec.cawTemplate=3000', st.spec.cawTemplate === 3000, JSON.stringify(st.spec));
  check('spec.movesetTemplate=3000', st.spec.movesetTemplate === 3000, JSON.stringify(st.spec));
  check('moveset stored in localStorage', !!st.ms, 'keys=' + st.msKeys.join(','));
  if (st.ms) {
    check('stored template_char_id=3000', st.ms.template_char_id === 3000);
    check('stored sigs DDT 1 + Rock Bottom 1',
      (st.ms.signature_moves || []).includes('DDT 1') && (st.ms.signature_moves || []).includes('Rock Bottom 1'),
      JSON.stringify(st.ms.signature_moves));
    check('stored moveset_bannon has 23 slots',
      Object.keys(st.ms.moveset_bannon || {}).length === 23,
      'got ' + Object.keys(st.ms.moveset_bannon || {}).length);
    check('stored grapple_front_heavy = Powerbomb 1',
      (st.ms.moveset_bannon || {}).grapple_front_heavy && st.ms.moveset_bannon.grapple_front_heavy.name === 'Powerbomb 1',
      JSON.stringify((st.ms.moveset_bannon || {}).grapple_front_heavy));
  }
  await openInfoTab(page);
  const info = await page.evaluate(() => { const el = document.getElementById('cawTemplateInfo'); return el ? el.textContent : null; });
  console.log('  INFO 3000 text: ' + JSON.stringify(info));
  check('INFO tab shows Template 3000', !!info && info.includes('Template 3000'));
  check('INFO tab shows sigs + 106 slots + 23 curated',
    !!info && info.includes('DDT 1') && info.includes('106 slots') && info.includes('23 curated slots'));

  console.log('== pick Template 3100 (body-only) == [' + t() + 's]');
  await page.evaluate(() => { if (window.openCawFront) window.openCawFront(); });
  await page.waitForSelector('[data-cf="new"]', { state: 'visible', timeout: 180000 });
  await jsclick(page, '[data-cf="new"]');
  await page.waitForFunction(() => document.querySelectorAll('[data-cf="tpl2k"]').length === 200, null, { timeout: 120000 });
  await jsclick(page, '[data-cf="tpl2k"][data-id="3100"]');
  await page.waitForSelector('#cawWrap', { state: 'visible', timeout: 180000 });
  await sleep(1000);
  const drawerOpen = await page.evaluate(() => { const w = document.getElementById('cawWrap'); return w && w.style.display === 'block'; });
  check('3100 pick leaves editor OPEN (startEditor idempotent)', drawerOpen === true);
  const st2 = await page.evaluate(() => {
    const f = (typeof fighterFor === 'function') ? fighterFor('p1') : window.fighters[0];
    return { shape: f.shape, spec: { cawTemplate: f.spec && f.spec.cawTemplate, movesetTemplate: f.spec && f.spec.movesetTemplate },
             msForFighter: window.BANNON_CAW_TEMPLATES.movesetForFighter(f) };
  });
  console.log('  fighter after 3100: ' + JSON.stringify(st2));
  check('3100 body = M_CRUISE (musc 0.55)', st2.shape.musc === 0.55, JSON.stringify(st2.shape));
  check('3100 body fat=0.15', st2.shape.fat === 0.15, JSON.stringify(st2.shape));
  check('3100 body height=0.92', st2.shape.height === 0.92, JSON.stringify(st2.shape));
  check('3100 spec.cawTemplate=3100', st2.spec.cawTemplate === 3100, JSON.stringify(st2.spec));
  check('3100 spec.movesetTemplate=0 (no moveset)', st2.spec.movesetTemplate === 0, JSON.stringify(st2.spec));
  check('3100 movesetForFighter is null', st2.msForFighter === null, JSON.stringify(st2.msForFighter));
  await openInfoTab(page);
  const info2 = await page.evaluate(() => { const el = document.getElementById('cawTemplateInfo'); return el ? el.textContent : null; });
  console.log('  INFO 3100 text: ' + JSON.stringify(info2));
  check('INFO tab shows Template 3100 body only',
    !!info2 && info2.includes('Template 3100') && info2.includes('body only'));
  await p1.ctx.close();

  console.log('');
  if (FAILS.length) { console.log('PHASE 1 RESULT: FAIL (' + FAILS.length + ' failed: ' + FAILS.join(', ') + ')'); process.exitCode = 1; }
  else console.log('PHASE 1 RESULT: ALL PASS');

  // ============ PHASE 2: visual proof (best-effort, never affects verdict) ============
  console.log('== PHASE 2: screenshots (best-effort) == [' + t() + 's]');
  try {
    const p2 = await newPage();
    const pg = p2.page;
    if (await boot(pg)) {
      await shot(pg, '00_boot.png');
      await openPicker(pg);
      await shot(pg, '01_picker.png');
      await jsclick(pg, '[data-cf="tpl2k"][data-id="3000"]');
      await pg.waitForSelector('#cawWrap', { state: 'visible', timeout: 180000 });
      await sleep(1000);
      await shot(pg, '02_editor_body_3000.png');
      await openInfoTab(pg);
      await shot(pg, '03_editor_info_3000.png');
      await pg.evaluate(() => { if (window.openCawFront) window.openCawFront(); });
      await pg.waitForSelector('[data-cf="new"]', { state: 'visible', timeout: 180000 });
      await jsclick(pg, '[data-cf="new"]');
      await pg.waitForFunction(() => document.querySelectorAll('[data-cf="tpl2k"]').length === 200, null, { timeout: 120000 });
      await jsclick(pg, '[data-cf="tpl2k"][data-id="3100"]');
      await pg.waitForSelector('#cawWrap', { state: 'visible', timeout: 180000 });
      await sleep(1000);
      await openInfoTab(pg);
      await shot(pg, '04_editor_info_3100.png');
    } else console.log('  phase 2 boot failed — skipping shots');
    await p2.ctx.close().catch(() => {});
  } catch (e) { console.log('  phase 2 aborted: ' + String(e.message || e).slice(0, 200)); }
  await browser.close().catch(() => {});
  console.log('DONE [' + t() + 's]');
})().catch(async e => {
  console.error('FATAL: ' + (e && e.stack || e));
  // Close the browser so a fatal run does not linger (run #5's node+chrome
  // stayed alive for 71 min after its FATAL and contended with run #6).
  try { if (global.__cawBrowser) await global.__cawBrowser.close(); } catch (_) {}
  process.exitCode = 2;
});
