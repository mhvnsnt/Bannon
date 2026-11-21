#!/usr/bin/env node
// tools/harness/ui2k26_shot.cjs — screenshot the 2K26-UI render-check pages.
// Usage: node tools/harness/ui2k26_shot.cjs /tmp/ui2k26
// Needs: BANNON_CHROMIUM=<stock Playwright Chromium>,
// NODE_PATH=$HOME/workspace/.pw-tmp/node_modules
const http = require('http');
const fs = require('fs');
const path = require('path');

(async () => {
  const dir = process.argv[2] || '/tmp/ui2k26';
  const { chromium } = require('playwright');
  const srv = http.createServer((req, res) => {
    const p = path.join(dir, decodeURIComponent(req.url.split('?')[0]));
    if (!p.startsWith(dir) || !fs.existsSync(p)) { res.writeHead(404); return res.end('nf'); }
    res.writeHead(200, { 'Content-Type': p.endsWith('.css') ? 'text/css' : 'text/html' });
    fs.createReadStream(p).pipe(res);
  });
  await new Promise((r) => srv.listen(8921, r));
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    // 10 min launch timeout: the shared sandbox (1.5 CPUs, other lanes
    // capturing at the same time) routinely needs minutes to start Chrome.
    timeout: 600000,
    args: ['--no-sandbox', '--no-proxy-server'],
  });
  const shots = [
    ['menu.html', 'menu.png', 1280, 1100],
    ['options.html', 'options.png', 1280, 900],
    ['hud2k26-live.html', 'hud2k26-live.png', 1280, 800],
    ['hud2k26-sim.html', 'hud2k26-sim.png', 1280, 800],
  ];
  for (const [pageName, shot, w, h] of shots) {
    const page = await browser.newPage({ viewport: { width: w, height: h } });
    try {
      // 2 min navigation timeout: the shared sandbox is slow under load.
      // domcontentloaded: these are static server-rendered pages (only
      // hud.css, which is render-blocking) — 'load' stalls under
      // contention for no benefit.
      await page.goto(`http://127.0.0.1:8921/${pageName}`, { waitUntil: 'domcontentloaded', timeout: 120000 });
      await page.waitForTimeout(500);
      await page.screenshot({ path: path.join(dir, shot) });
      console.log('shot ' + shot);
    } catch (e) {
      console.log('FAILED ' + shot + ': ' + e.message.split('\n')[0]);
    }
    await page.close();
  }
  await browser.close();
  srv.close();
})();
