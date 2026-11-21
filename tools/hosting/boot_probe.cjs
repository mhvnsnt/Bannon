#!/usr/bin/env node
// tools/hosting/boot_probe.cjs — diagnose deployed-boot brick failures.
// Loads the deployed game with the playtest's launch config, captures
// pageerrors + failed requests + console errors, polls the end bricks.
// PROBE_INIT=1 adds the PROC_CEILING_MS/PROC_STALL_MS init script (the
// only harness change between run 1, which booted, and runs 2/3, which
// did not) to isolate whether it is the cause.
// Usage: NODE_PATH=$HOME/workspace/.pw-tmp/node_modules node tools/hosting/boot_probe.cjs
const fs = require('fs');
const path = require('path');
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
(async () => {
  const { chromium } = require('playwright');
  const chromiumPath = process.env.BANNON_CHROMIUM ||
    path.join(process.env.HOME, '.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
  const browser = await chromium.launch({
    executablePath: fs.existsSync(chromiumPath) ? chromiumPath : undefined,
    proxy: { server: process.env.BANNON_PROXY || 'http://127.0.0.1:18080' },
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage',
           '--js-flags=--max-old-space-size=2048',
           '--disable-features=HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades',
           '--ignore-certificate-errors'],
  });
  const ctx = await browser.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 1, hasTouch: true, isMobile: true });
  const page = await ctx.newPage();
  if (process.env.PROBE_INIT === '1') {
    await page.addInitScript(() => { window.PROC_CEILING_MS = 300000; window.PROC_STALL_MS = 30000; });
    console.log('init script: ON');
  } else { console.log('init script: OFF'); }
  const errors = [], failed = [];
  page.on('pageerror', (e) => errors.push('PAGEERROR ' + String(e.message).split('\n')[0].slice(0, 300)));
  page.on('console', (m) => { if (m.type() === 'error') errors.push('CONSOLE ' + m.text().slice(0, 300)); });
  page.on('requestfailed', (r) => failed.push('REQFAIL ' + r.url().slice(0, 160) + ' :: ' + (r.failure() || {}).errorText));
  page.on('response', (r) => { if (r.status() >= 400) failed.push(r.status() + ' ' + r.url().slice(0, 160)); });
  const t0 = Date.now();
  await page.goto('http://132.145.194.139/bannon/BANNON_v150.html', { waitUntil: 'commit', timeout: 90000 });
  console.log('nav commit at ' + ((Date.now() - t0) / 1000).toFixed(1) + 's');
  for (let i = 0; i < 18; i++) {
    await sleep(10000);
    const b = await page.evaluate(() => ({
      title: document.title,
      scripts: document.querySelectorAll('script').length,
      ropes: !!window.BANNON_ROPES_RAPIER, aki: !!window.BANNON_AKI_MOVES,
      movesets: !!window.BANNON_MOVESET_SOURCES, models: !!window.BANNON_MODEL_SOURCES,
      frontend: !!window.BANNON_FRONTEND, hud: !!window.BANNON_HUD_BRIDGE,
      ring: !!window.BANNON_RING_GLB,
      three: typeof THREE !== 'undefined',
    })).catch((e) => ({ error: String(e.message).slice(0, 120) }));
    console.log(((Date.now() - t0) / 1000).toFixed(0) + 's: ' + JSON.stringify(b));
    if (b.ropes && b.aki && b.movesets && b.models && b.frontend && b.hud && b.ring) { console.log('ALL BRICKS UP'); break; }
  }
  console.log('--- page/console errors (' + errors.length + ') ---');
  errors.slice(0, 15).forEach((e) => console.log(e));
  console.log('--- failed requests (' + failed.length + ') ---');
  failed.slice(0, 25).forEach((e) => console.log(e));
  await browser.close();
})().catch((e) => { console.error('PROBE CRASH: ' + (e && e.stack || e)); process.exit(2); });
