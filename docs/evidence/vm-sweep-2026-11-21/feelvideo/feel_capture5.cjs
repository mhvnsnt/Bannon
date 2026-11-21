#!/usr/bin/env node
// feel_capture5.cjs — FEEL-VIDEO lane v5. v4's finisher hit but did NOT KO
// (vicHp stayed 1): attempt 1's pin auto-clear timeout (25 s) fired 0.2 s
// after attempt 2 created its pin and killed it — a stale-timeout bug in MY
// script, so the hp restore rebuilt ~188 hp before the hit landed. v5 fixes
// the pin (the auto-clear only clears the pin it created, by generation)
// and also pins the victim's stamina at 0 so the CPU cannot start an attack
// mid-finisher (v4's attempt 2 froze at attackPhase 0.45 while BANNON was
// mid-SHOVEL-HOOK).
// filmed the whole match through the ENTRANCE camera (__camShot directed
// shots) because it never waited for the walkout to finish. v2 waits for
// the SKIP chip to disappear AND window.__camShot to clear before filming
// the fight, so the video shows the broadcast fight camera.
// Also fixes the finisher-KO: v1's hp=1 setup was undone within seconds by
// the engine's hp restore (exact mechanic unidentified — ~600 hp/s real),
// and BANNON reversed the retry. v2 pins hp=1 on a 100 ms interval (never
// resurrecting: only sets while hp>0), blocks reversals (_revCd/_revLock),
// and fires atomically in one evaluate. All staging is disclosed in HANDOFF.md.
//   --mode on|off   --out <dir>
const fs = require('fs');
const path = require('path');
const { selectAndFight, playMatch, sleep } = require('/home/ubuntu/bannon-playtest/tools/harness/harness_lib.cjs');

const DEPLOY_URL = process.env.BANNON_DEPLOY_URL || 'http://132.145.194.139/bannon/BANNON_v150.html';
const arg = (n, d) => { const i = process.argv.indexOf('--' + n); return i > 0 && process.argv[i + 1] ? process.argv[i + 1] : d; };
const MODE = arg('mode', 'on');
const OUT = arg('out', '/home/ubuntu/bannon-feelvideo/feel5_' + MODE + '_' + Date.now());
fs.mkdirSync(OUT, { recursive: true });
const T0 = Date.now();
const log = (m) => console.log('[' + ((Date.now() - T0) / 1000).toFixed(1) + 's] ' + m);

const GORE = { name: 'Gore', cat: 'STRIKE', limb: 'SHOULDER', traj: 'RUNNING',
  height: 'MID', power: 88, speed: 60, style: 'powerhouse', kind: 'strike',
  from: 'RUNNING', _loaded: true };
