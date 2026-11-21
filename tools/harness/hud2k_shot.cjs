#!/usr/bin/env node
// tools/harness/hud2k_shot.cjs — screenshot the HUD2K render-check pages.
// Usage: node tools/harness/hud2k_shot.cjs /tmp/hud2k
// Needs: BANNON_CHROMIUM=<stock Playwright Chromium>,
// NODE_PATH=$HOME/workspace/.pw-tmp/node_modules
const http = require('http');
const fs = require('fs');
const path = require('path');

(async () => {
  const dir = process.argv[2] || '/tmp/hud2k';
  const { chromium } = require('playwright');
  const srv = http.createServer((req, res) => {
    const p = path.join(dir, decodeURIComponent(req.url.split('?')[0]));
    if (!p.startsWith(dir) || !fs.existsSync(p)) { res.writeHead(404); return res.end('nf'); }
    res.writeHead(200, { 'Content-Type': p.endsWith('.css') ? 'text/css' : 'text/html' });
    fs.createReadStream(p).pipe(res);
  });
  await new Promise((r) => srv.listen(8920, r));
  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--no-sandbox', '--no-proxy-server'],
  });
  const page = await browser.newPage({ viewport: { width: 1280, height: 800 } });
  for (const name of ['live', 'sim']) {
    await page.goto(`http://127.0.0.1:8920/${name}.html`, { waitUntil: 'load' });
    await page.waitForTimeout(500);
    await page.screenshot({ path: path.join(dir, name + '.png') });
    console.log('shot ' + name + '.png');
  }
  await browser.close();
  srv.close();
})().catch((e) => { console.error(e); process.exit(1); });
