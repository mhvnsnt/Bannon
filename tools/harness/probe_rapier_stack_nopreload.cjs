#!/usr/bin/env node
// probe_rapier_stack.cjs — redeploy lane diagnostic v2 (VM-local scratch, NOT repo code).
// Same boot as probe_rapier_errors, but captures the THROW-SITE STACK in-page:
// window.onerror + unhandledrejection handlers stash e.error.stack into
// window.__ERRSTACKS (Playwright's pageerror strips the stack). Reads the
// stacks back after boot, after menu idle, and after a fight.
const fs = require('fs');
const path = require('path');
const { selectAndFight, sleep } = require('./harness_lib.cjs');

const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || 'http://132.145.194.139/bannon/BANNON_v150.html';
const OUT = '/home/ubuntu/bannon-playtest/probe-rapier-stack-nopreload.json';
const T0 = Date.now();
const t = () => +((Date.now() - T0) / 1000).toFixed(1);

(async () => {
  const { chromium } = require('playwright');
  const chromiumPath = process.env.BANNON_CHROMIUM ||
    path.join(process.env.HOME, '.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
  const browser = await chromium.launch({
    executablePath: fs.existsSync(chromiumPath) ? chromiumPath : undefined,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
      '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage',
      '--js-flags=--max-old-space-size=2048',
      '--disable-features=HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades',
      '--ignore-certificate-errors'],
  });
  const ctx = await browser.newContext({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 1, hasTouch: true, isMobile: true });
  const page = await ctx.newPage();
  await page.addInitScript(() => {
    window.PROC_CEILING_MS = 300000; window.PROC_STALL_MS = 30000; window.LOAD_GATE_PRELOAD = false;
    window.__ERRSTACKS = [];
    window.__ERRCOUNT = 0;
    const cap = (src, err) => {
      window.__ERRCOUNT++;
      if (window.__ERRSTACKS.length < 8) {
        window.__ERRSTACKS.push({ src, t: Math.round(performance.now()),
          msg: String((err && err.message) || err).slice(0, 200),
          stack: String((err && err.stack) || '').slice(0, 3000) });
      }
    };
    window.addEventListener('error', (e) => cap('error', e.error || e.message));
    window.addEventListener('unhandledrejection', (e) => cap('rejection', e.reason));
  });
  let pwErrors = 0;
  page.on('pageerror', () => { pwErrors++; });
  const safeEval = async (fn, fallback) => {
    try { return await Promise.race([page.evaluate(fn), new Promise((_, rej) => setTimeout(() => rej(new Error('eval timeout')), 20000))]); }
    catch (e) { return fallback; }
  };
  const readStacks = async (phase) => {
    const s = await safeEval(() => ({ count: window.__ERRCOUNT || 0, stacks: window.__ERRSTACKS || [] }), null);
    console.log(`[${t()}s] ${phase}: in-page errors=${s ? s.count : '?'} playwright errors=${pwErrors}`);
    return s;
  };

  console.log('booting ' + DEPLOY_URL);
  await page.goto(DEPLOY_URL, { waitUntil: 'commit', timeout: 90000 });
  await sleep(5000);
  const end = Date.now() + 300000;
  while (Date.now() < end) {
    const done = await safeEval(() => {
      const el = document.getElementById('bootScreen') || document.getElementById('loadScreen') ||
        document.querySelector('.boot, #boot, #splash');
      const vis = el && el.offsetParent !== null;
      const txt = document.body ? document.body.innerText : '';
      return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
    }, false);
    if (done) break;
    await sleep(1000);
  }
  const afterBoot = await readStacks('AFTER-BOOT');
  await sleep(30000);
  const afterMenu = await readStacks('AFTER-MENU-30s');
  const g = { page, log: (m) => console.log('  [' + t() + 's] ' + m), waitFor: async (pred, ms) => {
    const e = Date.now() + ms; while (Date.now() < e) { if (await pred()) return true; await sleep(500); } return false; } };
  console.log(`[${t()}s] starting fight PANTERA vs BANNON`);
  try { await Promise.race([selectAndFight(g, 'PANTERA', 'BANNON'), sleep(180000).then(() => null)]); }
  catch (e) { console.log('selectAndFight threw: ' + String(e.message).slice(0, 200)); }
  await sleep(60000);
  const afterFight = await readStacks('AFTER-FIGHT-60s');

  const report = { url: DEPLOY_URL, playwrightErrors: pwErrors, afterBoot, afterMenu, afterFight };
  fs.writeFileSync(OUT, JSON.stringify(report, null, 1));
  console.log('report: ' + OUT);
  await browser.close();
})().catch((e) => { console.error('PROBE FATAL: ' + (e && e.stack || e)); process.exit(2); });