const VENOM = { name: 'VENOM STRIKE', cat: 'STRIKE', limb: 'RIGHT', traj: 'STRAIGHT',
  height: 'HIGH', power: 95, speed: 60, style: 'powerhouse', kind: 'strike' };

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
    window.__FEEL = { events: [], fps: [], raf: 0, rafT0: 0, gameSec: 0 };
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
  const safeEval = async (fn, fallback, arg2) => {
    try {
      return await Promise.race([
        arg2 === undefined ? page.evaluate(fn) : page.evaluate(fn, arg2),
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
  const beats = [];
  const beat = (m) => { beats.push({ t: +((Date.now() - T0) / 1000).toFixed(1), what: m }); log(m); };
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
    beat('booted, brick present');
    const arm = await safeEval((mode) => {
      const F = window.__FEEL;
      const GF = window.BANNON_GAMEFEEL;
      if (mode === 'off') GF.enabled = false;
      const ev = (kind, o) => { try { F.events.push(Object.assign({ t: +(performance.now() / 1000).toFixed(3), kind }, o || {})); } catch (e) {} };
      if (!GF.triggerLaw.__feelLog) {
        const orig = GF.triggerLaw.bind(GF);
        const w = function (opts) {
          const pkg = orig(opts);
          try {
            const Fs = (typeof fighters !== 'undefined') ? fighters : [];
            const a = Fs[0], v = Fs[1];
            ev('triggerLaw', { damage: opts && opts.damage, finisher: !!(opts && opts.finisher), ko: !!(opts && opts.ko),
              hitStopFrames: pkg && pkg.hitStopFrames,
              move: (a && a.attackData && a.attackData.name) || null,
              atk: (a && ((a.opts && a.opts.name) || a.name)) || null,
              vic: (v && ((v.opts && v.opts.name) || v.name)) || null, vicHp: v ? Math.round(v.hp) : null });
          } catch (e) {}
          return pkg;
        };
        w.__feelLog = 1; GF.triggerLaw = w;
      }
      try {
        const ths = window.triggerHitStop;
        if (typeof ths === 'function' && !ths.__feelLog) {
          const w = function (d, isPower) { ev('triggerHitStop', { dur: +(+d).toFixed(4) }); return ths.apply(this, arguments); };
          w.__feelLog = 1; window.triggerHitStop = w;
        }
      } catch (e) {}
      let prevSlow = 0, prevStop = 0, peakTrauma = 0;
      setInterval(() => {
        try {
          const now = performance.now() / 1000;
          const sm = GF.slowMoT || 0;
          if (sm > 0 && prevSlow === 0) ev('slowmo-start', { slowMoT: +sm.toFixed(3) });
          if (sm === 0 && prevSlow > 0) ev('slowmo-end', {});
          prevSlow = sm;
          let hs = 0; try { hs = new Function('return (typeof hitStop !== "undefined") ? hitStop : 0')(); } catch (e) {}
          if (hs > 0 && prevStop === 0) ev('hitstop-start', { secs: +hs.toFixed(3) });
          if (hs === 0 && prevStop > 0) ev('hitstop-end', {});
          prevStop = hs;
          const tr = GF.trauma || 0;
          if (tr > 0.3 && tr > peakTrauma) { peakTrauma = tr; ev('trauma-peak', { trauma: +tr.toFixed(3) }); }
          if (tr < 0.05) peakTrauma = 0;
        } catch (e) {}
      }, 50);
      setInterval(() => {
        try {
          const el = (performance.now() - F.rafT0) / 1000;
          F.fps.push({ t: +(performance.now() / 1000).toFixed(1), fps: +(F.raf / Math.max(0.001, el)).toFixed(2),
            gameSec: +F.gameSec.toFixed(2), dilation: +(F.gameSec / Math.max(0.001, el)).toFixed(3) });
        } catch (e) {}
      }, 10000);
      return { enabled: GF.enabled };
    }, null, MODE);
    beat('logger armed, GF enabled=' + (arm && arm.enabled));
    process.env.BANNON_SKIP_SELECT = '1';
    let matchup = null;
    try { matchup = await selectAndFight(g, 'VIPER', 'BANNON'); } catch (e) { beat('selectAndFight threw: ' + e.message); }
    beat('matchup: ' + matchup);
    // ── THE CAMERA FIX: click SKIP, then wait for the walkout to actually
    //    finish — the SKIP chip gone AND __camShot cleared. v1 skipped this
    //    wait and filmed the whole match through the entrance camera. ──
    const chip = await waitFor(async () => safeEval(() => !!document.getElementById('bannonSeqSkipAll'), false), 30000, 'SKIP chip');
    if (chip) {
      await safeEval(() => { window.__SEQ_SKIP_ALL = true; const c = document.getElementById('bannonSeqSkipAll'); if (c) c.click(); try { if (window.BANNON_WALKOUT && window.BANNON_WALKOUT.skip) window.BANNON_WALKOUT.skip(); } catch (e) {} return true; });
      beat('SKIP chip clicked');
    } else beat('no SKIP chip appeared in 30s');
    const camState = async () => safeEval(() => {
      const chipGone = !document.getElementById('bannonSeqSkipAll');
      let shot = null;
      try { const s = window.__camShot; shot = s ? { w: +s.w.toFixed(3) } : null; } catch (e) { shot = { err: 1 }; }
      let gs = null; try { gs = new Function('return gameState')(); } catch (e) {}
      return { chipGone, shot, gameState: gs };
    }, null);
    const settleStart = Date.now();
    let settled = false;
    for (let i = 0; i < 90 && !settled; i++) {
      await sleep(2000);
      const cs = await camState();
      if (i % 8 === 0) beat('camera settle poll: ' + JSON.stringify(cs));
      if (cs && cs.chipGone && (!cs.shot || cs.shot.w <= 0.001)) settled = true;
    }
    beat('camera settled: ' + settled + ' after ' + ((Date.now() - settleStart) / 1000).toFixed(0) + 's');
    await sleep(3000);
    try { await page.screenshot({ path: path.join(OUT, 'camera-settled.png'), timeout: 60000 }); beat('shot camera-settled.png'); } catch (e) { beat('WARN settled screenshot failed'); }
    const bellWall = Date.now();
    beat('fight filming starts (video t=' + ((bellWall - videoStartWall) / 1000).toFixed(1) + 's)');
    const snap = async (label) => {
      const s = await safeEval(() => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          return F.slice(0, 2).map((f) => ({ name: (f.opts && f.opts.name) || f.name, state: f.state,
            hp: Math.round(f.hp), x: +((f.x || 0).toFixed(2)), atk: f.attackData && f.attackData.name }));
        } catch (e) { return [{ error: String(e.message).slice(0, 120) }]; }
      }, null);
      beat(label + ' ' + JSON.stringify(s));
    };
    const fire = async (move, label) => {
      const r = await safeEval((mv) => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          const a = F[0], v = F[1];
          if (!a || !v) return 'no fighters';
          // v3: keep the action at ring center — the broadcast camera tracks
          // midX, and near the ropes it ends up behind an arena pillar.
          if (Math.abs(v.x) > 1.2) { v.x = 0.5; v.z = 0; }
          a.x = v.x - 1.0; a.z = v.z || 0; a.y = v.y;
          a.facing = 1; a.running = true;
          try { if (a.setFacing) a.setFacing(1); } catch (e) {}
          try { if (v.state === 'block') { v.state = 'idle'; v.stateTime = 0; } } catch (e) {}
          return a.startAttack(mv) ? 'fired' : 'refused state=' + a.state;
        } catch (e) { return 'err: ' + e.message; }
      }, 'eval timeout', move);
      beat(label + ': ' + r + ' (video t=' + ((Date.now() - videoStartWall) / 1000).toFixed(1) + 's)');
      return r;
    };
    // Phase B FIRST (v4) — finisher-KO with hp pin + reversal block. Fire
    // ONCE per attempt, then poll up to 25 s for the slow-mo WITHOUT
    // re-firing: v3 re-fired every 8 s while VIPER was still in 'attack',
    // resetting attackPhase to 0 each time so the strike never landed.
    beat('phase B: finisher-KO (fire once, wait for the hit)');
    const slowSeen = async () => safeEval(() => (window.__FEEL.events || []).some((e) => e.kind === 'slowmo-start'), false);
    const atkState = async () => safeEval(() => {
      try {
        const F = (typeof fighters !== 'undefined') ? fighters : [];
        const a = F[0], v = F[1];
        return { aState: a && a.state, aPhase: a && a.attackPhase != null ? +a.attackPhase.toFixed(2) : null,
          aAtk: a && a.attackData && a.attackData.name, vHp: v ? Math.round(v.hp) : null, vState: v && v.state };
      } catch (e) { return { error: 1 }; }
    }, null);
    for (let attempt = 1; attempt <= 3; attempt++) {
      if (await slowSeen()) break;
      // Only fire when the attacker is NOT mid-attack (else the re-fire
      // resets attackPhase and the strike never lands — the v3 failure).
      const st0 = await atkState();
      if (st0 && st0.aState === 'attack') {
        beat('finisher attempt ' + attempt + ': attacker still mid-attack (' + JSON.stringify(st0) + ') — waiting for idle');
        const idle = await waitFor(async () => { const s = await atkState(); return s && s.aState !== 'attack'; }, 25000, 'attacker idle');
        if (!idle) { beat('attacker never left attack state — abandoning finisher attempts'); break; }
      }
      const setup = await safeEval((mv) => {
        try {
          const F = (typeof fighters !== 'undefined') ? fighters : [];
          const a = F[0], v = F[1];
          if (!a || !v) return 'no fighters';
          if (v.hp <= 0) return 'victim already KO';
          v.hp = 1; v.hpPerm = Math.max(v.hpPerm || 0, (v.maxHp || 10000) * 0.92);
          v._revCd = 10; v._revLock = 10; v.stamina = 0;
          v.state = 'idle'; v.stateTime = 0; v.vx = 0; v.vz = 0;
          v.x = 0.5; v.z = 0;
          try { if (a.state === 'down' || a.state === 'stumble') { a.state = 'idle'; a.stateTime = 0; } } catch (e) {}
          a.x = -0.5; a.z = 0; a.y = v.y;
          a.facing = 1; a.running = true;
          try { if (a.setFacing) a.setFacing(1); } catch (e) {}
          const ok = a.startAttack(mv);
          // Pin (generation-guarded): hold the victim at 1 hp AND 0 stamina
          // (0 stamina = the CPU cannot start an attack mid-finisher).
          // The auto-clear only clears THIS generation's pin — v4's stale
          // timeout from attempt 1 killed attempt 2's pin.
          if (window.__hpPin) clearInterval(window.__hpPin);
          if (window.__hpPinTO) clearTimeout(window.__hpPinTO);
          const gen = (window.__hpPinGen = (window.__hpPinGen || 0) + 1);
          window.__hpPin = setInterval(() => {
            try {
              if (window.__hpPinGen !== gen) { clearInterval(window.__hpPin); return; }
              const Fs = (typeof fighters !== 'undefined') ? fighters : [];
              const vv = Fs[1];
              if (!vv) { clearInterval(window.__hpPin); return; }
              if (vv.hp <= 0) { clearInterval(window.__hpPin); return; }
              vv.hp = 1; vv.stamina = 0; vv._revCd = 10; vv._revLock = 10;
            } catch (e) {}
          }, 50);
          window.__hpPinTO = setTimeout(() => {
            try { if (window.__hpPinGen === gen && window.__hpPin) clearInterval(window.__hpPin); } catch (e) {}
          }, 25000);
          return ok ? 'fired, hp+stam pinned' : 'refused state=' + a.state;
        } catch (e) { return 'err: ' + e.message; }
      }, 'eval timeout', VENOM);
      beat('finisher attempt ' + attempt + ': ' + setup + ' (video t=' + ((Date.now() - videoStartWall) / 1000).toFixed(1) + 's)');
      // Poll for the slow-mo (or the attacker finishing) for up to 25 s.
      for (let w = 0; w < 25; w++) {
        await sleep(1000);
        if (await slowSeen()) break;
        if (w % 5 === 4) beat('finisher wait ' + (w + 1) + 's: ' + JSON.stringify(await atkState()));
      }
      await snap('after finisher attempt ' + attempt);
      beat('slow-mo seen: ' + (await slowSeen()));
      if (await slowSeen()) { await sleep(6000); break; }
    }
    // Phase A — scripted heavies: Gore x2 (after the finisher; the post-KO
    // reset leaves both fighters around 55% hp and the match continues).
    const gs = await safeEval(() => { try { return new Function('return gameState')(); } catch (e) { return null; } }, null);
    beat('gameState after phase B: ' + gs);
    if (gs === 'fight') {
      beat('phase A: Gore x2');
      await fire(GORE, 'Gore #1');
      await sleep(6000);
      await fire(GORE, 'Gore #2');
      await sleep(6000);
      await snap('after Gores');
      beat('phase C: organic play 15s');
      await playMatch(page, 15, () => {});
      await snap('final');
    }
    await sleep(4000);
    const feel = await safeEval(() => ({ events: window.__FEEL.events, fps: window.__FEEL.fps,
      timeOrigin: performance.timeOrigin, raf: window.__FEEL.raf, gameSec: +window.__FEEL.gameSec.toFixed(2) }), null);
    const toVideoT = (perfSec) => +(((feel.timeOrigin + perfSec * 1000) - videoStartWall) / 1000).toFixed(2);
    const events = (feel.events || []).map((e) => Object.assign({}, e, { videoT: toVideoT(e.t) }));
    fs.writeFileSync(path.join(OUT, 'feel5_' + MODE + '.json'), JSON.stringify({
      url: DEPLOY_URL, mode: MODE, matchup, videoStartWall, timeOrigin: feel.timeOrigin,
      bellVideoT: +((bellWall - videoStartWall) / 1000).toFixed(2),
      cameraSettled: settled, fps: feel.fps, raf: feel.raf, gameSec: feel.gameSec, beats, pageErrors, events,
    }, null, 2));
    beat('events: ' + events.length + ' | slow-mo: ' + events.filter((e) => e.kind === 'slowmo-start').length +
      ' | triggerLaw: ' + events.filter((e) => e.kind === 'triggerLaw').length);
    for (const e of events) log('EV videoT=' + e.videoT + 's ' + JSON.stringify(e));
  } catch (e) {
    beat('CAPTURE ERROR: ' + (e && e.stack || e).slice(0, 800));
  } finally {
    try {
      const v = page.video();
      try { await page.close(); } catch (_) {}
      if (v) { videoPath = path.join(OUT, 'feel5_' + MODE + '_full.webm'); await v.saveAs(videoPath); }
    } catch (e) { log('WARN video save failed: ' + String(e.message).slice(0, 120)); }
    try { await browser.close(); } catch (_) {}
  }
  console.log('CAPTURE DONE mode=' + MODE + ' out=' + OUT + ' video=' + videoPath);
  process.exit(0);
})().catch((e) => { console.error('CAPTURE CRASH: ' + (e && e.stack || e)); process.exit(2); });
