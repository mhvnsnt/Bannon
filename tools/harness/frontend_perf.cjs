#!/usr/bin/env node
// tools/harness/frontend_perf.cjs — performance pass (frontend lane, item 8).
//
// Measures boot cost for (A) the current tree and (B) the base engine
// (git show 3d085da2:BANNON_v150.html, served from a temp dir with the
// repo's assets/ symlinked so relative paths resolve identically), then
// prints an A/B comparison. Phone-sized viewport (390x844).
//
// What it measures (NOT fps — SwiftShader runs ~1fps, so absolute fps is
// meaningless here): navigation timings, first paint / first contentful
// paint, loader-gate time (same predicate as harness_lib.bootGame), time
// to the end bricks executing, main-thread long tasks during boot,
// resource count/bytes + slowest resources, JS heap after boot.
//
// Usage:
//   BANNON_CHROMIUM=<stock Playwright Chromium> BANNON_NO_VIDEO=1 \
//   NODE_PATH=$HOME/workspace/.pw-tmp/node_modules \
//   node tools/harness/frontend_perf.cjs [/tmp/frontend_perf]
// Rapier is served locally for BOTH sides (same route as harness_lib's
// BANNON_RAPIER_LOCAL=1 hook) so the CDN failure in sandboxed Chromium
// doesn't pollute the comparison.
const http = require('http');
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const ROOT = path.resolve(__dirname, '../..');
const OUT = process.argv[2] || '/tmp/frontend_perf';
const BASE_COMMIT = '3d085da2';
const BASE_DIR = '/tmp/perf_base';
const CHROMIUM = process.env.BANNON_CHROMIUM;
const VIEWPORT = { width: 390, height: 844 };

const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.glb': 'model/gltf-binary', '.wasm': 'application/wasm', '.css': 'text/css',
  '.png': 'image/png', '.jpg': 'image/jpeg', '.svg': 'image/svg+xml' };

