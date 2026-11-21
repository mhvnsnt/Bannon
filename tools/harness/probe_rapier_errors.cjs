#!/usr/bin/env node
// probe_rapier_errors.cjs — redeploy lane diagnostic (VM-local scratch, NOT repo code).
// Boots the DEPLOYED game, timestamps every pageerror (with full stack for the
// first 3), and samples error counts across MENU then FIGHT phases, so the
// 685 identical Rapier aliasing errors from the redeploy playtest can be
// localized to a phase and a JS call site.
// Usage (on Oracle VM):
//   BANNON_PROXY=direct BANNON_SKIP_SELECT=1 BANNON_CHROMIUM=<chromium-1255>
//   node tools/harness/probe_rapier_errors.cjs
const fs = require('fs');
const path = require('path');
const { selectAndFight, sleep } = require('./harness_lib.cjs');

const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || 'http://132.145.194.139/bannon/BANNON_v150.html';
const OUT = '/home/ubuntu/bannon-playtest/probe-rapier-errors.json';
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
  await page.addInitScript(() => { window.PROC_CEILING_MS = 300000; window.PROC_STALL_MS = 30000; });

  const errors = [];   // {t, msg, stack?}
  const samples = [];  // {t, phase, errCount, gameState, fStates, ropes}
  page.on('pageerror', (e) => {
    errors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200),
      stack: errors.length < 3 ? String(e.stack || '').slice(0, 2000) : undefined });
  });
  page.on('console', (m) => {
    if (m.type() === 'error') errors.push({ t: t(), msg: 'CONSOLE: ' + m.text().slice(0, 200) });
  });
  const safeEval = async (fn, fallback) => {
    try { return await Promise.race([page.evaluate(fn), new Promise((_, rej) => setTimeout(() => rej(new Error('eval timeout')), 20000))]); }
    catch (e) { return fallback; }
  };
  const sample = async (phase) => {
    const st = await safeEval(() => {
      try {
        const gs = (function () { try { return new Function('return gameState')(); } catch (e) { return null; } })();
        const F = (function () { try { return new Function('return (typeof fighters!=="undefined")?fighters:[]')(); } catch (e) { return []; } })();
        const RP = window.BANNON_ROPES_RAPIER;
        return { gs, f: (F || []).slice(0, 2).map((x) => x ? x.state : null),
          ropesBuilt: !!(RP && RP.built), gamefeel: !!window.BANNON_GAMEFEEL, loadgate: !!window.BANNON_LOAD_GATE };
      } catch (e) { return { err: String(e.message).slice(0, 100) }; }
    }, null);
    samples.push({ t: t(), phase, errCount: errors.length, ...st });
    console.log(`[${t()}s] ${phase} errors=${errors.length} gs=${st && st.gs} f=${st ? JSON.stringify(st.f) : '?'}`);
  };

  console.log('booting ' + DEPLOY_URL);
  await page.goto(DEPLOY_URL, { waitUntil: 'commit', timeout: 90000 });
  await sleep(5000);
  // wait for loader to finish (same predicate as the harness)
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
  console.log(`[${t()}s] loader done, errors=${errors.length}`);
  // wait for bricks
  const end2 = Date.now() + 300000;
  while (Date.now() < end2) {
    const b = await safeEval(() => ({
      ropes: !!window.BANNON_ROPES_RAPIER, aki: !!window.BANNON_AKI_MOVES,
      gamefeel: !!window.BANNON_GAMEFEEL, loadgate: !!window.BANNON_LOAD_GATE,
    }), null);
    if (b && b.ropes && b.aki && b.gamefeel && b.loadgate) break;
    await sleep(1000);
  }
  console.log(`[${t()}s] bricks up (gamefeel+loadgate present), errors=${errors.length}`);

  // Phase MENU: 30 s, no fight
  for (let i = 0; i < 6; i++) { await sample('MENU'); await sleep(5000); }

  // Phase FIGHT: PANTERA vs BANNON via the harness's own starter
  const g = { page, log: (m) => console.log('  [' + t() + 's] ' + m), waitFor: async (pred, ms) => {
    const e = Date.now() + ms; while (Date.now() < e) { if (await pred()) return true; await sleep(500); } return false; } };
  console.log(`[${t()}s] starting fight PANTERA vs BANNON`);
  try {
    await Promise.race([selectAndFight(g, 'PANTERA', 'BANNON'),
      new Promise((res) => setTimeout(() => { console.log('selectAndFight timeout 180s'); res(null); }, 180000))]);
  } catch (e) { console.log('selectAndFight threw: ' + String(e.message).slice(0, 200)); }
  console.log(`[${t()}s] fight started, errors=${errors.length}`);
  for (let i = 0; i < 24; i++) { await sample('FIGHT'); await sleep(5000); }

  const report = { url: DEPLOY_URL, totalErrors: errors.length,
    firstErrorAt: errors.length ? errors[0].t : null,
    firstStacks: errors.filter((e) => e.stack).map((e) => ({ t: e.t, msg: e.msg, stack: e.stack })),
    samples };
  fs.writeFileSync(OUT, JSON.stringify(report, null, 1));
  console.log('TOTAL ERRORS: ' + errors.length + ' first at ' + (errors.length ? errors[0].t + 's' : 'n/a'));
  console.log('report: ' + OUT);
  await browser.close();
})().catch((e) => { console.error('PROBE FATAL: ' + (e && e.stack || e)); process.exit(2); });
