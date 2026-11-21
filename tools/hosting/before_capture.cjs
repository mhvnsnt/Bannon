#!/usr/bin/env node
// tools/hosting/before_capture.cjs — capture the BEFORE look (stale v116
// engine, index.html: procedural ring + procedural bodies) for the
// before/after pair Mars requires. Serves the repo root on localhost and
// screenshots the old engine at phone size. The AFTER half comes from the
// deployed v150 play test (tools/harness/hosting_playtest.cjs).
//
// Frames land in dist/playtest/before_v116/ (workspace, never /tmp).
// Usage: NODE_PATH=$HOME/workspace/.pw-tmp/node_modules node tools/hosting/before_capture.cjs
// BANNON_BEFORE_URL: if set, capture that URL instead of serving the repo
// on localhost (used for the Oracle VM run, where the stale index.html is
// served temporarily as /bannon/v116-before.html from the deploy tree and
// deleted right after the capture — the sandbox is too loaded for the
// screenshot to complete there).
const fs = require('fs');
const path = require('path');
const http = require('http');

const REPO = path.join(__dirname, '..', '..');
const OUT = path.join(REPO, 'dist', 'playtest', 'before_v116');
fs.mkdirSync(OUT, { recursive: true });
const MIME = { '.html': 'text/html', '.js': 'text/javascript', '.json': 'application/json',
  '.glb': 'model/gltf-binary', '.png': 'image/png', '.jpg': 'image/jpeg',
  '.mp4': 'video/mp4', '.webm': 'video/webm', '.m4a': 'audio/mp4', '.ogg': 'audio/ogg',
  '.mp3': 'audio/mpeg', '.css': 'text/css', '.fbx': 'application/octet-stream' };
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

(async () => {
  const remoteUrl = process.env.BANNON_BEFORE_URL || null;
  let server = null, port = null;
  if (!remoteUrl) {
    server = http.createServer((req, res) => {
      const p = path.join(REPO, decodeURIComponent(req.url.split('?')[0]));
      if (!p.startsWith(REPO)) { res.writeHead(403); return res.end(); }
      fs.readFile(p, (e, data) => {
        if (e) { res.writeHead(404); return res.end('not found'); }
        res.writeHead(200, { 'Content-Type': MIME[path.extname(p)] || 'application/octet-stream' });
        res.end(data);
      });
    });
    await new Promise((r) => server.listen(0, '127.0.0.1', r));
    port = server.address().port;
  }
  const { chromium } = require('playwright');
  const chromiumPath = process.env.BANNON_CHROMIUM ||
    path.join(process.env.HOME, '.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
  const browser = await chromium.launch({
    executablePath: fs.existsSync(chromiumPath) ? chromiumPath : undefined,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--disable-dev-shm-usage', '--no-proxy-server',
           '--disable-features=HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades',
           '--autoplay-policy=no-user-gesture-required'],
  });
  try {
    const ctx = await browser.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 1, hasTouch: true, isMobile: true });
    const page = await ctx.newPage();
    page.on('pageerror', (e) => console.log('pageerror: ' + String(e.message).split('\n')[0].slice(0, 160)));
    await page.goto(remoteUrl || ('http://127.0.0.1:' + port + '/index.html'), { waitUntil: 'commit', timeout: 60000 });
    await sleep(15000);
    const info = await page.evaluate(() => ({ title: document.title,
      hasCanvas: !!document.querySelector('canvas'),
      text: (document.body ? document.body.innerText : '').slice(0, 200) })).catch((e) => ({ error: String(e.message).slice(0, 120) }));
    console.log('v116 page:', JSON.stringify(info));
    await page.screenshot({ path: path.join(OUT, '01-before-menu.png'), timeout: 180000 });
    // Try to get into the ring the same way the harness does (guarded —
    // v116's API may differ; whatever shows is the honest before-state).
    const started = await page.evaluate(() => {
      try {
        window.MATCH_SETUP = { p1Name: 'BANNON', p2Name: 'VIPER', p1Control: 'YOU', p2Control: 'CPU' };
        if (typeof startFight === 'function') { startFight(); return 'startFight called'; }
        const b = document.getElementById('btnFight'); if (b) { b.click(); return 'btnFight clicked'; }
        return 'no start path found';
      } catch (e) { return 'err: ' + e.message; }
    }).catch((e) => 'eval err: ' + String(e.message).slice(0, 100));
    console.log('match start:', started);
    await sleep(15000);
    await page.screenshot({ path: path.join(OUT, '02-before-ring.png'), timeout: 180000 });
    const gs = await page.evaluate(() => { try { return new Function('return gameState')(); } catch (e) { return null; } }).catch(() => null);
    console.log('gameState:', gs);
  } finally {
    try { await browser.close(); } catch (_) {}
    if (server) server.close();
  }
  console.log('before frames: ' + OUT);
})().catch((e) => { console.error('BEFORE CAPTURE CRASH: ' + (e && e.stack || e)); process.exit(2); });