function serveDir(root, port) {
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(root, p);
    if (!f.startsWith(root) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) {
      res.writeHead(404); return res.end('not found');
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
      'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise((r) => srv.listen(port, () => r(srv)));
}

const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function measureSide(label, root, port) {
  const { chromium } = require('playwright');
  const srv = await serveDir(root, port);
  const browser = await chromium.launch({
    ...(CHROMIUM ? { executablePath: CHROMIUM } : {}),
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
      '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
      '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048'],
  });
  const ctx = await browser.newContext({ viewport: VIEWPORT });
  const page = await ctx.newPage();
  // Rapier locally for both sides (same route as harness_lib).
  const rapierDir = path.join(ROOT, 'node_modules/@dimforge/rapier3d-compat');
  const esFile = path.join(rapierDir, 'rapier.es.js');
  const wasmFile = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');
  if (fs.existsSync(esFile) && fs.existsSync(wasmFile)) {
    await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', async (route) => {
      await route.fulfill({ contentType: 'text/javascript', body: fs.readFileSync(esFile) });
    });
    await page.route('**/rapier_wasm3d_bg.wasm', async (route) => {
      await route.fulfill({ contentType: 'application/wasm', body: fs.readFileSync(wasmFile) });
    });
  }
  // Capture paint + longtask entries from the very start of the page.
  await page.addInitScript(() => {
    window.__PERF = { paint: {}, longtasks: [] };
    try {
      new PerformanceObserver((l) => {
        for (const e of l.getEntries()) window.__PERF.paint[e.name] = e.startTime;
      }).observe({ type: 'paint', buffered: true });
      new PerformanceObserver((l) => {
        for (const e of l.getEntries()) window.__PERF.longtasks.push(e.duration);
      }).observe({ type: 'longtask', buffered: true });
    } catch (e) { /* observer unavailable */ }
  });
  const T0 = Date.now();
  await page.goto(`http://127.0.0.1:${port}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 60000 });
  // Loader gate (same predicate as harness_lib.bootGame).
  let loaderMs = null;
  const gateEnd = Date.now() + 120000;
  while (Date.now() < gateEnd) {
    const done = await page.evaluate(() => {
      const el = document.getElementById('bootScreen') || document.getElementById('loadScreen') ||
        document.querySelector('.boot, #boot, #splash');
      const vis = el && el.offsetParent !== null;
      const txt = document.body ? document.body.innerText : '';
      return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
    }).catch(() => false);
    if (done) { loaderMs = Date.now() - T0; break; }
    await sleep(500);
  }
  // End bricks (BANNON_MODEL_SOURCES exists on both sides; BANNON_FRONTEND
  // only on the current tree).
  let bricksMs = null;
  const brickEnd = Date.now() + 120000;
  while (Date.now() < brickEnd) {
    const ok = await page.evaluate(() => !!(window.BANNON_MODEL_SOURCES && window.BANNON_ROPES_RAPIER)).catch(() => false);
    if (ok) { bricksMs = Date.now() - T0; break; }
    await sleep(500);
  }
  // Let the boot settle, then read the meters.
  await sleep(5000);
  const m = await page.evaluate(() => {
    const nav = performance.getEntriesByType('navigation')[0] || {};
    const res = performance.getEntriesByType('resource');
    const byDur = [...res].sort((a, b) => b.duration - a.duration).slice(0, 5)
      .map((r) => ({ name: r.name.split('/').slice(-2).join('/'), ms: Math.round(r.duration), kb: Math.round((r.transferSize || 0) / 1024) }));
    const lt = (window.__PERF && window.__PERF.longtasks) || [];
    return {
      nav: { ttfb: Math.round(nav.responseStart || 0), domContentLoaded: nav.domContentLoadedEventEnd ? Math.round(nav.domContentLoadedEventEnd) : null, load: nav.loadEventEnd ? Math.round(nav.loadEventEnd) : null },
      paint: window.__PERF ? window.__PERF.paint : {},
      longtasks: { count: lt.length, totalMs: Math.round(lt.reduce((a, b) => a + b, 0)), worstMs: Math.round(Math.max(0, ...lt)) },
      resources: { count: res.length, totalKb: Math.round(res.reduce((a, r) => a + (r.transferSize || 0), 0) / 1024), slowest: byDur },
      heapMb: (performance.memory ? +(performance.memory.usedJSHeapSize / 1048576).toFixed(1) : null),
      frontend: !!window.BANNON_FRONTEND,
    };
  }).catch((e) => ({ error: String(e.message) }));
  await browser.close();
  srv.close();
  return { label, loaderMs, bricksMs, ...m };
}

function fmt(v) { return v == null ? 'n/a' : v; }
function row(name, a, b, unit) {
  const d = (typeof a === 'number' && typeof b === 'number') ? (a - b) : null;
  const ds = d == null ? '' : ('  (' + (d >= 0 ? '+' : '') + d + unit + ' vs base)');
  console.log(`  ${name.padEnd(28)} A=${fmt(a)}${unit}   B=${fmt(b)}${unit}${ds}`);
}

(async () => {
  fs.mkdirSync(OUT, { recursive: true });
  // Side B: base engine file + symlinked assets (relative paths identical).
  fs.mkdirSync(BASE_DIR, { recursive: true });
  execSync(`git show ${BASE_COMMIT}:BANNON_v150.html > ${BASE_DIR}/BANNON_v150.html`, { cwd: ROOT });
  const link = path.join(BASE_DIR, 'assets');
  if (!fs.existsSync(link)) fs.symlinkSync(path.join(ROOT, 'assets'), link, 'dir');
  console.log('side B: base engine ' + BASE_COMMIT + ' (' + fs.statSync(BASE_DIR + '/BANNON_v150.html').size + ' bytes)');
  console.log('side A: current tree (' + fs.statSync(path.join(ROOT, 'BANNON_v150.html')).size + ' bytes)');
  const a = await measureSide('A current', ROOT, 8931);
  console.log('side A done (loader ' + a.loaderMs + 'ms, bricks ' + a.bricksMs + 'ms)');
  const b = await measureSide('B base', BASE_DIR, 8932);
  console.log('side B done (loader ' + b.loaderMs + 'ms, bricks ' + b.bricksMs + 'ms)');
  fs.writeFileSync(path.join(OUT, 'frontend_perf.json'), JSON.stringify({ a, b }, null, 1));
  console.log('\n=== frontend perf: A = current tree, B = base ' + BASE_COMMIT + ' (phone viewport 390x844) ===');
  row('time to first paint', Math.round(a.paint['first-paint']), Math.round(b.paint['first-paint']), 'ms');
  row('time to first contentful paint', Math.round(a.paint['first-contentful-paint']), Math.round(b.paint['first-contentful-paint']), 'ms');
  row('navigation: TTFB', a.nav.ttfb, b.nav.ttfb, 'ms');
  row('navigation: DOMContentLoaded', a.nav.domContentLoaded, b.nav.domContentLoaded, 'ms');
  row('navigation: load event', a.nav.load, b.nav.load, 'ms');
  row('loader gate (menu visible)', a.loaderMs, b.loaderMs, 'ms');
  row('end bricks executed', a.bricksMs, b.bricksMs, 'ms');
  row('long tasks during boot', a.longtasks.count, b.longtasks.count, '');
  row('long-task total time', a.longtasks.totalMs, b.longtasks.totalMs, 'ms');
  row('worst long task', a.longtasks.worstMs, b.longtasks.worstMs, 'ms');
  row('resources fetched', a.resources.count, b.resources.count, '');
  row('resource bytes', a.resources.totalKb, b.resources.totalKb, 'KB');
  row('JS heap after boot', a.heapMb, b.heapMb, 'MB');
  console.log('  slowest resources A: ' + JSON.stringify(a.resources.slowest));
  console.log('  slowest resources B: ' + JSON.stringify(b.resources.slowest));
  console.log('  frontend brick present: A=' + a.frontend + ' B=' + b.frontend);
})().catch((e) => { console.error(e); process.exit(1); });
