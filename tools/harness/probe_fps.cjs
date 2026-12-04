#!/usr/bin/env node
// probe_fps.cjs — FEEL-VIDEO lane: measure the REAL render fps + game-time
// rate of the deployed game on this VM, and prove the feel-event logger
// sees triggerLaw calls. Run detached; prints a short summary + JSON.
const fs = require('fs');
const path = require('path');
const { selectAndFight, sleep } = require('/home/ubuntu/bannon-playtest/tools/harness/harness_lib.cjs');

const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || 'http://132.145.194.139/bannon/BANNON_v150.html';
const OUT = process.argv[2] || '/home/ubuntu/bannon-feelvideo/probe_' + Date.now();
fs.mkdirSync(OUT, { recursive: true });
const T0 = Date.now();
const log = (m) => console.log('[' + ((Date.now() - T0) / 1000).toFixed(1) + 's] ' + m);

const GORE = { name: 'Gore', cat: 'STRIKE', limb: 'SHOULDER', traj: 'RUNNING',
  height: 'MID', power: 88, speed: 60, style: 'powerhouse', kind: 'strike',
  from: 'RUNNING', _loaded: true };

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
  const videoStartWall = Date.now();
  const ctx = await browser.newContext({
    viewport: { width: 390, height: 844 }, deviceScaleFactor: 1, hasTouch: true, isMobile: true,
    recordVideo: { dir: path.join(OUT, 'video'), size: { width: 390, height: 844 } },
  });
  const page = await ctx.newPage();
  await page.addInitScript(() => {
    window.PROC_CEILING_MS = 300000;
    window.PROC_STALL_MS = 30000;
    // fps + game-clock sampler, installed before game code runs
    window.__FEEL = { raf: 0, rafT0: 0, gameSec: 0, lastDtSeen: 0, events: [], samples: [] };
    (function tick() {
      const F = window.__FEEL;
      if (!F.rafT0) F.rafT0 = performance.now();
      F.raf++;
      try { if (typeof window.__lastDt === 'number') F.gameSec += window.__lastDt; } catch (e) {}
      requestAnimationFrame(tick);
    })();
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
    log('nav committed');
    await sleep(5000);
    const loaderDone = await waitFor(async () => safeEval(() => {
      const el = document.getElementById('bootScreen') || document.getElementById('loadScreen') ||
                 document.querySelector('.boot, #boot, #splash');
      const vis = el && el.offsetParent !== null;
      const txt = document.body ? document.body.innerText : '';
      return !vis && !/loading move clips|loading\s+\d+%/i.test(txt);
    }, false), 300000, 'loader');
    log('loader done: ' + loaderDone);
    const gf = await waitFor(async () => safeEval(() => !!window.BANNON_GAMEFEEL, false), 300000, 'BANNON_GAMEFEEL brick');
    log('gamefeel brick present: ' + gf);
    const stats = await safeEval(() => window.BANNON_GAMEFEEL ? window.BANNON_GAMEFEEL.stats() : null, null);
    log('GF stats: ' + JSON.stringify(stats));
    // Arm the feel-event logger: wrap triggerLaw + poll slowMoT/trauma/hitStop.
    await safeEval(() => {
      const F = window.__FEEL;
      const GF = window.BANNON_GAMEFEEL;
      if (GF && !GF.triggerLaw.__feelLog) {
        const orig = GF.triggerLaw.bind(GF);
        const w = function (opts) {
          const pkg = orig(opts);
          try {
            const F2 = (typeof fighters !== 'undefined') ? fighters : [];
            const a = F2[0], v = F2[1];
            F.events.push({ t: +(performance.now() / 1000).toFixed(3),
              kind: 'triggerLaw', damage: opts && opts.damage, finisher: !!(opts && opts.finisher),
              ko: !!(opts && opts.ko), hitStopFrames: pkg && pkg.hitStopFrames,
              slowMoT: GF.slowMoT,
              move: (a && a.attackData && a.attackData.name) || null,
              atk: (a && ((a.opts && a.opts.name) || a.name)) || null,
              vic: (v && ((v.opts && v.opts.name) || v.name)) || null,
              vicHp: v ? v.hp : null });
          } catch (e) {}
          return pkg;
        };
        w.__feelLog = 1; GF.triggerLaw = w;
      }
      // 100 ms sampler: slow-mo windows + trauma peaks + hit-stop windows
      let prevSlow = 0, prevStop = 0, peakTrauma = 0;
      setInterval(() => {
        try {
          const now = performance.now() / 1000;
          const sm = GF.slowMoT || 0;
          if (sm > 0 && prevSlow === 0) F.events.push({ t: +now.toFixed(3), kind: 'slowmo-start', slowMoT: +sm.toFixed(3) });
          if (sm === 0 && prevSlow > 0) F.events.push({ t: +now.toFixed(3), kind: 'slowmo-end' });
          prevSlow = sm;
          let hs = 0; try { hs = new Function('return (typeof hitStop !== "undefined") ? hitStop : 0')(); } catch (e) {}
          if (hs > 0 && prevStop === 0) F.events.push({ t: +now.toFixed(3), kind: 'hitstop-start', secs: +hs.toFixed(3) });
          if (hs === 0 && prevStop > 0) F.events.push({ t: +now.toFixed(3), kind: 'hitstop-end' });
          prevStop = hs;
          const tr = GF.trauma || 0;
          if (tr > peakTrauma) { peakTrauma = tr; if (tr > 0.3) F.events.push({ t: +now.toFixed(3), kind: 'trauma-peak', trauma: +tr.toFixed(3) }); }
          if (tr < 0.05) peakTrauma = 0;
        } catch (e) {}
      }, 100);
      return true;
    });
    log('feel logger armed');
    process.env.BANNON_SKIP_SELECT = '1';
    let matchup = null;
    try { matchup = await selectAndFight(g, 'VIPER', 'BANNON'); } catch (e) { log('selectAndFight threw: ' + e.message); }
    log('matchup: ' + matchup);
    // skip entrances
    const chip = await waitFor(async () => safeEval(() => !!document.getElementById('bannonSeqSkipAll'), false), 30000, 'SKIP chip');
    if (chip) {
      await safeEval(() => { window.__SEQ_SKIP_ALL = true; const c = document.getElementById('bannonSeqSkipAll'); if (c) c.click(); try { if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); } catch (e) {} return true; });
      log('entrances skipped');
    }
    await waitFor(async () => safeEval(() => { try { return new Function('return gameState')() === 'fight'; } catch (e) { return false; } }, false), 60000, 'gameState fight');
    await sleep(3000);
    // fps sample loop: 90 s, one sample per 10 s
    const samples = [];
    for (let i = 0; i < 9; i++) {
      await sleep(10000);
      const s = await safeEval(() => {
        const F = window.__FEEL;
        const el = (performance.now() - F.rafT0) / 1000;
        return { raf: F.raf, elapsedReal: +el.toFixed(1), fps: +(F.raf / Math.max(0.001, el)).toFixed(2),
          gameSec: +F.gameSec.toFixed(2), dilation: el > 0 ? +(F.gameSec / el).toFixed(3) : null,
          events: F.events.length };
      }, null);
      samples.push(s);
      log('sample ' + (i + 1) + ': ' + JSON.stringify(s));
      if (i === 2) {
        // fire one Gore mid-probe to prove triggerLaw logging works
        const fired = await safeEval((gore) => {
          try {
            const F = (typeof fighters !== 'undefined') ? fighters : [];
            const a = F[0], v = F[1];
            if (!a || !v) return 'no fighters';
            a.x = v.x - 1.1; a.y = v.y; a.z = v.z || 0;
            a.facing = 1; a.running = true;
            try { if (a.setFacing) a.setFacing(1); } catch (e) {}
            return a.startAttack(gore) ? 'fired' : 'refused state=' + a.state;
          } catch (e) { return 'err: ' + e.message; }
        }, 'eval timeout', GORE);
        log('Gore fired: ' + fired);
      }
    }
    const feel = await safeEval(() => ({ events: window.__FEEL.events, raf: window.__FEEL.raf, gameSec: +window.__FEEL.gameSec.toFixed(2) }), null);
    fs.writeFileSync(path.join(OUT, 'probe.json'), JSON.stringify({ url: DEPLOY_URL, matchup, samples, feel, pageErrors, videoStartWall }, null, 2));
    log('feel events: ' + JSON.stringify((feel && feel.events) || []));
  } catch (e) {
    log('PROBE ERROR: ' + (e && e.stack || e).slice(0, 800));
  } finally {
    try {
      const v = page.video();
      try { await page.close(); } catch (_) {}
      if (v) { videoPath = path.join(OUT, 'probe.webm'); await v.saveAs(videoPath); }
    } catch (e) { log('WARN video save failed: ' + String(e.message).slice(0, 120)); }
    try { await browser.close(); } catch (_) {}
  }
  console.log('PROBE DONE. out=' + OUT + ' video=' + videoPath);
  process.exit(0);
})().catch((e) => { console.error('PROBE CRASH: ' + (e && e.stack || e)); process.exit(2); });
