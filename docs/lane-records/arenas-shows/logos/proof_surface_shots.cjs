#!/usr/bin/env node
// proof_surface_shots.cjs — screenshot the standalone surface-proof page.
// Tiny page (2D canvases only, no WebGL, no game boot): serves surface_proof.html
// from the workdir + /assets/* from the clone. Screenshots the rendered surfaces
// (full page) and the Image Manager panel (viewport, after opening it).
const path = require('path');
const fs = require('fs');
const http = require('http');
const { chromium } = require('/home/hatch/workspace/bannon-2k-wireup/harness/node_modules/playwright');

const WORK = '/home/hatch/workspace/bannon-arenas-shows/logos';
const CLONE = '/home/hatch/workspace/bannon-upgrade';
const MIME = { '.html': 'text/html', '.png': 'image/png', '.jpg': 'image/jpeg', '.svg': 'image/svg+xml', '.json': 'application/json' };

const srv = http.createServer((req, res) => {
  try {
    let p = decodeURIComponent(req.url.split('?')[0]);
    let file;
    if (p === '/surface_proof.html') file = path.join(WORK, 'proof/surface_proof.html');
    else if (p.startsWith('/assets/')) file = path.join(CLONE, p);
    else { res.writeHead(404); return res.end('nf'); }
    const data = fs.readFileSync(file);
    res.writeHead(200, { 'Content-Type': MIME[path.extname(file)] || 'application/octet-stream' });
    res.end(data);
  } catch (e) { res.writeHead(404); res.end('nf'); }
});

(async () => {
  await new Promise(r => srv.listen(8951, r));
  const browser = await chromium.launch({ headless: true, timeout: 300000,
    args: ['--no-sandbox', '--disable-dev-shm-usage', '--disable-gpu'] });
  const ctx = await browser.newContext({ viewport: { width: 1160, height: 900 } });
  const page = await ctx.newPage();
  const errs = [];
  page.on('pageerror', e => errs.push(String(e.message).slice(0, 200)));
  page.on('console', m => { if (m.type() === 'error') errs.push('console: ' + m.text().slice(0, 200)); });
  await page.goto('http://127.0.0.1:8951/surface_proof.html', { waitUntil: 'load', timeout: 120000 });
  const end = Date.now() + 90000;
  while (Date.now() < end) {
    if (await page.evaluate(() => window.__surfacesDone).catch(() => false)) break;
    await new Promise(r => setTimeout(r, 500));
  }
  const done = await page.evaluate(() => window.__surfacesDone);
  const reg = await page.evaluate(() => ({ slots: (window.BANNON_IMAGE_SLOTS || []).length, cap: window.BANNON_IMAGE_CAP, api: typeof window.BANNON_IMAGES, mgr: typeof window.openImageManager }));
  console.log('[surfaces done]', done, '[registry]', JSON.stringify(reg));
  const surfFile = path.join(WORK, 'proof/surfaces_proof.png');
  await page.screenshot({ path: surfFile, fullPage: true, timeout: 120000 });
  console.log('[shot] surfaces_proof.png', fs.statSync(surfFile).size, 'bytes');

  await page.evaluate(() => window.openImageManager());
  await new Promise(r => setTimeout(r, 4000));
  const mgrState = await page.evaluate(() => ({ tiles: document.querySelectorAll('[data-im="pick"]').length }));
  console.log('[manager]', JSON.stringify(mgrState));
  const mgrFile = path.join(WORK, 'proof/manager_proof.png');
  await page.screenshot({ path: mgrFile, timeout: 120000 });
  console.log('[shot] manager_proof.png', fs.statSync(mgrFile).size, 'bytes');

  fs.writeFileSync(path.join(WORK, 'proof/surface_proof.json'),
    JSON.stringify({ surfacesDone: done, registry: reg, manager: mgrState, pageErrors: errs }, null, 1));
  console.log('[done] errors:', errs.length);
  await browser.close();
  srv.close();
})().catch(e => { console.error(e); process.exit(1); });
