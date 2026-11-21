#!/usr/bin/env node
// diag.cjs — FEEL-VIDEO lane: why did the probe see ZERO triggerLaw calls?
// Wraps triggerLaw + triggerHitStop + applyDamage + registerHit, snapshots
// fighter state, fires Gore twice + a plain heavy strike, then calls
// applyDamage directly as a control. Proves whether the law routes at all.
const fs = require('fs');
const path = require('path');
const { selectAndFight, sleep } = require('/home/ubuntu/bannon-playtest/tools/harness/harness_lib.cjs');

const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || 'http://132.145.194.139/bannon/BANNON_v150.html';
const OUT = process.argv[2] || '/home/ubuntu/bannon-feelvideo/diag_' + Date.now();
fs.mkdirSync(OUT, { recursive: true });
const T0 = Date.now();
const log = (m) => console.log('[' + ((Date.now() - T0) / 1000).toFixed(1) + 's] ' + m);

const GORE = { name: 'Gore', cat: 'STRIKE', limb: 'SHOULDER', traj: 'RUNNING',
  height: 'MID', power: 88, speed: 60, style: 'powerhouse', kind: 'strike',
  from: 'RUNNING', _loaded: true };
const HEAVY = { name: 'Heavy Straight', cat: 'STRIKE', limb: 'RIGHT', traj: 'STRAIGHT',
  height: 'HIGH', power: 88, speed: 60, style: 'powerhouse', kind: 'strike' };

