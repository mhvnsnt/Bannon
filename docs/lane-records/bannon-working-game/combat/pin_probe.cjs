// playtest_k26.cjs — 2K26 combat wiring verification (INTERNAL PROOF ONLY).
// Adapts the Locomotive match harness (playtest_loco.cjs, 8-run history):
// same boot/menu/select flow, same instrumentation, same phone conditions
// (412x915, 2x CPU throttle, 375 KB/s). What is NEW here:
//   - VIDEO recording (Playwright recordVideo) — the proof the parent asked for.
//   - SINGLE-CLIP EYE-CHECK: each of the 5 _WIN strikes + the powerbomb pair +
//     a reversal clip played on a real 2K26 GLB via BANNON_K26_COMBAT.playClip,
//     screenshotted at start/contact/end (the AnimIT axis-remap eye-check).
//   - STRIKES AT RANGE: pinned moves fired via startAttack at gap ~1.15
//     (beyond the old ~1.0 reach ceiling the shoulder-regex bug imposed).
//   - GRAPPLE MOCAP: verifies the K26 clips are the ones playing in the hold.
//   - PIN phase with the pins tick UNBLOCKED: a 3-count must declare a winner.
//   - TAPOUT attempt (best effort — the submission minigame is hard to drive).
// Deliberate differences from the loco harness:
//   - __tryReversal is NOT no-op'd: the once-per-attack fix is under test,
//     so reversals should be rare (~11% per attack), not ~95%.
//   - startPin is NOT no-op'd and the pins tick is only blocked during the
//     strike/grapple/finisher phases; the PIN phase unblocks it.
// Run on the Oracle VM: NODE_PATH=/dev/shm/bannon-pw/node_modules node playtest_k26.cjs
// PIN PROBE (a2): phases 0-3 + pin only, 90s pin window. Derived from playtest_k26.cjs.
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://132.145.194.139/bannon-k26-test/BANNON_v150.html';
const BARE = process.env.BANNON_BARE || 'http://132.145.194.139/bannon-k26-test/';
const OUT = process.env.OUT_DIR || path.join(__dirname, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
fs.mkdirSync(path.join(OUT, 'video'), { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));

const K26_WIN = ['K26_40_ATK_5D92D846_WIN', 'K26_40_ATK_A872E43D_WIN', 'K26_4662_ATK_17926A6C_WIN',
                 'K26_133_ATK_A4ABFD99_WIN', 'K26_11704_ATK_650300B7_WIN'];
const K26_EYE = [
  { name: 'K26_40_ATK_5D92D846_WIN', label: 'left-hook' },
  { name: 'K26_40_ATK_A872E43D_WIN', label: 'overhand-right' },
  { name: 'K26_4662_ATK_17926A6C_WIN', label: 'chop' },
  { name: 'K26_133_ATK_A4ABFD99_WIN', label: 'back-elbow' },
  { name: 'K26_11704_ATK_650300B7_WIN', label: 'sliding-clothesline' },
  { name: 'K26_50079_ATK_9E3A0591', label: 'powerbomb-lift' },
  { name: 'K26_50079_ATK_9E557391', label: 'powerbomb-deliver' },
  { name: 'K26_825_REV_FFD2E47A', label: 'kick-reversal' },
];
const PINNED_MOVES = ['SCORPIO HOOK', 'OVERHAND BOMB', 'LEAD ELBOW', 'Knife-Edge Chop', 'RUNNING SCORPIO LARIAT'];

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
          const ud = (f.model && f.model.userData) || {};
          let skinned = 0, visibleMeshes = 0, totalMeshes = 0;
          try{ if (f.model && f.model.traverse) f.model.traverse(x => { if (x.isSkinnedMesh) skinned++; if (x.isMesh){ totalMeshes++; if (x.visible) visibleMeshes++; } }); }catch(e){}
          let segVisible = 0;
          try{ if (f.seg && f.seg.traverse) f.seg.traverse(x => { if (x.isMesh && x.visible) segVisible++; }); }catch(e){}
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
                   x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3),
                   hp: (f.hp != null) ? +f.hp.toFixed(1) : null,
                   hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   skinned, visibleMeshes, totalMeshes,
                   modelVisible: f.model ? !!f.model.visible : null,
                   url: (f.modelUrl || '').split('/').pop() || null,
                   procSegVisible: (f.seg && f.seg.visible !== undefined) ? !!f.seg.visible : null,
                   procSegVisibleMeshes: segVisible,
                   clip: (f._clip && (f._clip.name || f._clip.id)) || (f.clip && (f.clip.name || f.clip.id)) || null,
                   k26Play: f._k26Play ? f._k26Play.clip && (f._k26Play.clip.name || f._k26Play.clip.id || '?') : null,
                   k26LastClip: f._k26LastClip || null,
                   grappling: !!f.grappling, grappleStage: (f.grappleStage != null) ? f.grappleStage : null,
                   grapplePos: f.grapplePos || null,
                   entering: !!f._entering,
                   momentum: (f.momentum != null) ? +f.momentum.toFixed(1) : null,
                   stamina: (f.stamina != null) ? +f.stamina.toFixed(1) : null,
                   ragdoll: !!f.ragdoll, maxHp: f.maxHp };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{
      const m = document.getElementById('subMeter');
      out.subActive = m ? !!m._subActive : null;
    }catch(e){ out.subActive = null; }
    try{ out.atkCounts = window.__ATK ? { sa: window.__ATK.sa.length, rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length, ann: window.__ATK.ann.length, win: window.__ATK.win.length } : null; }catch(e){}
    try{ out.k26 = window.BANNON_K26_COMBAT ? window.BANNON_K26_COMBAT.stats() : null; }catch(e){ out.k26 = { err: 1 }; }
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
      if (/stick|joy|dodge|light|heavy|finisher|strike|grab|btn|button|pad|ctl|control|run\b|mod\b|special/.test(id + ' ' + cls + ' ' + txt.toLowerCase())){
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
    return out.slice(0, 60);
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
  let pageCrashed = false; // run-8/9 lesson: a crashed page never recovers — abort, don't spin
  const checks = {};
  let menuAt = null, selectAt = null, fightAt = null;
  let p1name = 'STING', p2name = 'LOCOMOTIVE';
  const flush = (phase) => {
    try{
      const report = { phase, menuAt, selectAt, fightAt, p1name, p2name, checks, log, probes, pageErrors, failedReqs,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
      fs.writeFileSync(path.join(OUT, 'k26_report.json'), JSON.stringify(report, null, 1));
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
  page.on('crash', () => { say('PAGE CRASH EVENT at ' + t() + 's'); pageErrors.push({ t: t(), msg: 'PAGE CRASH EVENT' }); pageCrashed = true; setTimeout(() => { try{ flush('crash-abort'); }catch(e){} say('ABORT: page crashed — run stopped (see k26_report.json)'); process.exit(2); }, 3000); });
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
  // K26 brick presence check (before select — the brick loads with the page).
  const brickCheck = await page.evaluate(() => {
    try{
      return { k26: !!window.BANNON_K26_COMBAT,
        stats: window.BANNON_K26_COMBAT ? window.BANNON_K26_COMBAT.stats() : null,
        reachPatched: (function(){ try{ return !!(window.BANNON_REACH && window.BANNON_REACH.report); }catch(e){ return false; } })(),
        wired2k26: (function(){ try{ return window.BANNON_RETARGET && window.BANNON_RETARGET.status ? window.BANNON_RETARGET.status() : null; }catch(e){ return null; } })() };
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('BRICK: ' + JSON.stringify(brickCheck).slice(0, 600));
  checks.BRICK = !!(brickCheck.k26 && brickCheck.stats && brickCheck.stats.powerbombMocap && brickCheck.stats.resolverPinned && brickCheck.stats.wired2K26 && brickCheck.stats.reversalHooked);
  flush('menu');

  // PHASE 1: select screen — P1 STING (matches the Blender renders for the
  // side-by-side), P2 LOCOMOTIVE. Fall back to LOCOMOTIVE/BANNON if STING
  // is not on the roster.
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
  let prevP = null;
  for (let i = 0; i < 18; i++) {
    await sleep(5000);
    prevP = await sample('select-preview-wait');
    const f0 = (prevP.fighters || [])[0] || {};
    if (f0.hasModel && (f0.mapped || 0) >= 19 && (f0.skinned || 0) > 0) break;
    if (i % 3 === 2) say('preview still loading at +' + ((i + 1) * 5) + 's: hasModel=' + f0.hasModel + ' mapped=' + f0.mapped + ' skinned=' + f0.skinned + ' failed=' + f0.failed);
  }
  await shot('select-p1.png');
  prevP = await sample('select-preview');
  const pf0 = (prevP.fighters || [])[0] || {}, pf1 = (prevP.fighters || [])[1] || {};
  say('PREVIEW P1: ' + JSON.stringify(pf0).slice(0, 300));
  say('PREVIEW P2: ' + JSON.stringify(pf1).slice(0, 300));
  checks.PREVIEW = pf0.name === p1name && (pf0.skinned || 0) > 0 && (pf0.mapped || 0) >= 19 && pf0.procSegVisible !== true;
  say('PREVIEW check: ' + (checks.PREVIEW ? 'PASS' : 'FAIL'));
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

  // PHASE 3: touch UI + instrumentation. Same wraps as the loco harness, PLUS
  // a declareWinner wrap (the pin/tapout proof) and NO __tryReversal no-op
  // (the once-per-attack fix is under test) and NO startPin no-op (the pin
  // phase needs the real pin flow). The pins tick is blocked only during the
  // strike/grapple/finisher phases, via reassertPinsOff / releasePins.
  const ui = await page.evaluate(TOUCH_UI).catch(e => ({ err: String(e.message).slice(0,120) }));
  fs.writeFileSync(path.join(OUT, 'touch_ui.json'), JSON.stringify(ui, null, 1));
  const findCtl = (re) => {
    if (!Array.isArray(ui)) return null;
    const m = c => re.test((c.id + ' ' + c.cls + ' ' + c.txt).toLowerCase());
    return ui.find(c => c.tag === 'BUTTON' && m(c)) || ui.find(m);
  };
  const stick = findCtl(/stick|joy/) || (Array.isArray(ui) ? ui.find(c => c.txt === '' && c.w > 90 && c.h > 90 && c.y > 500 && c.x < 150) : null);
  const btnLight = findCtl(/light/);
  const btnHeavy = findCtl(/heavy/);
  const btnGrab = findCtl(/grab/);
  const btnFin = findCtl(/finisher|special/);
  say('controls: stick=' + JSON.stringify(stick) + ' light=' + JSON.stringify(btnLight) +
      ' heavy=' + JSON.stringify(btnHeavy) + ' grab=' + JSON.stringify(btnGrab) + ' fin=' + JSON.stringify(btnFin));
  const atk = await page.evaluate(() => {
    window.__ATK = { sa: [], rh: [], dmg: [], ann: [], win: [], rev: [] };
    const A = window.__ATK;
    const nm = f => (f && f.opts && f.opts.name) || (f && f.name) || '?';
    let saW = false, rhW = false, dmgW = false, annW = false, winW = false, revW = false;
    try {
      if (typeof announce === 'function' && !announce.__atkW) {
        const o = announce;
        const w = function (text, sub, opts) { A.ann.push({ t: +((performance.now()) / 1000).toFixed(1), text: String(text || '').slice(0, 80), sub: String(sub || '').slice(0, 40), kind: opts && opts.kind }); return o.call(this, text, sub, opts); };
        w.__atkW = 1; announce = w; annW = true;
      }
    } catch (e) {}
    try {
      const F = (typeof Fighter !== 'undefined') ? Fighter : null;
      if (F && F.prototype.startAttack && !F.prototype.startAttack.__atkW) {
        const o = F.prototype.startAttack;
        const w = function (mv) { const r = o.call(this, mv); A.sa.push({ t: +((performance.now()) / 1000).toFixed(1), who: nm(this), move: mv && mv.name, fin: !!(mv && mv._finisher), st: this.state, ok: !!r }); return r; };
        w.__atkW = 1; F.prototype.startAttack = w; saW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.registerHit === 'function' && !window.registerHit.__atkW) {
        const o = window.registerHit;
        const w = function (attacker, move) {
          A.rh.push({ t: +((performance.now()) / 1000).toFixed(1), who: nm(attacker), move: move && move.name, fin: !!(move && move._finisher), clip: attacker && attacker._k26LastClip || null });
          return o.call(this, attacker, move);
        };
        w.__atkW = 1; window.registerHit = w; rhW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.applyDamage === 'function' && !window.applyDamage.__atkW) {
        const o = window.applyDamage;
        const w = function (target, amount, attacker, move, direct) { A.dmg.push({ t: +((performance.now()) / 1000).toFixed(1), target: nm(target), amt: Math.round(amount * 10) / 10, from: nm(attacker), move: move && move.name, fin: !!(move && move._finisher) }); return o.call(this, target, amount, attacker, move, direct); };
        w.__atkW = 1; window.applyDamage = w; dmgW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.declareWinner === 'function' && !window.declareWinner.__atkW) {
        const o = window.declareWinner;
        const w = function (f) { A.win.push({ t: +((performance.now()) / 1000).toFixed(1), winner: nm(f) }); return o.call(this, f); };
        w.__atkW = 1; window.declareWinner = w; winW = true;
      }
    } catch (e) {}
    try {
      if (typeof window.__tryReversal === 'function' && !window.__tryReversal.__atkW) {
        const o = window.__tryReversal;
        const w = function (def) { const r = o.apply(this, arguments); A.rev.push({ t: +((performance.now()) / 1000).toFixed(1), def: nm(def), ok: !!r }); return r; };
        w.__atkW = 1; window.__tryReversal = w; revW = true;
      }
    } catch (e) {}
    let aiOff = false;
    try { const fs = (typeof fighters !== 'undefined') ? fighters : null; if (fs && fs[1]) { fs[1].updateAI = function () {}; aiOff = true; } } catch (e) {}
    return { wrapped: { startAttack: saW, registerHit: rhW, applyDamage: dmgW, announce: annW, declareWinner: winW, tryReversal: revW }, aiOff };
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
    if (fs.length >= 2 && !fs[0].entering && !fs[1].entering) { say('entrances done at +' + ((i + 1) * 5) + 's'); break; }
    if (i === 11) say('entrances NOT done after 60s (proceeding anyway)');
  }
  await shot('after-skip.png');
  flush('instrument');

  // K26 residency probe: how many of the 150 baked clips are resident after
  // BANNON_WARM ran at match start? The warm is async (6 concurrent fetches
  // at 375 KB/s behind the rest of the combat+roster set), so POLL for it
  // like the model load — run 2 probed at 193s and found 112/150, run 1
  // probed at 323s and found 150/150. An eye-check clip that is not resident
  // yet fails its first play, which is a harness-timing artifact, not an
  // engine failure.
  let poolResidency = { pool: 150, resident: 0 };
  for (let i = 0; i < 30; i++) {
    poolResidency = await page.evaluate(() => {
      try{
        const C = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips : {};
        const pool = window.BANNON_K26_COMBAT ? window.BANNON_K26_COMBAT.clipPool() : [];
        return { pool: pool.length, resident: pool.filter(n => !!C[n]).length };
      }catch(e){ return { err: String(e.message).slice(0, 120) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    if ((poolResidency.resident || 0) >= 140) break;
    if (i % 6 === 5) say('warm still loading at +' + ((i + 1) * 5) + 's: ' + poolResidency.resident + '/' + poolResidency.pool);
    await sleep(5000);
  }
  say('POOL RESIDENCY: ' + JSON.stringify(poolResidency));
  checks.WARM = (poolResidency.resident || 0) >= 140;
  const residency = await page.evaluate((names) => {
    try{
      const C = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips : {};
      const res = names.filter(n => !!C[n]);
      const warm = window.BANNON_WARM ? window.BANNON_WARM.stats() : null;
      return { resident: res.length, total: names.length, missing: names.filter(n => !C[n]).slice(0, 10), warm };
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }, K26_WIN.concat(K26_EYE.map(e => e.name))).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('RESIDENCY (13 sampled clips): ' + JSON.stringify(residency).slice(0, 400));

  const resetFighter = async (label) => {
    const r = await page.evaluate(() => {
      try {
        const fs = (typeof fighters !== 'undefined') ? fighters : null;
        const f = fs && fs[0];
        if (!f) return { err: 'no fighters[0]' };
        const was = f.state, wasGrap = !!f.grappling;
        f.state = 'idle'; f.stateTime = 0; f.ragdoll = false;
        f.downStage = 0; f.getupStage = 0; f.downRest = 0; f._groundT = 0;
        f.downTimer = 0; f._pinBy = null; f._pinTarget = null;
        f.grappling = false; f.grabTarget = null; f.grappleStage = 0;
        f.grabbedBy = null; f._k26Play = null;
        const f2 = fs && fs[1];
        if (f2) { f2.grabbedBy = null; if (f2.state === 'grabbed') { f2.state = 'idle'; f2.stateTime = 0; } f2.grappling = false; f2.grabTarget = null; f2._k26Play = null; }
        return { was, wasGrap, now: f.state };
      } catch (e) { return { err: String(e.message).slice(0, 80) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 80) }));
    say(label + ': fighter reset via evaluate: ' + JSON.stringify(r));
    checks._recovered = (checks._recovered || 0) + 1;
    return r;
  };
  const waitUp = async (label, maxS) => {
    let recovered = false;
    for (let i = 0; i < (maxS || 30) / 2; i++) {
      const p = await probe();
      const f0 = (p.fighters || [])[0] || {};
      if ((f0.state === 'idle' || f0.state === 'walk' || f0.state === 'running') && !f0.grappling) {
        if (i > 0) say(label + ': P1 back up after ' + (i * 2) + 's (was down)');
        return true;
      }
      if (i === 5 && !recovered) {
        recovered = true;
        await resetFighter(label + ': P1 STUCK (' + f0.state + ', grappling=' + f0.grappling + ') —');
      }
      await sleep(2000);
    }
    say(label + ': P1 still down after ' + (maxS || 30) + 's — proceeding anyway');
    return false;
  };
  const pinsOff = async () => {
    await page.evaluate(() => { try { const m = document.getElementById('subMeter'); if (m) m._subActive = true; } catch (e) {} }).catch(() => {});
  };
  const pinsOn = async () => {
    await page.evaluate(() => { try { const m = document.getElementById('subMeter'); if (m) m._subActive = false; } catch (e) {} }).catch(() => {});
  };
  const distOf = async () => {
    const q = await page.evaluate(() => {
      const fs = (typeof fighters !== 'undefined') ? fighters : [];
      const f0 = fs[0] || {}, f1 = fs[1] || {};
      return { f0: { x: f0.x, z: f0.z, state: f0.state, hp: f0.hp }, f1: { x: f1.x, z: f1.z, state: f1.state, hp: f1.hp } };
    }).catch(() => ({ f0: {}, f1: {} }));
    const { f0, f1 } = q;
    return { d: Math.hypot((f0.x || 0) - (f1.x || 0), (f0.z || 0) - (f1.z || 0)), f0, f1 };
  };
  const closeRange = async (target) => {
    const want = target || 1.0;
    if (!stick) return null;
    const cx = stick.x + stick.w / 2, cy = stick.y + stick.h / 2;
    for (let i = 0; i < 20; i++) {
      const { d, f0, f1 } = await distOf();
      if (i === 0 || f0.state === 'down' || d < want) {
        say('closeRange iter ' + i + ': gap=' + d.toFixed(2) + ' P1=' + f0.state + ' P2=' + (f1.state || '?'));
      }
      if (d < want) return d;
      if (f0.state === 'down') return d;
      const dx = (f1.x - f0.x), dz = (f1.z - f0.z);
      const mag = Math.hypot(dx, dz) || 1;
      await touchDrag(cx, cy, Math.round(30 * dx / mag), Math.round(30 * dz / mag), 300);
      await sleep(300);
    }
    const { d } = await distOf();
    return d;
  };
  // placeAtGap: set both fighters' positions DIRECTLY at the requested gap
  // (ring center, facing each other). closeRange walks via touchDrag — under
  // heavy VM load each drag iteration takes ~20s and 20 iterations can't hit
  // a tight gap (run 6: chop target 0.40, settled 0.74 after 447s, gap GREW).
  // Direct x/z placement is proven by the grapple reposition (runs 4b/6).
  const placeAtGap = async (gap) => {
    await page.evaluate((g) => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        if (fs[0]){ fs[0].x = -g / 2; fs[0].z = 0; }
        if (fs[1]){ fs[1].x = g / 2; fs[1].z = 0; }
      }catch(e){}
    }, gap).catch(() => {});
    await sleep(1000);
    const { d } = await distOf();
    return d;
  };
  const rapidSample = async (label, ms) => {
    const samples = [];
    const end = Date.now() + ms;
    while (Date.now() < end) {
      const p = await probe();
      const f0 = (p.fighters || [])[0] || {}, f1 = (p.fighters || [])[1] || {};
      samples.push({ t: p.t, p1: f0.state, clip: f0.clip || '-', k26: f0.k26Play || '-', p1hp: f0.hp, p1grap: f0.grappling, p2: f1.state, p2hp: f1.hp, p2grap: f1.grappling });
      await sleep(150);
    }
    probes.push({ label, rapid: samples });
    return samples;
  };
  const atkBase = async () => page.evaluate(() => window.__ATK ? { sa: window.__ATK.sa.length, rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length, ann: window.__ATK.ann.length, win: window.__ATK.win.length, rev: window.__ATK.rev.length } : null).catch(() => null);
  const atkNew = async (b) => b ? page.evaluate((bb) => ({ sa: window.__ATK.sa.slice(bb.sa), rh: window.__ATK.rh.slice(bb.rh), dmg: window.__ATK.dmg.slice(bb.dmg), ann: window.__ATK.ann.slice(bb.ann), win: window.__ATK.win.slice(bb.win), rev: window.__ATK.rev.slice(bb.rev) }), b).catch(() => null) : null;

  // PHASE 8: PIN — the pins tick UNBLOCKED. P1 (the player) is hurt (hp low,
  // state stagger — genuinely VULNERABLE under the fixed regex) and P2 (AI)
  // stands adjacent; the AI roll-up should fire, the ref should count to 3,
  // and declareWinner MUST fire (the follow-up #4 fix). A pin that counts to
  // 3 without declaring is a FAIL. (The roll-up is the AI's move — P2 pins
  // P1, not the other way round; the pins tick runs on its own interval and
  // is unaffected by the updateAI disable.)
  let pinOk = false, pinSaw = false;
  {
    await waitUp('pin', 30);
    await resetFighter('pin setup:');
    const setup = await page.evaluate(() => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        const p1 = fs[0], p2 = fs[1];
        if (!p1 || !p2) return { err: 'no fighters' };
        // P1 hurt + vulnerable, P2 adjacent: the AI roll-up should fire.
        p1.hp = 10; p1.state = 'stagger'; p1.stateTime = 0;
        p2.x = p1.x + 0.5; p2.z = p1.z;
        p2.state = 'idle'; p2.stateTime = 0;
        return { ok: true, p1: { x: p1.x, z: p1.z, state: p1.state, hp: p1.hp }, p2: { x: p2.x, z: p2.z, state: p2.state } };
      }catch(e){ return { err: String(e.message).slice(0, 100) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('PIN setup: ' + JSON.stringify(setup));
    const base = await atkBase();
    await pinsOn();
    // Run 5: no pin fired — P1 recovered from stagger before P2 (still
    // stumbling from the finisher) could roll him up. Re-assert the setup
    // every 5s until a pin starts, so the vulnerable window stays open.
    const reassertPin = async () => page.evaluate(() => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        const p1 = fs[0], p2 = fs[1];
        if (!p1 || !p2) return {};
        if (p1.state === 'idle'){ p1.hp = 10; p1.state = 'stagger'; p1.stateTime = 0; }
        if (p2.state !== 'pinCover' && p2.state !== 'idle'){ p2.state = 'idle'; p2.stateTime = 0; }
        if (Math.abs(p2.x - p1.x) > 0.6){ p2.x = p1.x + 0.5; p2.z = p1.z; }
        return { p1: p1.state, p2: p2.state };
      }catch(e){ return {}; }
    }).catch(() => ({}));
    let samples = [];
    for (let i = 0; i < 18; i++){
      const chunk = await rapidSample('pin-rapid-' + i, 5000);
      samples = samples.concat(chunk);
      const an0 = await atkNew(base);
      const pinStarted = (an0 && an0.ann.some(a => /pin|count/i.test(a.text || ''))) ||
        chunk.some(s => /pinCover/i.test(s.p2 || ''));
      if (pinStarted){
        // Pin is on — give the 3-count time to finish (game time crawls at
        // 1.2fps), without re-asserting (that would disturb the cover).
        const tail = await rapidSample('pin-rapid-count', 15000);
        samples = samples.concat(tail);
        break;
      }
      if (i < 17) await reassertPin();
    }
    const an = await atkNew(base);
    const p1states = [...new Set(samples.map(s => s.p1))].join(',');
    const p2states = [...new Set(samples.map(s => s.p2))].join(',');
    const pinAnn = an && an.ann.filter(a => /pin|1 … 2|count/i.test(a.text || ''));
    pinSaw = !!(an && (an.ann.some(a => /1 … 2 … 3/i.test(a.text || '')) || (an.win && an.win.length)));
    pinOk = !!(an && an.win && an.win.length);
    say('PIN: P1 [' + p1states + '] P2 [' + p2states + '] pinAnn=' + JSON.stringify(pinAnn) + ' win=' + JSON.stringify(an && an.win) + ' -> ' + (pinOk ? 'DECLARE PASS' : (pinSaw ? 'COUNTED, NO DECLARE (FAIL)' : 'NO PIN (FAIL)')));
    probes.push({ label: 'pin-instrument', ...(an || {}) });
    await shot('pin.png');
    await pinsOff();
  }
  checks.PIN = pinOk;
  checks.PIN_SAW = pinSaw;
  flush('pin');

  // wrap up
  const fin = await page.evaluate(() => {
    try{
      const S = window.__RP, d = S.dts.slice().sort((a, b) => a - b);
      const pct = q => d.length ? +d[Math.min(d.length - 1, Math.floor(d.length * q))].toFixed(1) : 0;
      return { frames: S.frames, seconds: +((performance.now() - S.t0) / 1000).toFixed(1),
        fps: +(S.frames / Math.max(0.001, (performance.now() - S.t0) / 1000)).toFixed(2),
        frameMs: { p50: pct(0.5), p90: pct(0.9), p99: pct(0.99) },
        stalls: S.stalls.length, errors: S.errors.slice(0, 20), errorCount: S.errors.length,
        throws: S.throws.slice(0, 20), throwCount: S.throws.length,
        updateCalls: S.updateCalls, ctxLost: S.ctxLost.length };
    }catch(e){ return { finError: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ finError: 'evaluate failed: ' + String(e.message).slice(0, 120) }));

  const k26stats = await page.evaluate(() => {
    try{ return window.BANNON_K26_COMBAT ? window.BANNON_K26_COMBAT.stats() : null; }catch(e){ return null; }
  }).catch(() => null);
  say('K26 FINAL STATS: ' + JSON.stringify(k26stats));

  const required = ['BRICK', 'ROSTER', 'PREVIEW', 'WARM', 'PIN'];
  const allPass = required.every(k => checks[k] === true);
  const report = { phase: 'done', verdict: allPass ? 'PASS' : 'FAIL', menuAt, selectAt, fightAt,
    p1name, p2name, checks, k26stats, log, probes, fin, pageErrors, failedReqs,
    shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
  fs.writeFileSync(path.join(OUT, 'k26_report.json'), JSON.stringify(report, null, 1));
  await ctx.close();
  await browser.close();
  say('DONE. verdict=' + (allPass ? 'PASS' : 'FAIL') + ' checks=' + JSON.stringify(checks) +
      ' fps=' + (fin.fps || '?') + ' pageErrors=' + pageErrors.length +
      ' failedReqs=' + failedReqs.length + ' throws=' + (fin.throwCount || 0));
  process.exit(allPass ? 0 : 1);
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
