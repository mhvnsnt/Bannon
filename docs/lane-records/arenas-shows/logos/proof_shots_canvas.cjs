#!/usr/bin/env node
// proof_shots_canvas.cjs — in-game proof via WebGL canvas capture.
// Runs 1-3 proved page.screenshot is unusable under current load/memory:
// 20s/120s/180s timeouts, then OOM kill (run 3, 910s). This version captures
// the canvas directly with toDataURL() INSIDE the render hook (drawing buffer
// is valid right after render even without preserveDrawingBuffer) — no
// compositor, no CDP screenshot. The Image Manager shot hides the canvas
// first so the DOM-only screenshot stays cheap. Viewport 800x450.
const path = require('path');
const fs = require('fs');
const H = require('/home/hatch/workspace/bannon-upgrade/tools/harness/harness_lib.cjs');
const { sleep, serve } = H;
const { chromium } = require('/home/hatch/workspace/bannon-2k-wireup/harness/node_modules/playwright');

const outDir = '/home/hatch/workspace/bannon-arenas-shows/logos/proof';
fs.mkdirSync(outDir, { recursive: true });
const G = (page, e) => page.evaluate(x => { try { return new Function('return (' + x + ')')(); } catch (er) { return { __err: String(er) }; } }, e).catch(e => ({ __err: String(e) }));

(async () => {
  const port = 8951;
  const srv = await serve(port);
  const browser = await chromium.launch({ headless: true, timeout: 600000,
    args: ['--use-angle=swiftshader', '--enable-unsafe-swiftshader', '--ignore-gpu-blocklist', '--no-sandbox', '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage', '--disable-extensions', '--disable-background-networking', '--js-flags=--max-old-space-size=2048'] });
  const ctx = await browser.newContext({ viewport: { width: 800, height: 450 } });
  const page = await ctx.newPage();
  const errs = []; const failedReqs = [];
  page.on('pageerror', e => errs.push(String(e.message).split('\n')[0].slice(0, 200)));
  page.on('console', m => { if (m.type() === 'error') errs.push('console: ' + m.text().slice(0, 200)); });
  page.on('requestfailed', r => failedReqs.push(r.url()));
  page.on('response', r => { if (r.status() >= 400 && r.url().includes('assets/images')) failedReqs.push(r.status() + ' ' + r.url()); });

  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  const end = Date.now() + 300000;
  while (Date.now() < end) { if ((await G(page, 'typeof gameState!=="undefined"?gameState:null')) === 'menu') break; await sleep(1000); }
  console.log('[boot] gameState =', await G(page, 'typeof gameState!=="undefined"?gameState:null'));
  await sleep(2000);

  const reg = await G(page, '({slots:(window.BANNON_IMAGE_SLOTS||[]).length, cap:window.BANNON_IMAGE_CAP, api:typeof window.BANNON_IMAGES, mgr:typeof window.openImageManager, bucTitantron:(window.ARENA_PRESETS&&window.ARENA_PRESETS.BUC||{}).titantron, bucApron:(window.ARENA_PRESETS&&window.ARENA_PRESETS.BUC||{}).apron, bucLogo:(window.ARENA_PRESETS&&window.ARENA_PRESETS.BUC||{}).logo, bucFloor:(window.ARENA_PRESETS&&window.ARENA_PRESETS.BUC||{}).floor})');
  console.log('[registry]', JSON.stringify(reg));

  // Hide menu overlays; hook render for camera override + canvas capture.
  await page.evaluate(() => {
    const st = document.createElement('style'); st.id = '__logoscap';
    st.textContent = 'body > *:not(#gameCanvas):not(canvas){visibility:hidden !important}';
    document.head.appendChild(st);
    const R = new Function('return renderer')();
    window.__frameShot = null; window.__CAPTURE = false;
    const o = R.render.bind(R);
    R.render = function (s, c) {
      const v = window.__CAM;
      if (v && c && c.isPerspectiveCamera) { c.position.set(v[0], v[1], v[2]); c.lookAt(v[3], v[4], v[5]); c.updateMatrixWorld(true); }
      const r = o(s, c);
      if (window.__CAPTURE) { try { window.__frameShot = R.domElement.toDataURL('image/png'); } catch (e) { window.__frameShot = 'ERR:' + e.message; } window.__CAPTURE = false; }
      return r;
    };
  });
  const WIDE = [0, 5.2, 9.5, 0, 2.2, -8];
  const RING = [6.5, 3.2, 6.5, 0, 0.4, 0];
  const shots = [];
  async function snap(name, cam, meta) {
    await page.evaluate(c => { window.__CAM = c; window.__frameShot = null; }, cam);
    await sleep(5000);
    await page.evaluate(() => { window.__CAPTURE = true; });
    let data = null;
    for (let i = 0; i < 30; i++) {
      await sleep(2000);
      data = await G(page, 'window.__frameShot');
      if (typeof data === 'string' && data.startsWith('data:image/png')) break;
      if (typeof data === 'string' && data.startsWith('ERR:')) break;
      data = null;
    }
    const f = path.join(outDir, name + '.png');
    if (data && data.startsWith('data:image/png')) {
      fs.writeFileSync(f, Buffer.from(data.slice('data:image/png;base64,'.length), 'base64'));
      console.log('[shot]', name, 'saved', fs.statSync(f).size, 'bytes');
    } else {
      console.log('[shot fail]', name, String(data).slice(0, 80));
    }
    const info = await G(page, '({preset:window.ARENA_PRESET, tronImg:!!(window.__arenaTronImage&&window.__arenaTronImage.complete&&window.__arenaTronImage.naturalWidth)})');
    shots.push(Object.assign({ name, file: f }, meta, info));
    console.log('[shot]', name, JSON.stringify(info));
  }

  for (const p of ['BUC', 'SHINOBI', 'LUCHA']) {
    await page.evaluate(pp => { window.CURRENT_ENV = 'ARENA'; new Function('arenaIdx=0')(); window.setArenaPreset(pp); }, p);
    await sleep(5000);
    await snap('ingame_' + p.toLowerCase() + '_wide', WIDE, { preset: p, view: 'titantron' });
    await snap('ingame_' + p.toLowerCase() + '_ring', RING, { preset: p, view: 'apron' });
  }

  // Image Manager panel: hide the WebGL canvas first so the DOM screenshot is cheap.
  await page.evaluate(() => {
    const st = document.getElementById('__logoscap'); if (st) st.remove();
    const h = document.createElement('style'); h.id = '__hidecanvas';
    h.textContent = 'canvas{display:none !important}';
    document.head.appendChild(h);
    window.openImageManager();
  });
  await sleep(3000);
  const mgrFile = path.join(outDir, 'ingame_image_manager.png');
  await page.screenshot({ path: mgrFile, timeout: 90000 }).catch(e => console.log('manager shot fail', String(e).slice(0, 80)));
  const mgrState = await G(page, '({open:!!document.querySelector("#btnHubImages"), tiles:document.querySelectorAll("[data-im=\\"pick\\"]").length})');
  console.log('[manager]', JSON.stringify(mgrState));
  shots.push({ name: 'ingame_image_manager', file: mgrFile, view: 'image-manager', mgrState });

  const report = { registry: reg, shots, pageErrors: errs, failedRequests: failedReqs };
  fs.writeFileSync(path.join(outDir, 'ingame_proof.json'), JSON.stringify(report, null, 1));
  console.log('[done] errors:', errs.length, 'failedReqs:', failedReqs.length);
  await browser.close();
  srv.close();
})().catch(e => { console.error(e); process.exit(1); });