(async () => {
  const { chromium } = require('playwright');
  const chromiumPath = path.join(process.env.HOME, '.cache/ms-playwright/chromium-1255/chrome-linux64/chrome');
  const browser = await chromium.launch({
    executablePath: fs.existsSync(chromiumPath) ? chromiumPath : undefined,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required', '--disable-dev-shm-usage',
           '--js-flags=--max-old-space-size=2048',
           '--disable-features=HttpsFirstMode,HttpsFirstBalancedMode,HttpsUpgrades',
           '--ignore-certificate-errors'],
  });
  const ctx = await browser.newContext({
    viewport: { width: 390, height: 844 }, deviceScaleFactor: 1, hasTouch: true, isMobile: true,
    recordVideo: { dir: path.join(OUT, 'video'), size: { width: 390, height: 844 } },
  });
  const page = await ctx.newPage();
  await page.addInitScript(() => {
    window.PROC_CEILING_MS = 300000;
    window.PROC_STALL_MS = 30000;
    window.__FEEL = { events: [], states: [] };
  });
  const pageErrors = [];
  page.on('pageerror', (e) => pageErrors.push(String(e.message).split('\n')[0].slice(0, 200)));
  const safeEval = async (fn, fallback, arg) => {
    try {
      return await Promise.race([
        arg === undefined ? page.evaluate(fn) : page.evaluate(fn, arg),
        new Promise((_, rej) => setTimeout(() => rej(new Error('eval timeout')), 45000)),
      ]);
    } catch (e) { return fallback !== undefined ? fallback : { error: String(e.message).slice(0, 160) }; }
  };
  const waitFor = async (pred, ms, what) => {
    const end = Date.now() + ms;
    while (Date.now() < end) { if (await pred()) return true; await sleep(500); }
    log('TIMEOUT waiting for ' + what); return false;
  };
  const g = { page, log, waitFor };
  let videoPath = null;
  try {
    await page.goto(DEPLOY_URL, { waitUntil: 'commit', timeout: 90000 });
    await sleep(5000);
    await waitFor(async () => safeEval(() => {
      const el = document.getElementById('bootScreen') || document.getElementById('loadScreen');
      const vis = el && el.offsetParent !== null;
      const txt = document.body ? document.body.innerText : '';
      return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
    }, false), 300000, 'loader');
    await waitFor(async () => safeEval(() => !!window.BANNON_GAMEFEEL, false), 300000, 'brick');
    log('booted, brick present');
    const arm = await safeEval(() => {
      const F = window.__FEEL;
      const GF = window.BANNON_GAMEFEEL;
      const ev = (kind, o) => { try { F.events.push(Object.assign({ t: +(performance.now() / 1000).toFixed(3), kind }, o || {})); } catch (e) {} };
      // 1. triggerLaw wrap
      if (GF && !GF.triggerLaw.__feelLog) {
        const orig = GF.triggerLaw.bind(GF);
        const w = function (opts) {
          const pkg = orig(opts);
          ev('triggerLaw', { damage: opts && opts.damage, finisher: !!(opts && opts.finisher), ko: !!(opts && opts.ko),
            hitStopFrames: pkg && pkg.hitStopFrames, slowMoT: GF.slowMoT });
          return pkg;
        };
        w.__feelLog = 1; GF.triggerLaw = w;
      }
      // 2. triggerHitStop wrap (bare function declaration => window property)
      try {
        const ths = window.triggerHitStop;
        if (typeof ths === 'function' && !ths.__feelLog) {
          const w = function (d, isPower) {
            let site = '';
            try { const st = new Error().stack || ''; const lines = st.split('\n').slice(2, 4).join(' | '); site = lines.slice(0, 220); } catch (e) {}
            ev('triggerHitStop', { dur: d, isPower: !!isPower, site });
            return ths.apply(this, arguments);
          };
          w.__feelLog = 1; window.triggerHitStop = w;
        }
      } catch (e) { ev('wrap-ths-error', { msg: String(e.message).slice(0, 120) }); }
      // 3. applyDamage wrap
      try {
        const ad = window.applyDamage;
        if (typeof ad === 'function' && !ad.__feelLog) {
          const w = function (opp, dmg, atk, move, fd) {
            const hpBefore = opp ? opp.hp : null;
            const r = ad.apply(this, arguments);
            ev('applyDamage', { dmg, move: move && move.name, power: move && move.power,
              hpBefore, hpAfter: opp ? opp.hp : null,
              atk: atk && ((atk.opts && atk.opts.name) || atk.name),
              vic: opp && ((opp.opts && opp.opts.name) || opp.name) });
            return r;
          };
          w.__feelLog = 1; window.applyDamage = w;
        }
      } catch (e) { ev('wrap-ad-error', { msg: String(e.message).slice(0, 120) }); }
      // 4. registerHit wrap
      try {
        const rh = window.registerHit;
        if (typeof rh === 'function' && !rh.__feelLog) {
          const w = function (attacker, move) {
            ev('registerHit', { move: move && move.name, atk: attacker && ((attacker.opts && attacker.opts.name) || attacker.name) });
            return rh.apply(this, arguments);
          };
          w.__feelLog = 1; window.registerHit = w;
        }
      } catch (e) { ev('wrap-rh-error', { msg: String(e.message).slice(0, 120) }); }
      // 5. slow-mo + trauma sampler
      let prevSlow = 0, peakTrauma = 0;
      setInterval(() => {
        try {
          const now = performance.now() / 1000;
          const sm = GF.slowMoT || 0;
          if (sm > 0 && prevSlow === 0) ev('slowmo-start', { slowMoT: +sm.toFixed(3) });
          if (sm === 0 && prevSlow > 0) ev('slowmo-end', {});
          prevSlow = sm;
          const tr = GF.trauma || 0;
          if (tr > 0.3 && tr > peakTrauma) { peakTrauma = tr; ev('trauma-peak', { trauma: +tr.toFixed(3) }); }
          if (tr < 0.05) peakTrauma = 0;
        } catch (e) {}
      }, 100);
      // 6. CONTROL: call triggerLaw directly — proves the wrap logs
      try { GF.triggerLaw({ damage: 100, finisher: false, ko: false }); } catch (e) { ev('control-error', { msg: String(e.message).slice(0, 120) }); }
      return { armed: true, eventsSoFar: F.events.length };
    });
    log('armed: ' + JSON.stringify(arm));
    process.env.BANNON_SKIP_SELECT = '1';
    let matchup = null;
    try { matchup = await selectAndFight(g, 'VIPER', 'BANNON'); } catch (e) { log('selectAndFight threw: ' + e.message); }
    log('matchup: ' + matchup);
    const chip = await waitFor(async () => safeEval(() => !!document.getElementById('bannonSeqSkipAll'), false), 30000, 'SKIP chip');
    if (chip) await safeEval(() => { window.__SEQ_SKIP_ALL = true; const c = document.getElementById('bannonSeqSkipAll'); if (c) c.click(); try { if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); } catch (e) {} return true; });
    await waitFor(async () => safeEval(() => { try { return new Function('return gameState')() === 'fight'; } catch (e) { return false; } }, false), 60000, 'fight');
    const snap = async (label) => {
      const s = await safeEval(() => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          return F.slice(0, 2).map((f) => ({ name: (f.opts && f.opts.name) || f.name, state: f.state,
            hp: f.hp, maxHp: f.maxHp, stamina: Math.round(f.stamina || 0),
            x: +((f.x || 0).toFixed(2)), z: +((f.z || 0).toFixed(2)),
            atk: f.attackData && f.attackData.name, hitConn: !!f.hitConnected, whiffed: !!f._whiffed }));
        } catch (e) { return [{ error: String(e.message).slice(0, 120) }]; }
      }, null);
      log(label + ' ' + JSON.stringify(s));
      return s;
    };
    const fire = async (move, label) => {
      const r = await safeEval((mv) => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          const a = F[0], v = F[1];
          if (!a || !v) return 'no fighters';
          // face the victim, close range, stop the victim blocking by clearing block state
          a.x = v.x - 1.0; a.z = v.z || 0; a.y = v.y;
          a.facing = 1; a.running = true;
          try { if (a.setFacing) a.setFacing(1); } catch (e) {}
          try { if (v.state === 'block') { v.state = 'idle'; v.stateTime = 0; } } catch (e) {}
          return a.startAttack(mv) ? 'fired' : 'refused state=' + a.state;
        } catch (e) { return 'err: ' + e.message; }
      }, 'eval timeout', move);
      log(label + ': ' + r);
    };
    await sleep(3000);
    await snap('T+3s');
    await fire(GORE, 'Gore #1');
    await sleep(12000);
    await snap('after Gore #1');
    await fire(GORE, 'Gore #2');
    await sleep(12000);
    await snap('after Gore #2');
    await fire(HEAVY, 'Heavy Straight');
    await sleep(12000);
    await snap('after Heavy');
    // CONTROL: direct applyDamage — if triggerLaw fires here, routing works and hits are the problem
    const ctrl = await safeEval((mv) => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const a = F[0], v = F[1];
        if (!a || !v) return 'no fighters';
        v.invuln = 0;
        window.applyDamage(v, 150, a, mv, false);
        return 'applied, vic hp=' + v.hp;
      } catch (e) { return 'err: ' + e.message; }
    }, 'eval timeout', GORE);
    log('direct applyDamage control: ' + ctrl);
    await sleep(5000);
    await snap('final');
    const feel = await safeEval(() => window.__FEEL, null);
    fs.writeFileSync(path.join(OUT, 'diag.json'), JSON.stringify({ url: DEPLOY_URL, matchup, feel, pageErrors }, null, 2));
    const evs = (feel && feel.events) || [];
    log('TOTAL EVENTS: ' + evs.length);
    for (const e of evs) log('EV ' + JSON.stringify(e));
  } catch (e) {
    log('DIAG ERROR: ' + (e && e.stack || e).slice(0, 800));
  } finally {
    try {
      const v = page.video();
      try { await page.close(); } catch (_) {}
      if (v) { videoPath = path.join(OUT, 'diag.webm'); await v.saveAs(videoPath); }
    } catch (e) { log('WARN video save failed: ' + String(e.message).slice(0, 120)); }
    try { await browser.close(); } catch (_) {}
  }
  console.log('DIAG DONE. out=' + OUT + ' video=' + videoPath);
  process.exit(0);
})().catch((e) => { console.error('DIAG CRASH: ' + (e && e.stack || e)); process.exit(2); });
