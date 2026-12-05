// playtest_custom.cjs — custom-mechanics verification (lane (d), INTERNAL PROOF ONLY).
// Adapts the combat lane's playtest_k26.cjs: same boot/menu/select flow, same
// instrumentation, same phone conditions (412x915, 2x CPU throttle, 375 KB/s),
// video recording. What is NEW here: the custom-mechanics phases —
//   STUN  knock P1 down -> yellow gauge appears, mash shrinks it, LB rises
//         only once clear, no rise while stunned.
//   DAZE  knock P1 down while rocked -> purple gauge, 2.2x clock, groggy 3s
//         + 0.6x move after rising.
//   GROUND down + clear -> X = up-kick (opp hp drops via registerHit),
//         B = leg-grab trip (opp goes down), stick = crawl (position moves).
//   METERS momentum gains 1.5x below 50 (in-page __momGain + a landed hit).
//   TAUNTS D-pad tap cycles 4 (kit entry changes each tap), LT + D-pad = 5th.
//   CUT   repeated head strikes grow _cutValue; a low override threshold
//         deterministically sets isBleeding (+ "BUSTED OPEN!" announce).
// DEPLOY (run once, before launch — one SSH call):
//   mkdir -p /var/www/bannon-k26-test/custom-test
//   cd /var/www/bannon-k26-test/custom-test
//   for d in assets data tools docs; do [ -e ../$d ] && ln -s ../$d $d; done
//   # + symlink any other top-level dir the engine loads from (check the
//   # parent dir listing first); then copy the patched engine in:
//   scp -o ProxyCommand="nc -X connect -x 198.19.0.1:3128 %h %p" \
//     patched/BANNON_v150.html ubuntu@132.145.194.139:/var/www/bannon-k26-test/custom-test/
//   Served at http://132.145.194.139/bannon-k26-test/custom-test/BANNON_v150.html
//   (no nginx change — a subdir of the existing /bannon-k26-test/ alias).
//   Disk is 99% full: this deploy adds ~9 MB (HTML + symlinks), no asset copy.
// LAUNCH GATE: mem avail > 4 GB SUSTAINED and no other lane running a browser.
//   Check with: free -m | awk 'NR==2{print $7}'  (twice, a minute apart)
//   and: ps aux | grep -i chrom | grep -v grep   (must be empty).
// Run on the Oracle VM: NODE_PATH=/dev/shm/bannon-pw/node_modules node playtest_custom.cjs
// Env: BANNON_URL, OUT_DIR, BANNON_CHROMIUM, BANNON_NO_VIDEO.
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://132.145.194.139/bannon-k26-test/custom-test/BANNON_v150.html';
const OUT = process.env.OUT_DIR || path.join(__dirname, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
fs.mkdirSync(path.join(OUT, 'video'), { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

function INSTRUMENT(){
  window.__RP = { frames: 0, t0: 0, last: 0, dts: [], stalls: [], errors: [], warns: [],
                  throws: [], updateCalls: 0, ctxLost: [], ctxRestored: [], hb: 0 };
  const S = window.__RP;
  (function tick(){
    const now = performance.now();
    if (S.last){
      const dt = now - S.last;
      S.dts.push(dt);
      if (dt > 250) S.stalls.push({ atSec: +((now - S.t0)/1000).toFixed(2), ms: Math.round(dt) });
    } else S.t0 = now;
    S.last = now; S.frames++; S.hb++;
    requestAnimationFrame(tick);
  })();
  const oe = console.error, ow = console.warn;
  console.error = function(){ try{ S.errors.push(String([].slice.call(arguments).join(' ')).slice(0,200)); }catch(e){} return oe.apply(console, arguments); };
  console.warn  = function(){ try{ S.warns.push(String([].slice.call(arguments).join(' ')).slice(0,200)); }catch(e){} return ow.apply(console, arguments); };
  addEventListener('error', e => { try{ S.throws.push({ where:'window.onerror', msg: String((e && e.message) || e).slice(0,200) }); }catch(_){} });
  addEventListener('unhandledrejection', e => { try{ S.throws.push({ where:'unhandledrejection', msg: String((e && e.reason) || e).slice(0,200) }); }catch(_){} });
}

function PROBE(){
  try{
    const out = { t: 0 };
    try{ out.t = +((performance.now() - window.__RP.t0)/1000).toFixed(1); }catch(e){}
    try{ out.gs = new Function('return gameState')(); }catch(e){ out.gs = null; }
    try{ out.bootGone = !document.getElementById('bootScreen'); }catch(e){ out.bootGone = null; }
    try{ out.bootPct = (window.BOOT && window.BOOT.pct != null) ? Math.round(window.BOOT.pct) : null; }catch(e){}
    try{ out.bootPhase = (window.BOOT && window.BOOT.phase) || null; }catch(e){}
    try{
      const cs = document.getElementById('charSelect');
      out.selectOpen = !!(cs && cs.classList.contains('show'));
    }catch(e){}
    try{ out.roster = (window.ROSTER_ALL ? window.ROSTER_ALL() : []).map(c => c.name); }catch(e){ out.roster = null; }
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      out.fighters = F.slice(0, 2).map(f => {
        try{
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
                   x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3),
                   hp: (f.hp != null) ? +f.hp.toFixed(1) : null,
                   momentum: (f.momentum != null) ? +f.momentum.toFixed(1) : null,
                   stamina: (f.stamina != null) ? +f.stamina.toFixed(1) : null,
                   ragdoll: !!f.ragdoll, maxHp: f.maxHp,
                   rockedT: (f.rockedT != null) ? +f.rockedT.toFixed(2) : null,
                   down: !!(f.isDown && f.isDown()),
                   cutValue: f._cutValue || 0, bleeding: !!f.isBleeding,
                   groggyT: +((f._groggyT||0).toFixed(2)),
                   tauntKit: f._tauntKit ? { up: f._tauntKit.up && (f._tauntKit.up.label || f._tauntKit.up.clip),
                     left: f._tauntKit.left && (f._tauntKit.left.label || f._tauntKit.left.clip),
                     right: f._tauntKit.right && (f._tauntKit.right.label || f._tauntKit.right.clip),
                     down: f._tauntKit.down && (f._tauntKit.down.label || f._tauntKit.down.clip) } : null };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{ out.custom = window.BANNON_CUSTOM ? window.BANNON_CUSTOM.stats() : null; }catch(e){ out.custom = { err: 1 }; }
    try{
      // The gauge rings are fixed-position SVGs (z-index 9200, 46px) — count
      // how many are currently displayed.
      out.gaugesVisible = [...document.querySelectorAll('svg')].filter(s => {
        const cs = getComputedStyle(s);
        return cs.position === 'fixed' && cs.zIndex === '9200' && cs.display !== 'none';
      }).length;
    }catch(e){ out.gaugesVisible = null; }
    try{ out.atkCounts = window.__ATK ? { rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length, ann: window.__ATK.ann.length, mash: window.__ATK.mash.length } : null; }catch(e){}
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; }catch(e){}
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
}

function TOUCH_UI(){
  try{
    const out = [];
    const seen = new Set();
    document.querySelectorAll('*').forEach(el => {
      const id = (el.id || '').toLowerCase(), cls = String(el.className || '').toLowerCase();
      const txt = String(el.textContent || '').trim().slice(0, 24);
      if (/stick|joy|dodge|light|heavy|finisher|strike|grab|btn|button|pad|ctl|control|run\b|mod\b|special|zone|taunt|jab|cross|kick|block/.test(id + ' ' + cls + ' ' + txt.toLowerCase())){
        const r = el.getBoundingClientRect();
        if (r.width < 8 || r.height < 8) return;
        const key = (el.id || '') + '|' + cls.slice(0,40) + '|' + Math.round(r.x) + ',' + Math.round(r.y);
        if (seen.has(key)) return; seen.add(key);
        const cs = getComputedStyle(el);
        out.push({ tag: el.tagName, id: el.id, cls: String(el.className).slice(0,50), txt,
                   x: Math.round(r.x), y: Math.round(r.y), w: Math.round(r.width), h: Math.round(r.height),
                   visible: cs.display !== 'none' && cs.visibility !== 'hidden' });
      }
    });
    return out.slice(0, 80);
  }catch(e){ return { err: String(e.message).slice(0,120) }; }
}

(async () => {
  const { chromium } = require('playwright');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const log = [];
  const say = (m) => { log.push({ t: t(), what: m }); console.log('[' + t() + 's] ' + m); };
  const probes = [];
  const pageErrors = [], failedReqs = [];
  let pageCrashed = false;
  const checks = {};
  let menuAt = null, selectAt = null, fightAt = null;
  let p1name = 'STING', p2name = 'LOCOMOTIVE';
  const flush = (phase) => {
    try{
      const report = { phase, menuAt, selectAt, fightAt, p1name, p2name, checks, log, probes, pageErrors, failedReqs,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
      fs.writeFileSync(path.join(OUT, 'custom_report.json'), JSON.stringify(report, null, 1));
      say('report flushed (' + phase + ', ' + probes.length + ' probes)');
    }catch(e){ say('FLUSH FAILED: ' + String(e.message).slice(0, 100)); }
  };

  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox',
           '--autoplay-policy=no-user-gesture-required',
           '--disable-dev-shm-usage', '--js-flags=--max-old-space-size=2048']
  });
  const ctx = await browser.newContext({
    viewport: { width: 412, height: 915 },
    isMobile: true, hasTouch: true, deviceScaleFactor: 1,
    ...(process.env.BANNON_NO_VIDEO ? {} : { recordVideo: { dir: path.join(OUT, 'video'), size: { width: 412, height: 915 } } })
  });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  await CDP.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: 375000, uploadThroughput: 125000 });
  await CDP.send('Emulation.setCPUThrottlingRate', { rate: 2 });
  page.on('pageerror', e => pageErrors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200) }));
  page.on('crash', () => { say('PAGE CRASH EVENT at ' + t() + 's'); pageErrors.push({ t: t(), msg: 'PAGE CRASH EVENT' }); pageCrashed = true; setTimeout(() => { try{ flush('crash-abort'); }catch(e){} say('ABORT: page crashed — run stopped (see custom_report.json)'); process.exit(2); }, 3000); });
  page.on('requestfailed', r => failedReqs.push({ t: t(), url: r.url().slice(-90), err: (r.failure()||{}).errorText || '' }));
  page.on('response', r => { if (r.status() >= 400) failedReqs.push({ t: t(), url: r.url().slice(-90), err: 'HTTP ' + r.status() }); });
  await page.addInitScript(INSTRUMENT);

  const shot = async (name) => {
    try {
      const { data } = await Promise.race([
        CDP.send('Page.captureScreenshot', { format: 'png' }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout 30s')), 30000)),
      ]);
      fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
      return true;
    } catch (e) { say('SHOT FAILED ' + name); return false; }
  };
  const probe = async () => {
    try {
      return await Promise.race([
        page.evaluate(PROBE),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_30s')), 30000)),
      ]);
    } catch (e) { return { t: t(), probeTimeout: true }; }
  };
  const sample = async (label) => { const p = await probe(); p.label = label; probes.push(p); return p; };
  const touchDrag = async (x0, y0, dx, dy, holdMs) => {
    const steps = 8;
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x: x0, y: y0, id: 1 }] });
    for (let i = 1; i <= steps; i++){
      const x = Math.round(x0 + dx * i / steps), y = Math.round(y0 + dy * i / steps);
      await CDP.send('Input.dispatchTouchEvent', { type: 'touchMove', touchPoints: [{ x, y, id: 1 }] });
      await sleep(60);
    }
    await sleep(holdMs);
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
  };
  const touchTap = async (x, y) => {
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x, y, id: 1 }] });
    await sleep(90);
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
  };
  const tapCtl = async (ctl) => { if (!ctl) return false; await touchTap(ctl.x + ctl.w / 2, ctl.y + ctl.h / 2); return true; };

  // PHASE 0: boot to menu.
  say('phase0: goto ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
  await sleep(8000);
  await shot('boot-00.png');
  for (let i = 0; i < 48; i++) {
    await sleep(5000);
    const p = await sample('boot');
    if (p.bootGone && p.gs === 'menu') { menuAt = t(); say('MENU READY at ' + menuAt + 's'); break; }
    if (i % 6 === 5) say('still booting at ' + t() + 's: pct=' + p.bootPct + ' phase=' + p.bootPhase + ' gs=' + p.gs);
  }
  if (!menuAt) say('MENU NEVER READY in 240s');
  await shot('menu.png');
  const brickCheck = await page.evaluate(() => {
    try{
      const C = window.BANNON_CUSTOM ? window.BANNON_CUSTOM.stats() : null;
      return { custom: !!window.BANNON_CUSTOM, stats: C,
               k26: !!window.BANNON_K26_COMBAT, momGain: typeof window.__momGain,
               registerHit: typeof window.__registerHit };
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('BRICK: ' + JSON.stringify(brickCheck).slice(0, 600));
  checks.BRICK = !!(brickCheck.custom && brickCheck.stats && brickCheck.stats.hooks &&
    brickCheck.stats.hooks.update && brickCheck.stats.hooks.exit && brickCheck.stats.hooks.move2d &&
    brickCheck.stats.hooks.mash && brickCheck.stats.hooks.taunts && brickCheck.k26);
  flush('menu');

  // PHASE 1: select screen — P1 STING, P2 LOCOMOTIVE (fall back like k26).
  say('tapping btnFight');
  try { await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); }); }
  catch (e) { say('BTNFIGHT TAP FAILED: ' + String(e.message).slice(0, 120)); }
  for (let i = 0; i < 24; i++) {
    await sleep(2500);
    const p = await sample('select-wait');
    if (p.selectOpen) { selectAt = t(); say('SELECT open at ' + selectAt + 's'); break; }
  }
  if (!selectAt) say('SELECT DID NOT OPEN in 60s');
  await shot('select-00.png');
  const rosterP = await sample('select-roster');
  const roster = Array.isArray(rosterP.roster) ? rosterP.roster : [];
  say('ROSTER n=' + roster.length + ' has STING=' + roster.includes('STING') + ' LOCOMOTIVE=' + roster.includes('LOCOMOTIVE') + ' BANNON=' + roster.includes('BANNON'));
  if (!roster.includes('STING')) { p1name = 'LOCOMOTIVE'; p2name = 'BANNON'; say('STING not on roster — falling back to LOCOMOTIVE/BANNON'); }
  if (!roster.includes(p2name)) { p2name = 'BANNON'; say('P2 fallback to BANNON'); }
  checks.ROSTER = roster.includes(p1name) && roster.includes(p2name);
  const pick = await page.evaluate(([a, b]) => {
    const out = {};
    try {
      const card = (name) => [...document.querySelectorAll('#csRoster .csCard')]
        .find(el => { const nm = el.querySelector('.nm'); return nm && nm.textContent.trim() === name; });
      const p1plate = document.getElementById('csPlateP1');
      if (p1plate) p1plate.click();
      const c1 = card(a);
      out.p1Card = !!c1;
      if (c1) c1.click();
      const p2plate = document.getElementById('csPlateP2');
      if (p2plate) p2plate.click();
      const c2 = card(b);
      out.p2Card = !!c2;
      if (c2) c2.click();
      out.plates = {
        p1: (document.getElementById('csPlateP1') || {}).textContent || '',
        p2: (document.getElementById('csPlateP2') || {}).textContent || ''
      };
    } catch (e) { out.err = String(e.message).slice(0, 120); }
    return out;
  }, [p1name, p2name]).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('PICK: ' + JSON.stringify(pick).slice(0, 400));
  for (let i = 0; i < 18; i++) {
    await sleep(5000);
    const p = await sample('select-preview-wait');
    const f0 = (p.fighters || [])[0] || {};
    if (f0.hp != null) break;
  }
  await shot('select-p1.png');
  flush('select');

  // PHASE 2: start the match.
  say('pressing FIGHT (csStart tap)');
  try { await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); }); }
  catch (e) { say('CSSTART TAP FAILED: ' + String(e.message).slice(0, 120)); }
  for (let i = 0; i < 48; i++) {
    await sleep(2500);
    const p = await sample('fight-wait');
    if (p.gs === 'fight') { fightAt = t(); say('FIGHT state at ' + fightAt + 's'); break; }
    if (i % 8 === 7) say('fight wait ' + t() + 's gs=' + p.gs);
  }
  if (!fightAt) say('FIGHT STATE NEVER REACHED in 120s');
  await shot('fight-00.png');
  flush('fight-start');

  // PHASE 3: touch UI + instrumentation. P2's AI is OFF (the custom checks
  // need a controlled opponent); P2 still takes hits and can be knocked down.
  const ui = await page.evaluate(TOUCH_UI).catch(e => ({ err: String(e.message).slice(0,120) }));
  fs.writeFileSync(path.join(OUT, 'touch_ui.json'), JSON.stringify(ui, null, 1));
  const findCtl = (re) => {
    if (!Array.isArray(ui)) return null;
    const m = c => re.test((c.id + ' ' + c.cls + ' ' + c.txt).toLowerCase());
    return ui.find(c => c.tag === 'BUTTON' && m(c)) || ui.find(m);
  };
  const stick = findCtl(/stick|joy/) || (Array.isArray(ui) ? ui.find(c => c.txt === '' && c.w > 90 && c.h > 90 && c.y > 500 && c.x < 150) : null);
  const btnJab = findCtl(/jab/) || findCtl(/light/);
  const btnCross = findCtl(/cross/) || findCtl(/heavy/);
  const btnKick = findCtl(/kick/);
  const btnGrab = findCtl(/grab/);
  const btnZone = findCtl(/zone/);
  const btnRun = findCtl(/run/);
  const taunts = Array.isArray(ui) ? ui.filter(c => /taunt/.test((c.id + ' ' + c.cls + ' ' + c.txt).toLowerCase())) : [];
  // The taunt cluster is a D-pad: up = topmost button, left/right/down by position.
  const tauntUp = taunts.length >= 4 ? [...taunts].sort((a, b) => a.y - b.y)[0] : (taunts[0] || null);
  say('controls: stick=' + JSON.stringify(stick) + ' jab=' + JSON.stringify(btnJab) +
      ' cross=' + JSON.stringify(btnCross) + ' kick=' + JSON.stringify(btnKick) + ' grab=' + JSON.stringify(btnGrab) +
      ' zone=' + JSON.stringify(btnZone) + ' run=' + JSON.stringify(btnRun) + ' taunts=' + taunts.length);
  const atk = await page.evaluate(() => {
    window.__ATK = { rh: [], dmg: [], ann: [], mash: [] };
    const A = window.__ATK;
    const nm = f => (f && f.opts && f.opts.name) || (f && f.name) || '?';
    let rhW = false, dmgW = false, annW = false, mashW = false;
    try {
      if (typeof announce === 'function' && !announce.__atkW) {
        const o = announce;
        const w = function (text, sub, opts) { A.ann.push({ t: +((performance.now()) / 1000).toFixed(1), text: String(text || '').slice(0, 80), sub: String(sub || '').slice(0, 40) }); return o.call(this, text, sub, opts); };
        w.__atkW = 1; announce = w; annW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.registerHit === 'function' && !window.registerHit.__atkW) {
        const o = window.registerHit;
        const w = function (attacker, move) {
          A.rh.push({ t: +((performance.now()) / 1000).toFixed(1), who: nm(attacker), move: move && move.name, gf: !!(move && move._groundFight) });
          return o.call(this, attacker, move);
        };
        w.__atkW = 1; window.registerHit = w; rhW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.applyDamage === 'function' && !window.applyDamage.__atkW) {
        const o = window.applyDamage;
        const w = function (target, amount, attacker, move, direct) { A.dmg.push({ t: +((performance.now()) / 1000).toFixed(1), target: nm(target), amt: Math.round(amount * 10) / 10, from: nm(attacker), move: move && move.name }); return o.call(this, target, amount, attacker, move, direct); };
        w.__atkW = 1; window.applyDamage = w; dmgW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.__stunMash === 'function' && !window.__stunMash.__atkW) {
        const o = window.__stunMash;
        const w = function (f) { A.mash.push({ t: +((performance.now()) / 1000).toFixed(1), who: nm(f) }); return o.call(this, f); };
        w.__atkW = 1; window.__stunMash = w; mashW = true;
      }
    } catch (e) {}
    let aiOff = false;
    try { const fs = (typeof fighters !== 'undefined') ? fighters : null; if (fs && fs[1]) { fs[1].updateAI = function () {}; aiOff = true; } } catch (e) {}
    return { wrapped: { registerHit: rhW, applyDamage: dmgW, announce: annW, stunMash: mashW }, aiOff };
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('INSTRUMENT: ' + JSON.stringify(atk));
  try {
    await page.evaluate(() => {
      const btns = [...document.querySelectorAll('button')];
      const skip = btns.find(b => /SKIP ENTRANCES/i.test(b.textContent || ''));
      if (skip) skip.click();
    });
  } catch (e) { say('SKIP BUTTON CLICK FAILED: ' + String(e.message).slice(0, 100)); }
  for (let i = 0; i < 12; i++) {
    await sleep(5000);
    const p = await probe();
    const fs = p.fighters || [];
    if (fs.length >= 2 && fs[0].state !== 'entering' && fs[1].state !== 'entering') { say('entrances done at +' + ((i + 1) * 5) + 's'); break; }
    if (i === 11) say('entrances NOT done after 60s (proceeding anyway)');
  }
  await shot('after-skip.png');
  flush('instrument');

  // ── shared helpers ────────────────────────────────────────────────────────
  const atkBase = async () => page.evaluate(() => window.__ATK ? { rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length, ann: window.__ATK.ann.length, mash: window.__ATK.mash.length } : null).catch(() => null);
  const atkNew = async (b) => b ? page.evaluate((bb) => ({ rh: window.__ATK.rh.slice(bb.rh), dmg: window.__ATK.dmg.slice(bb.dmg), ann: window.__ATK.ann.slice(bb.ann), mash: window.__ATK.mash.slice(bb.mash) }), b).catch(() => null) : null;
  const stunOf = async () => {
    const p = await probe();
    const c = (p.custom && p.custom.live && p.custom.live[0]) || {};
    return { stunT: c.stunT, stunMax: c.stunMax, daze: c.daze, groggyT: c.groggyT,
             down: c.down, state: (p.fighters || [])[0] && (p.fighters || [])[0].state,
             gauges: p.gaugesVisible, counts: p.custom && p.custom.counts, probe: p };
  };
  const knockP1 = async (rocked) => {
    const r = await page.evaluate((rk) => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        const f = fs && fs[0];
        if (!f) return { err: 'no fighters[0]' };
        if (rk) f.rockedT = 2.0;
        if (typeof f.triggerKnockdown === 'function') f.triggerKnockdown(1, 1.0);
        else { f.ragdoll = true; f.state = 'down'; }
        return { state: f.state, ragdoll: !!f.ragdoll };
      }catch(e){ return { err: String(e.message).slice(0, 100) }; }
    }, !!rocked).catch(e => ({ err: String(e.message).slice(0, 100) }));
    await sleep(2000);
    return r;
  };
  const placeAtGap = async (gap) => {
    await page.evaluate((g) => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        if (fs[0]){ fs[0].x = -g / 2; fs[0].z = 0; }
        if (fs[1]){ fs[1].x = g / 2; fs[1].z = 0; }
      }catch(e){}
    }, gap).catch(() => {});
    await sleep(1000);
  };
  const resetFighters = async () => {
    await page.evaluate(() => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        for (const f of fs){
          f.state = 'idle'; f.stateTime = 0; f.ragdoll = false;
          f.downStage = 0; f.getupStage = 0; f.downRest = 0; f._groundT = 0;
          f.downTimer = 0; f._customStun = null; f._groggyT = 0; f._lbRise = false;
          f.grappling = false; f.grabTarget = null; f.grappleStage = 0;
          f.grabbedBy = null; f._k26Play = null; f.rockedT = 0;
        }
        if (fs[0]){ fs[0].x = -0.6; fs[0].z = 0; }
        if (fs[1]){ fs[1].x = 0.6; fs[1].z = 0; }
      }catch(e){}
    }).catch(() => {});
    await sleep(1500);
  };
  const waitUp = async (label, maxS) => {
    for (let i = 0; i < (maxS || 30) / 2; i++) {
      const p = await probe();
      const f0 = (p.fighters || [])[0] || {};
      if ((f0.state === 'idle' || f0.state === 'walk' || f0.state === 'running') && !f0.ragdoll) return true;
      await sleep(2000);
    }
    say(label + ': P1 still down after ' + (maxS || 30) + 's — resetting');
    await resetFighters();
    return false;
  };

  // ── PHASE 4: STUN ─────────────────────────────────────────────────────────
  say('PHASE STUN: knock P1 down (not rocked)');
  await resetFighters();
  const kd = await knockP1(false);
  say('STUN knockdown: ' + JSON.stringify(kd));
  const s0 = await stunOf();
  say('STUN init: stunT=' + s0.stunT + ' max=' + s0.stunMax + ' daze=' + s0.daze + ' gauges=' + s0.gauges + ' state=' + s0.state);
  await shot('stun-gauge.png');
  checks.STUN_GAUGE = (s0.stunT != null && s0.stunT > 0 && s0.daze === false && (s0.gauges || 0) >= 1);
  // Mash: 10 real jab-button taps, then compare the clock against the
  // time-only drain (10 taps x 0.14s = 1.4s extra drain, minus ~2s of time).
  const tBefore = s0.stunT;
  const mashBase = await atkBase();
  for (let i = 0; i < 10; i++){ await tapCtl(btnJab); await sleep(180); }
  const s1 = await stunOf();
  const mashNew = await atkNew(mashBase);
  const mashCount = (mashNew && mashNew.mash.length) || 0;
  say('STUN mash: stunT ' + tBefore + ' -> ' + s1.stunT + ' (__stunMash calls=' + mashCount + ')');
  checks.STUN_MASH = mashCount >= 5 && (s1.stunT == null || tBefore == null || (tBefore - s1.stunT) > 0.5);
  // LB while still stunned must NOT rise (if the clock already cleared from
  // mashing, re-knock for this sub-check).
  let sMid = s1;
  if (sMid.stunT == null || sMid.stunT <= 0){
    await resetFighters();
    await knockP1(false);
    sMid = await stunOf();
    say('STUN re-knock for LB-blocked check: stunT=' + sMid.stunT);
  }
  await tapCtl(btnZone);
  await sleep(1500);
  const s2 = await stunOf();
  say('STUN LB-while-stunned: still down=' + s2.down + ' state=' + s2.state + ' stunT=' + s2.stunT);
  checks.STUN_LB_BLOCKED = !!(s2.down && s2.stunT > 0);
  // Wait for the clock to clear (mash it down), then LB must rise.
  for (let i = 0; i < 12; i++){
    const s = await stunOf();
    if (s.stunT == null || s.stunT <= 0) break;
    await tapCtl(btnJab); await sleep(200);
  }
  const s3 = await stunOf();
  say('STUN cleared: stunT=' + s3.stunT + ' down=' + s3.down);
  await tapCtl(btnZone);
  await sleep(2000);
  const s4 = await stunOf();
  say('STUN LB-after-clear: down=' + s4.down + ' state=' + s4.state);
  checks.STUN_LB_RISE = !s4.down || s4.state === 'getup';
  await shot('stun-risen.png');
  await waitUp('post-stun', 20);
  flush('stun');

  // ── PHASE 5: DAZE ─────────────────────────────────────────────────────────
  say('PHASE DAZE: knock P1 down while rocked');
  await resetFighters();
  await knockP1(true);
  const d0 = await stunOf();
  say('DAZE init: stunT=' + d0.stunT + ' max=' + d0.stunMax + ' daze=' + d0.daze + ' gauges=' + d0.gauges);
  await shot('daze-gauge.png');
  checks.DAZE = !!(d0.daze && d0.stunMax != null && s0.stunMax != null && d0.stunMax > s0.stunMax * 1.8);
  // Drain (mash) + LB rise -> groggy.
  for (let i = 0; i < 20; i++){
    const s = await stunOf();
    if (s.stunT == null || s.stunT <= 0) break;
    await tapCtl(btnJab); await sleep(200);
  }
  await tapCtl(btnZone);
  await sleep(2000);
  const d1 = await stunOf();
  say('DAZE after LB rise: down=' + d1.down + ' groggyT=' + d1.groggyT);
  checks.DAZE_GROGGY = (d1.groggyT != null && d1.groggyT > 1.5);
  // Groggy move check: a stick drag while groggy should move P1 slower than
  // a drag at full speed. Measure displacement over a fixed 2s drag, then
  // again after the groggy wears off (3s) — the second drag must cover
  // clearly more ground. (Approximate: the engine's walk speed dominates the
  // noise, so the check is directional, not exact.)
  const dragDisp = async () => {
    const p0 = await probe(); const f0 = (p0.fighters || [])[0] || {};
    if (stick) await touchDrag(stick.x + stick.w / 2, stick.y + stick.h / 2, 40, 0, 2000);
    await sleep(500);
    const p1 = await probe(); const f1 = (p1.fighters || [])[0] || {};
    return Math.hypot((f1.x || 0) - (f0.x || 0), (f1.z || 0) - (f0.z || 0));
  };
  const dispGroggy = await dragDisp();
  await sleep(4000); // groggy (3s) wears off
  const dispNormal = await dragDisp();
  say('DAZE groggy drag: groggy disp=' + dispGroggy.toFixed(2) + 'm normal disp=' + dispNormal.toFixed(2) + 'm');
  checks.DAZE_SLOW = dispNormal > dispGroggy * 1.2;
  await waitUp('post-daze', 20);
  flush('daze');

  // ── PHASE 6: GROUND FIGHTING ──────────────────────────────────────────────
  say('PHASE GROUND: down + clear, then strike / trip / crawl');
  await resetFighters();
  await placeAtGap(0.8);
  await knockP1(false);
  // Mash the stun clear (real taps), with a bounded wait.
  for (let i = 0; i < 15; i++){
    const s = await stunOf();
    if (s.stunT == null || s.stunT <= 0) break;
    await tapCtl(btnJab); await sleep(200);
  }
  const g0 = await stunOf();
  say('GROUND ready: down=' + g0.down + ' stunT=' + g0.stunT);
  checks.GROUND_READY = !!(g0.down && (g0.stunT == null || g0.stunT <= 0));
  // X = up-kick: registerHit with a _groundFight move + P2 hp drop.
  const gBase = await atkBase();
  const pBefore = await probe();
  const hpBefore = (pBefore.fighters || [])[1] && (pBefore.fighters || [])[1].hp;
  await tapCtl(btnJab);
  await sleep(2500);
  const gNew = await atkNew(gBase);
  const pAfter = await probe();
  const hpAfter = (pAfter.fighters || [])[1] && (pAfter.fighters || [])[1].hp;
  const gfHit = (gNew && gNew.rh.filter(r => r.gf)) || [];
  say('GROUND strike: gf registerHit=' + JSON.stringify(gfHit) + ' P2 hp ' + hpBefore + '->' + hpAfter);
  checks.GROUND_STRIKE = !!(gfHit.length && gfHit[0].move === 'UPPERCUT FROM THE MAT' && hpAfter != null && hpBefore != null && hpAfter < hpBefore);
  await shot('ground-strike.png');
  // B = leg-grab trip: P2 goes down.
  await sleep(1000); // ground-fight cooldown is 0.5s
  const tBase = await atkBase();
  await tapCtl(btnGrab);
  await sleep(2500);
  const tNew = await atkNew(tBase);
  const pTrip = await probe();
  const p2down = (pTrip.fighters || [])[1] && (pTrip.fighters || [])[1].down;
  const gfTrip = (tNew && tNew.rh.filter(r => r.gf)) || [];
  say('GROUND trip: gf registerHit=' + JSON.stringify(gfTrip) + ' P2 down=' + p2down);
  checks.GROUND_TRIP = !!(gfTrip.length && gfTrip[0].move === 'LEG-GRAB TRIP' && p2down);
  await shot('ground-trip.png');
  // Crawl: P1 is still down (reset P2 standing first so the trip doesn't
  // confuse the position check), then drag the stick and measure movement.
  await page.evaluate(() => {
    try{
      const fs = (typeof fighters !== 'undefined') ? fighters : [];
      const f2 = fs && fs[1];
      if (f2){ f2.state = 'idle'; f2.stateTime = 0; f2.ragdoll = false; f2.x = 1.5; f2.z = 0; }
    }catch(e){}
  }).catch(() => {});
  await sleep(1000);
  const c0 = await probe(); const cf0 = (c0.fighters || [])[0] || {};
  if (stick){
    for (let i = 0; i < 4; i++) await touchDrag(stick.x + stick.w / 2, stick.y + stick.h / 2, 40, 0, 1500);
  }
  await sleep(1000);
  const c1 = await probe(); const cf1 = (c1.fighters || [])[0] || {};
  const crawlDisp = Math.hypot((cf1.x || 0) - (cf0.x || 0), (cf1.z || 0) - (cf0.z || 0));
  const crawlFrames = (c1.custom && c1.custom.counts && c1.custom.counts.crawlFrames) || 0;
  say('GROUND crawl: disp=' + crawlDisp.toFixed(3) + 'm crawlFrames=' + crawlFrames);
  checks.GROUND_CRAWL = crawlDisp > 0.05 && crawlFrames > 0;
  await shot('ground-crawl.png');
  await resetFighters();
  flush('ground');

  // ── PHASE 7: METERS ───────────────────────────────────────────────────────
  say('PHASE METERS: __momGain rule + a landed hit below 50');
  const mom = await page.evaluate(() => {
    try{
      const g = window.__momGain;
      if (typeof g !== 'function') return { err: 'no __momGain' };
      return { below50: g({ momentum: 20 }, 10), at49: g({ momentum: 49 }, 10),
               at50: g({ momentum: 50 }, 10), above: g({ momentum: 80 }, 10) };
    }catch(e){ return { err: String(e.message).slice(0, 100) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('METERS __momGain: ' + JSON.stringify(mom));
  checks.METERS_RULE = mom.below50 === 15 && mom.at49 === 15 && mom.at50 === 10 && mom.above === 10;
  // A real hit below 50 momentum: set P1 momentum to 20, land a jab, read
  // the gain (hit path: base 5 x 1.5 = 7.5, plus combo +4 x 1.5 = 6 if a
  // combo is running — so the check is gain > 5, i.e. boosted, not exact).
  await resetFighters();
  await placeAtGap(0.9);
  await page.evaluate(() => { try{ const fs = fighters; if (fs && fs[0]) fs[0].momentum = 20; }catch(e){} }).catch(() => {});
  const m0 = await probe(); const mom0 = (m0.fighters || [])[0] && (m0.fighters || [])[0].momentum;
  await tapCtl(btnJab);
  await sleep(3000);
  const m1 = await probe(); const mom1 = (m1.fighters || [])[0] && (m1.fighters || [])[0].momentum;
  say('METERS real hit: momentum ' + mom0 + ' -> ' + mom1);
  checks.METERS_HIT = (mom1 != null && mom0 != null && (mom1 - mom0) > 5);
  flush('meters');

  // ── PHASE 8: TAUNTS 4+1 ───────────────────────────────────────────────────
  say('PHASE TAUNTS: tap-cycle 4, LT + direction = 5th');
  await resetFighters();
  await waitUp('pre-taunt', 15);
  // Kit snapshot: the 5 up-taunts the brick computed for P1.
  const kit5 = await page.evaluate(() => {
    try{
      const fs = (typeof fighters !== 'undefined') ? fighters : [];
      const f = fs && fs[0];
      if (!f || !window.BANNON_CUSTOM) return { err: 'no fighter/brick' };
      const k = window.BANNON_CUSTOM.kit5Of(f);
      return { up: (k.up || []).map(e => e.label || e.clip), down: (k.down || []).map(e => e.label || e.clip) };
    }catch(e){ return { err: String(e.message).slice(0, 100) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('TAUNTS kit5 up: ' + JSON.stringify(kit5.up));
  checks.TAUNTS_KIT5 = !!(kit5.up && kit5.up.length === 5 && new Set(kit5.up).size === 5);
  // Tap up 4x quickly (real taunt-button taps): the kit entry must change
  // each time (slots 1-4), and the 4 entries must be distinct.
  const seenClips = [];
  for (let i = 0; i < 4; i++){
    await tapCtl(tauntUp);
    await sleep(600);
    const p = await probe();
    const kit = (p.fighters || [])[0] && (p.fighters || [])[0].tauntKit;
    seenClips.push(kit && kit.up);
    await sleep(400);
  }
  say('TAUNTS cycle: ' + JSON.stringify(seenClips));
  checks.TAUNTS_CYCLE = seenClips.length === 4 && new Set(seenClips).size === 4 &&
    seenClips[0] === (kit5.up && kit5.up[0]);
  // LT + up = 5th: hold RUN via the engine's own heldBtns (the brick reads
  // heldBtns['run'] — the touch RUN button sets the same flag; a real
  // two-finger hold is flaky under CDP, so this instruments the same input).
  await page.evaluate(() => { try{ window.heldBtns = window.heldBtns || {}; window.heldBtns['run'] = true; }catch(e){} }).catch(() => {});
  await tapCtl(tauntUp);
  await sleep(800);
  const ltP = await probe();
  const ltKit = (ltP.fighters || [])[0] && (ltP.fighters || [])[0].tauntKit;
  await page.evaluate(() => { try{ if (window.heldBtns) window.heldBtns['run'] = false; }catch(e){} }).catch(() => {});
  say('TAUNTS LT+up: ' + (ltKit && ltKit.up) + ' (expect ' + (kit5.up && kit5.up[4]) + ')');
  checks.TAUNTS_LT5 = !!(ltKit && ltKit.up === (kit5.up && kit5.up[4]));
  await shot('taunt-5th.png');
  flush('taunts');

  // ── PHASE 9: CUT VALUE ────────────────────────────────────────────────────
  say('PHASE CUT: head strikes grow _cutValue; low threshold bleeds');
  await resetFighters();
  // Deterministic check first: lower the threshold override, then land head
  // strikes through the REAL applyDamage path (a STRIKE move at close range
  // via registerHit — the same path ground strikes use).
  await page.evaluate(() => { try{ window.CUSTOM_CUT_THRESHOLD = 50; }catch(e){} }).catch(() => {});
  await placeAtGap(0.7);
  const cutBase = await atkBase();
  let cutRead = null;
  for (let i = 0; i < 6; i++){
    const r = await page.evaluate(() => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        const f = fs && fs[0], o = fs && fs[1];
        if (!f || !o) return { err: 'no fighters' };
        const move = { name: 'HEAD STRIKE PROBE', cat: 'STRIKE', limb: 'RIGHT CROSS',
          traj: 'STRAIGHT', height: 'HIGH', power: 40, speed: 80 };
        if (typeof window.registerHit === 'function') window.registerHit(f, move);
        return { cut: o._cutValue || 0, bleeding: !!o.isBleeding, hp: o.hp };
      }catch(e){ return { err: String(e.message).slice(0, 100) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    cutRead = r;
    say('CUT strike ' + (i + 1) + ': ' + JSON.stringify(r));
    await sleep(1200);
    if (r.bleeding) break;
  }
  const cutNew = await atkNew(cutBase);
  const busted = (cutNew && cutNew.ann.filter(a => /BUSTED OPEN/i.test(a.text || ''))) || [];
  say('CUT final: ' + JSON.stringify(cutRead) + ' BUSTED OPEN announces=' + busted.length);
  checks.CUT_VALUE = !!(cutRead && cutRead.cut > 0);
  checks.CUT_BLEED = !!(cutRead && cutRead.bleeding && busted.length >= 1);
  await shot('cut-bleeding.png');
  await page.evaluate(() => { try{ delete window.CUSTOM_CUT_THRESHOLD; }catch(e){} }).catch(() => {});
  flush('cut');

  // ── VERDICT ───────────────────────────────────────────────────────────────
  const required = ['BRICK', 'ROSTER', 'STUN_GAUGE', 'STUN_MASH', 'STUN_LB_BLOCKED',
    'STUN_LB_RISE', 'DAZE', 'DAZE_GROGGY', 'GROUND_READY', 'GROUND_STRIKE',
    'GROUND_TRIP', 'GROUND_CRAWL', 'METERS_RULE', 'TAUNTS_KIT5', 'TAUNTS_CYCLE',
    'TAUNTS_LT5', 'CUT_VALUE', 'CUT_BLEED'];
  const optional = ['METERS_HIT', 'DAZE_SLOW'];
  const pass = required.filter(k => checks[k]);
  const fail = required.filter(k => !checks[k]);
  say('=== VERDICT: ' + pass.length + '/' + required.length + ' required PASS ===');
  say('FAIL: ' + JSON.stringify(fail));
  say('OPTIONAL: METERS_HIT=' + checks.METERS_HIT + ' DAZE_SLOW=' + checks.DAZE_SLOW);
  say('pageErrors=' + pageErrors.length + ' throws=' + JSON.stringify((await probe()).throws || 'n/a'));
  checks._verdict = fail.length === 0 ? 'PASS' : 'FAIL';
  checks._requiredPass = pass.length + '/' + required.length;
  flush('verdict');
  await browser.close();
  say('DONE in ' + t() + 's');
  process.exit(fail.length === 0 ? 0 : 1);
})().catch(e => { console.error('HARNESS FATAL: ' + (e && e.stack || e)); process.exit(3); });
