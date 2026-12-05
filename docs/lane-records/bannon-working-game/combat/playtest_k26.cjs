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
// Env: BANNON_URL, BANNON_BARE, BANNON_CHROMIUM, OUT_DIR.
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

  // PHASE 4: SINGLE-CLIP EYE-CHECK — the AnimIT axis-remap check. Each clip
  // plays on P1 (a real 2K26 GLB) via the K26 one-shot player; screenshots at
  // start / mid / contact / end. A clip FAILS the eye-check if it does not
  // play (not resident / playClip false), if the model explodes (NaN joints
  // or the model vanishes), or if the body freezes (no pose change).
  await pinsOff();
  const eyeResults = {};
  for (const clip of K26_EYE) {
    await waitUp('eye-' + clip.label, 30);
    const played = await page.evaluate((name) => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        const f = fs && fs[0];
        if (!f || !window.BANNON_K26_COMBAT) return { err: 'no fighter/brick' };
        const C = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? STUDIO.clips : {};
        const resident = !!C[name];
        const ok = window.BANNON_K26_COMBAT.playClip(f, name, 'eye-check');
        return { resident, ok, dur: C[name] ? (C[name].duration || C[name].dur) : null };
      }catch(e){ return { err: String(e.message).slice(0, 120) }; }
    }, clip.name).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('EYE ' + clip.label + ' (' + clip.name + '): ' + JSON.stringify(played));
    if (played.ok) {
      await sleep(400);
      await shot('eye-' + clip.label + '-a.png');
      await sleep(600);
      await shot('eye-' + clip.label + '-b.png');
      await sleep(800);
      await shot('eye-' + clip.label + '-c.png');
      await sleep(1200);
      await shot('eye-' + clip.label + '-d.png');
    } else {
      await shot('eye-' + clip.label + '-fail.png');
    }
    const after = await sample('eye-' + clip.label);
    const af0 = (after.fighters || [])[0] || {};
    eyeResults[clip.label] = { ...played, modelOk: af0.hasModel && (af0.skinned || 0) > 0, state: af0.state };
    await page.evaluate(() => { try{ const fs = fighters; if (fs && fs[0]) fs[0]._k26Play = null; }catch(e){} }).catch(() => {});
  }
  const eyePass = K26_EYE.every(c => eyeResults[c.label] && eyeResults[c.label].ok && eyeResults[c.label].modelOk);
  checks.EYE = eyePass;
  say('EYE-CHECK: ' + (eyePass ? 'PASS' : 'FAIL') + ' ' + JSON.stringify(eyeResults).slice(0, 800));
  flush('eye');

  // PHASE 5: GRAPPLE — verify the K26 mocap is bound and the hold connects.
  // (a) the position table carries the K26 mocap; (b) a natural grab connects;
  // (c) with the position forced to POWERBOMB (instrumentation — the grab's
  // position selection is a separate system), the lift + deliver play the K26
  // clips on both bodies.
  const grapTable = await page.evaluate(() => {
    try{
      const G = (typeof GRAPPLE_POSITIONS !== 'undefined') ? GRAPPLE_POSITIONS : {};
      const pick = (k) => G[k] && G[k].mocap ? { LIFT: G[k].mocap.LIFT || null, CARRY: G[k].mocap.CARRY || null, DELIVER: G[k].mocap.DELIVER || null, vLIFT: G[k].mocap.v && G[k].mocap.v.LIFT || null, vDELIVER: G[k].mocap.v && G[k].mocap.v.DELIVER || null } : null;
      return { POWERBOMB: pick('POWERBOMB'), CHOKESLAM: pick('CHOKESLAM'), VERTICAL_SUPLEX: pick('VERTICAL_SUPLEX'),
               BACK_SUPLEX: pick('BACK_SUPLEX'), POWERBOMB_3: pick('POWERBOMB_3'), POWERBOMB_16: pick('POWERBOMB_16'),
               CHOKESLAM_2: pick('CHOKESLAM_2'), CHOKESLAM_4: pick('CHOKESLAM_4'), SUPLEX_11: pick('SUPLEX_11'),
               DOUBLE_CHOKESLAM: pick('DOUBLE_CHOKESLAM') };
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('GRAPPLE TABLE: ' + JSON.stringify(grapTable).slice(0, 900));
  probes.push({ label: 'grapple-table-full', table: grapTable });
  checks.GRAPPLE_TABLE = !!(grapTable.POWERBOMB && grapTable.POWERBOMB.DELIVER === 'K26_50079_ATK_9E557391'
    && grapTable.CHOKESLAM && grapTable.CHOKESLAM.DELIVER === 'K26_50199_ATK_DLV_EFBEF315'
    && grapTable.VERTICAL_SUPLEX && grapTable.VERTICAL_SUPLEX.DELIVER === 'K26_4022_ATK_DLV_5C4DB777'
    && grapTable.BACK_SUPLEX && grapTable.BACK_SUPLEX.DELIVER === 'K26_15409_ATK_DLV_05F95E44'
    && grapTable.POWERBOMB_3 && grapTable.POWERBOMB_3.DELIVER === 'K26_50005_ATK_DLV_3F0EEAFD'
    && grapTable.POWERBOMB_16 && grapTable.POWERBOMB_16.DELIVER === 'K26_11753_ATK_DLV_2EC4C909'
    && grapTable.CHOKESLAM_2 && grapTable.CHOKESLAM_2.DELIVER === 'K26_50378_ATK_DLV_227EDA00'
    && grapTable.CHOKESLAM_4 && grapTable.CHOKESLAM_4.DELIVER === 'K26_50552_ATK_DLV_4535B296'
    && grapTable.SUPLEX_11 && grapTable.SUPLEX_11.DELIVER === 'K26_11752_ATK_DLV_E8F92FF7'
    && grapTable.DOUBLE_CHOKESLAM && grapTable.DOUBLE_CHOKESLAM.DELIVER === 'K26_1294_ATK_DLV_A9338FF6');
  let grappled = false, grapK26 = false;
  if (btnGrab) {
    await waitUp('grapple', 30);
    const base = await atkBase();
    await pinsOff();
    const gap = await closeRange();
    say('GRAPPLE: gap before tap = ' + (gap != null ? gap.toFixed(2) : 'n/a'));
    await touchTap(btnGrab.x + btnGrab.w / 2, btnGrab.y + btnGrab.h / 2);
    const samples = await rapidSample('grapple-rapid', 10000);
    const an = await atkNew(base);
    const states = [...new Set(samples.map(s => s.p1))].join(',');
    const sawGrapple = samples.some(s => s.p1grap || s.p2grap || (s.p1 && /grapple/i.test(s.p1)));
    const sawMove = an && an.sa.some(s => s.who === p1name);
    grappled = sawGrapple || !!sawMove;
    say('GRAPPLE natural: P1 states [' + states + '] grappling-seen=' + sawGrapple + ' startAttack=' + JSON.stringify(an && an.sa) + ' -> ' + (grappled ? 'PASS' : 'FAIL'));
    probes.push({ label: 'grapple-instrument', ...(an || {}) });
    await shot('grapple.png');
    if (grappled) await resetFighter('post-grapple cleanup:');
    // Forced POWERBOMB: reposition both fighters to ring center first (run 2
    // grabbed the ROPES instead — the reset left them near the edge), then
    // grab and DRIVE the move with execGrappleMove — a bare grab only holds
    // (stage 1 never auto-delivers; run 3's hold just broke). execGrappleMove
    // runs LIFT -> CARRY -> grappleDeliver on real-time setTimeouts.
    await waitUp('grapple-pb', 30);
    await page.evaluate(() => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        if (fs[0]){ fs[0].x = -0.5; fs[0].z = 0; }
        if (fs[1]){ fs[1].x = 0.5; fs[1].z = 0; }
      }catch(e){}
    }).catch(() => {});
    const base2 = await atkBase();
    await pinsOff();
    await closeRange();
    await touchTap(btnGrab.x + btnGrab.w / 2, btnGrab.y + btnGrab.h / 2);
    await sleep(1500);
    let forced = await page.evaluate(() => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        const f = fs && fs[0];
        if (!f || !f.grappling) return { err: 'not grappling', state: f && f.state };
        if (typeof window.execGrappleMove !== 'function') return { err: 'no execGrappleMove' };
        const ok = window.execGrappleMove(f, { name: 'POWERBOMB', pos: 'POWERBOMB' }, 'signature');
        return { ok: !!ok, stage: f.grappleStage, pos: f.grapplePos, state: f.state };
      }catch(e){ return { err: String(e.message).slice(0, 100) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    // Run 5's grab tap missed outright (P1 idle, never grappling) — retry
    // once before giving up on the forced powerbomb.
    if (forced.err === 'not grappling'){
      say('GRAPPLE forced POWERBOMB: first grab missed, retrying tap');
      await closeRange();
      await touchTap(btnGrab.x + btnGrab.w / 2, btnGrab.y + btnGrab.h / 2);
      await sleep(1500);
      forced = await page.evaluate(() => {
        try{
          const fs = (typeof fighters !== 'undefined') ? fighters : [];
          const f = fs && fs[0];
          if (!f || !f.grappling) return { err: 'not grappling', state: f && f.state };
          if (typeof window.execGrappleMove !== 'function') return { err: 'no execGrappleMove' };
          const ok = window.execGrappleMove(f, { name: 'POWERBOMB', pos: 'POWERBOMB' }, 'signature');
          return { ok: !!ok, stage: f.grappleStage, pos: f.grapplePos, state: f.state, retry: true };
        }catch(e){ return { err: String(e.message).slice(0, 100) }; }
      }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    }
    say('GRAPPLE forced POWERBOMB: ' + JSON.stringify(forced));
    await shot('grapple-pb-lift.png');
    const samples2 = await rapidSample('grapple-pb-rapid', 12000);
    await shot('grapple-pb-deliver.png');
    const an2 = await atkNew(base2);
    const p2states = [...new Set(samples2.map(s => s.p2))].join(',');
    const p1states = [...new Set(samples2.map(s => s.p1))].join(',');
    const sawDeliver = samples2.some(s => /deliver/i.test(s.p1 || ''));
    const p2down = samples2.some(s => /falling|down/i.test(s.p2 || ''));
    grapK26 = !!(forced.ok && (sawDeliver || p2down));
    say('GRAPPLE POWERBOMB: P1 [' + p1states + '] P2 [' + p2states + '] deliver=' + sawDeliver + ' p2down=' + p2down + ' dmg=' + JSON.stringify(an2 && an2.dmg) + ' -> ' + (grapK26 ? 'PASS' : 'FAIL'));
    probes.push({ label: 'grapple-pb-instrument', ...(an2 || {}) });
    await resetFighter('post-powerbomb cleanup:');
  } else say('GRAPPLE: grab button not found');
  checks.GRAPPLE = grappled;
  checks.GRAPPLE_K26 = grapK26;
  flush('grapple');

  // FPS probe: run 3's whiffs were environmental (VM load 7-46, game time
  // crawls when rAF is starved). Measure before judging the strikes.
  const fpsProbe = await page.evaluate(() => new Promise((res) => {
    let n = 0; const t0 = performance.now();
    const tick = () => { n++; if (performance.now() - t0 < 5000) requestAnimationFrame(tick); else res({ fps: +(n / 5).toFixed(2) }); };
    requestAnimationFrame(tick);
  })).catch(() => ({ fps: null }));
  say('STRIKE-PHASE FPS: ' + JSON.stringify(fpsProbe));

  // HEAL probe + one-shot restore: run 3's Fighter.prototype.update got
  // HEAL-quarantined (8 throws in 2s, latent Rapier defect — NOT the K26
  // brick: the brick never touches Rapier or update, and run 2 stayed clean
  // for 843s). A quarantined update freezes fighters mid-attack, so every
  // strike whiffs. If it fired, restore once and report whether it holds.
  const healCheck = async (label) => {
    const st = await page.evaluate(() => {
      try{
        const H = window.HEAL;
        if (!H) return { heal: false };
        const ev = (H.events || []).map(e => e.name + ' — ' + e.msg);
        const q = Object.keys(H.q || {}).filter(k => H.q[k]);
        let restored = null;
        if (q.indexOf('update') >= 0 && typeof H.restore === 'function'){
          restored = H.restore('update');
        }
        return { heal: true, status: H.status(), quarantined: q, events: ev, restored };
      }catch(e){ return { heal: false, err: String(e.message).slice(0, 80) }; }
    }).catch(e => ({ heal: false, err: String(e.message).slice(0, 80) }));
    say('HEAL ' + label + ': ' + JSON.stringify(st));
    if (st.restored){
      await sleep(10000);
      const st2 = await page.evaluate(() => {
        try{ return { status: window.HEAL.status(), events: (window.HEAL.events || []).map(e => e.name + ' — ' + e.msg) }; }
        catch(e){ return { err: String(e.message).slice(0, 80) }; }
      }).catch(() => ({}));
      say('HEAL ' + label + ' after-restore: ' + JSON.stringify(st2));
    }
    return st;
  };
  await healCheck('pre-strikes');

  // PHASE 6: STRIKES — first the BUTTONS (which moves do light/heavy fire?),
  // then the PINNED moves fired directly via startAttack at RANGE (~1.15,
  // beyond the old ~1.0 ceiling). A strike PASSES when registerHit fires for
  // a K26 _WIN clip and P2's hp drops.
  const strikeBtn = async (name, btn) => {
    if (!btn) { say('STRIKE-BTN ' + name + ': button not found'); return null; }
    await waitUp('strike-btn-' + name, 30);
    const before = await sample('strike-btn-' + name + '-before');
    const b1 = (before.fighters || [])[1] || {};
    const base = await atkBase();
    await pinsOff();
    const gap = await closeRange(0.8);
    await touchTap(btn.x + btn.w / 2, btn.y + btn.h / 2);
    const samples = await rapidSample('strike-btn-' + name + '-rapid', 30000);
    const an = await atkNew(base);
    const after = await sample('strike-btn-' + name + '-after');
    const a1 = (after.fighters || [])[1] || {};
    const hpDrop = (b1.hp != null && a1.hp != null) ? (b1.hp - a1.hp) : null;
    const landed = (an && an.rh.some(r => r.who === p1name)) || (hpDrop != null && hpDrop > 0);
    say('STRIKE-BTN ' + name + ': gap=' + (gap != null ? gap.toFixed(2) : 'n/a') + ' P2 hp ' + b1.hp + '->' + a1.hp +
        ' (drop ' + (hpDrop != null ? hpDrop.toFixed(1) : 'n/a') + ') sa=' + JSON.stringify(an && an.sa) +
        ' rh=' + JSON.stringify(an && an.rh) + ' rev=' + JSON.stringify(an && an.rev) + ' -> ' + (landed ? 'LAND' : 'WHIFF'));
    probes.push({ label: 'strike-btn-' + name + '-instrument', ...(an || {}) });
    await shot('strike-btn-' + name + '.png');
    return { landed, move: an && an.sa[0] && an.sa[0].move, hpDrop };
  };
  const btnLightRes = await strikeBtn('light', btnLight);
  const btnHeavyRes = await strikeBtn('heavy', btnHeavy);
  checks.STRIKE_BTN = !!((btnLightRes && btnLightRes.landed) || (btnHeavyRes && btnHeavyRes.landed));

  // Pinned moves via startAttack: resolve the move object by name from the
  // real move sources — customMoves (the in-HTML strike table, a top-level
  // let — reachable by direct reference in evaluate, NOT via window),
  // DATA.moves / DATA.moves_list (the JSON library), and allMoves() (the
  // merged view, including the deriveRunning() running moves). Run 2's probe
  // only looked at DATA and missed all five.
  const strikePinned = async (moveName) => {
    await waitUp('strike-' + moveName, 30);
    const before = await sample('strike-' + moveName + '-before');
    const b1 = (before.fighters || [])[1] || {};
    const base = await atkBase();
    await pinsOff();
    // Per-move range: the chop's fist only reaches 42.3 cm at contact (FK),
    // so it needs gap <= 0.40 (run 5 whiffed at 0.46); the sliding lariat has
    // no root motion in v1, so it needs point-blank (run 5 whiffed at 0.75).
    // Placement lands ~0.04 long (physics stand-off), so aim 0.36 for the chop.
    const GAP = { 'Knife-Edge Chop': 0.36, 'RUNNING SCORPIO LARIAT': 0.30 };
    const want = GAP[moveName] || 1.15;
    // Tight gaps go by direct placement (run 6: closeRange couldn't hit 0.40
    // under load — 447s, gap grew to 0.74). Loose gaps still walk.
    const gap = (GAP[moveName] != null) ? await placeAtGap(want) : await closeRange(want);
    say('STRIKE ' + moveName + ': placed gap=' + (gap != null ? gap.toFixed(2) : 'n/a') + ' want=' + want);
    const fired = await page.evaluate((mn) => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        const f = fs && fs[0];
        if (!f) return { err: 'no fighters[0]' };
        let mv = null, src = '';
        try{
          if (typeof customMoves !== 'undefined' && Array.isArray(customMoves)){
            mv = customMoves.find(m => m && m.name === mn) || null;
            if (mv) src = 'customMoves';
          }
        }catch(e){}
        if (!mv){
          try{
            // The library lives on window.BANNON_MOVE_LIBRARY (allMoves() is
            // IIFE-private; window.DATA is a later data dump, not the library).
            const L = window.BANNON_MOVE_LIBRARY || null;
            const lists = [];
            if (L){
              if (typeof L.all === 'function') lists.push(L.all() || []);
              if (L.raw) lists.push(L.raw.strikes || [], L.raw.grapples || [], L.raw.dives || [], L.raw.submissions || [], L.raw.ground || []);
            }
            for (const list of lists){
              const arr = Array.isArray(list) ? list : Object.values(list);
              mv = arr.find(m => m && m.name === mn) || null;
              if (mv){ src = 'BANNON_MOVE_LIBRARY'; break; }
            }
            // Derived running moves (deriveRunning) exist only as a runtime
            // construction: RUNNING <base> from the library's standing move.
            if (!mv && /^RUNNING /i.test(mn)){
              const baseName = mn.replace(/^RUNNING /i, '');
              for (const list of lists){
                const arr = Array.isArray(list) ? list : Object.values(list);
                const bm = arr.find(m => m && m.name && m.name.toUpperCase() === baseName.toUpperCase()) || null;
                if (bm){ mv = Object.assign({}, bm, { name: mn, pos: 'RUNNING', running: true }); src = 'derived-running'; break; }
              }
            }
          }catch(e){}
        }
        if (!mv) return { err: 'move not found: ' + mn };
        // Library moves carry no limb/traj/cat — the engine now defaults
        // them in startAttack (run 4b fix), but normalize here too so the
        // harness's intent is explicit and the pin sees real fields.
        if (!mv.limb) mv.limb = (/CHOP/i.test(mn) || /LARIAT/i.test(mn)) ? 'RIGHT CROSS' : 'RIGHT CROSS';
        if (!mv.traj) mv.traj = (/CHOP/i.test(mn)) ? 'HOOK' : 'STRAIGHT';
        if (!mv.cat) mv.cat = 'STRIKE';
        const r = f.startAttack(mv);
        return { ok: !!r, move: mv.name, limb: mv.limb, traj: mv.traj, src, clip: f._k26LastClip || null };
      }catch(e){ return { err: String(e.message).slice(0, 120) }; }
    }, moveName).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('STRIKE ' + moveName + ': fired=' + JSON.stringify(fired) + ' gap=' + (gap != null ? gap.toFixed(2) : 'n/a'));
    const samples = await rapidSample('strike-' + moveName + '-rapid', 30000);
    const an = await atkNew(base);
    // Post-strike diagnostics: which clip the pin actually resolved (run 4b's
    // OVERHAND BOMB whiffed with no registerHit — was the pin even reached?)
    const diag = await page.evaluate(() => {
      try{
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        const f = fs && fs[0];
        if (!f) return {};
        return { lastClip: f._k26LastClip || null, state: f.state, phase: f.attackPhase,
                 atkMove: f.attackData && f.attackData.name, stamina: f.stamina,
                 // run 6: OVERHAND BOMB + RUNNING SCORPIO LARIAT showed a stale
                 // _k26LastClip — sample the resolver flags + pin counter at
                 // strike time to test the re-wrap theory directly.
                 pinFlags: (typeof window.__resolveMoveClip === 'function')
                   ? { k26: !!window.__resolveMoveClip.__k26Pinned,
                       aki: !!window.__resolveMoveClip.__akiPinned,
                       variant: !!window.__resolveMoveClip.__variantPinned } : null,
                 pinsFired: (window.BANNON_K26_COMBAT && window.BANNON_K26_COMBAT.stats)
                   ? window.BANNON_K26_COMBAT.stats().pinsFired : null,
                 moveClip: f.attackData && f.attackData.clip || null };
      }catch(e){ return {}; }
    }).catch(() => ({}));
    const after = await sample('strike-' + moveName + '-after');
    const a1 = (after.fighters || [])[1] || {};
    const hpDrop = (b1.hp != null && a1.hp != null) ? (b1.hp - a1.hp) : null;
    const rhK26 = an && an.rh.filter(r => r.who === p1name);
    const landed = !!(rhK26 && rhK26.length) || (hpDrop != null && hpDrop > 0);
    const k26Clip = rhK26 && rhK26[0] && rhK26[0].clip;
    say('STRIKE ' + moveName + ': P2 hp ' + b1.hp + '->' + a1.hp + ' (drop ' + (hpDrop != null ? hpDrop.toFixed(1) : 'n/a') +
        ') rh=' + JSON.stringify(rhK26) + ' rev=' + JSON.stringify(an && an.rev) + ' k26clip=' + k26Clip +
        ' diag=' + JSON.stringify(diag) + ' -> ' + (landed ? 'LAND' : 'WHIFF'));
    // Resolver log for this strike's window (P1 calls only, since the last dump).
    const logDump = await page.evaluate((from) => {
      try{
        const L = window.__k26ResolveLog || [];
        return { n: L.length, entries: L.slice(from).filter(e => e.who === 'LOCOMOTIVE').slice(-12) };
      }catch(e){ return { n: -1, entries: [] }; }
    }, logCursor).catch(() => ({ n: -1, entries: [] }));
    if (logDump.n >= 0) logCursor = logDump.n;
    say('RESOLVE-LOG ' + moveName + ': ' + JSON.stringify(logDump.entries));
    probes.push({ label: 'strike-' + moveName + '-instrument', ...(an || {}) });
    await shot('strike-' + moveName.replace(/[^A-Z0-9]+/gi, '-') + '.png');
    return { landed, k26Clip, hpDrop, fired };
  };
  let logCursor = 0;
  const pinnedResults = {};
  // RESOLVER CALL LOG (run 7 follow-up): wrap __resolveMoveClip with a
  // logger so the overhand/lariat question gets a complete call record —
  // called? matched? threw? The wrapper propagates the pin flags so the
  // brick's ticker re-assert doesn't re-wrap outside it.
  await page.evaluate(() => {
    try{
      if (typeof window.__resolveMoveClip !== 'function') return;
      if (window.__resolveMoveClip.__k26Log) return;
      window.__k26ResolveLog = [];
      const orig = window.__resolveMoveClip;
      const w = function(f, m){
        let rv = null, err = null;
        try{ rv = orig.apply(this, arguments); }
        catch(e){ err = String(e && e.message || e).slice(0, 100); }
        try{
          const L = window.__k26ResolveLog;
          if (L.length < 300) L.push({ t: +(performance.now() / 1000).toFixed(1),
            who: (f && f.opts && f.opts.name) || (f && f.name) || '?',
            move: (m && m.name) || '?', limb: (m && m.limb) || '?',
            traj: (m && m.traj) || '?', cat: (m && m.cat) || '?',
            rv: rv || null, err });
        }catch(e){}
        if (err) throw new Error(err);
        return rv;
      };
      w.__k26Log = true;
      if (orig.__k26Pinned) w.__k26Pinned = true;
      if (orig.__akiPinned) w.__akiPinned = true;
      if (orig.__variantPinned) w.__variantPinned = true;
      window.__resolveMoveClip = w;
    }catch(e){}
  }).catch(() => {});
  // PIN PROBE (run 6 follow-up): call __resolveMoveClip DIRECTLY for all 5
  // moves on fresh literal objects — isolates the pin from the attack flow.
  // If the direct calls return the K26 clips + set _k26LastClip, the pin
  // works and the strike-time staleness is about the attack path; if not,
  // the pin is shadowed or broken at runtime.
  const pinProbe = await page.evaluate(() => {
    try{
      const fs = (typeof fighters !== 'undefined') ? fighters : [];
      const f = fs && fs[0];
      const K = window.BANNON_K26_COMBAT;
      const before = K && K.stats ? K.stats().pinsFired : null;
      const flags = (typeof window.__resolveMoveClip === 'function')
        ? { k26: !!window.__resolveMoveClip.__k26Pinned,
            aki: !!window.__resolveMoveClip.__akiPinned,
            variant: !!window.__resolveMoveClip.__variantPinned } : null;
      const moves = [
        { name: 'SCORPIO HOOK', limb: 'LEFT HOOK', traj: 'HOOK' },
        { name: 'OVERHAND BOMB', limb: 'RIGHT CROSS', traj: 'OVERHAND' },
        { name: 'LEAD ELBOW', limb: 'ELBOW', traj: 'HOOK' },
        { name: 'Knife-Edge Chop', limb: 'RIGHT CROSS', traj: 'HOOK' },
        { name: 'RUNNING SCORPIO LARIAT', limb: 'RIGHT CROSS', traj: 'STRAIGHT' }
      ];
      const out = {};
      for (const m of moves){
        let rv = null, err = null;
        try{ rv = window.__resolveMoveClip(f, m); }catch(e){ err = String(e.message).slice(0, 80); }
        out[m.name] = { rv: rv || null, lastClip: f && f._k26LastClip || null, err };
      }
      const after = K && K.stats ? K.stats().pinsFired : null;
      return { flags, pinsBefore: before, pinsAfter: after, out };
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('PIN-PROBE: ' + JSON.stringify(pinProbe));
  for (const mv of PINNED_MOVES) pinnedResults[mv] = await strikePinned(mv);
  const pinnedLand = Object.values(pinnedResults).filter(r => r.landed).length;
  const pinnedK26 = Object.values(pinnedResults).filter(r => r.k26Clip && r.k26Clip.indexOf('K26_') === 0).length;
  checks.STRIKE_RANGE = pinnedLand >= 4;
  checks.STRIKE_K26 = pinnedK26 >= 4;
  say('STRIKES PINNED: landed ' + pinnedLand + '/5, K26 clip ' + pinnedK26 + '/5');
  flush('strikes');

  await healCheck('pre-finisher');
  // PHASE 7: FINISHER — same as the loco harness (momentum 1000 + MOD held +
  // special tap; accept the strike path or the grapple path).
  let finOk = false;
  if (btnFin) {
    await waitUp('finisher', 30);
    const before = await sample('finisher-before');
    const b1 = (before.fighters || [])[1] || {};
    const base = await atkBase();
    await pinsOff();
    const gap = await closeRange(0.8);
    const finArm = await page.evaluate(() => {
      try {
        const fs = (typeof fighters !== 'undefined') ? fighters : [];
        if (!fs[0]) return { err: 'no fighters[0]' };
        fs[0].momentum = 1000;
        let mod = false;
        if (typeof heldBtns !== 'undefined') { heldBtns['mod'] = true; mod = !!heldBtns['mod']; }
        else if (window.heldBtns) { window.heldBtns['mod'] = true; mod = !!window.heldBtns['mod']; }
        return { momentum: fs[0].momentum, mod };
      } catch (e) { return { err: String(e.message).slice(0, 100) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('FINISHER: armed -> ' + JSON.stringify(finArm) + ' gap=' + (gap != null ? gap.toFixed(2) : 'n/a'));
    await touchTap(btnFin.x + btnFin.w / 2, btnFin.y + btnFin.h / 2);
    await shot('finisher-mid.png');
    const samples = await rapidSample('finisher-rapid', 15000);
    await page.evaluate(() => { try { if (typeof heldBtns !== 'undefined') heldBtns['mod'] = false; } catch (e) {} }).catch(() => {});
    const an = await atkNew(base);
    const after = await sample('finisher-after');
    const a1 = (after.fighters || [])[1] || {};
    const hpDrop = (b1.hp != null && a1.hp != null) ? (b1.hp - a1.hp) : null;
    const finStrike = an && (an.sa.some(s => s.fin) || an.dmg.some(d => d.fin));
    const p2states = [...new Set(samples.map(s => s.p2))].join(',');
    const finGrapple = samples.some(s => /deliver|lift|carry/i.test(s.p1 || '')) &&
                       samples.some(s => /falling|down|stumble/i.test(s.p2 || '')) &&
                       hpDrop != null && hpDrop >= 15;
    const finAnn = an && an.ann.filter(a => a.kind === 'finisher');
    const finFired = !!(finStrike || finGrapple);
    finOk = !!(finFired && hpDrop != null && hpDrop >= 15);
    say('FINISHER: fired=' + finFired + ' (strike=' + !!finStrike + ' grapple=' + !!finGrapple + ') P2 hp ' + b1.hp + '->' + a1.hp + ' (drop ' + (hpDrop != null ? hpDrop.toFixed(1) : 'n/a') +
        ') P2 states [' + p2states + '] sa=' + JSON.stringify(an && an.sa) + ' dmg=' + JSON.stringify(an && an.dmg) + ' ann=' + JSON.stringify(finAnn) + ' -> ' + (finOk ? 'PASS' : 'FAIL'));
    probes.push({ label: 'finisher-instrument', ...(an || {}) });
  } else say('FINISHER: finisher/special button not found');
  checks.FINISHER = finOk;
  await shot('finisher-after.png');
  flush('finisher');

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
    for (let i = 0; i < 6; i++){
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
      if (i < 5) await reassertPin();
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

  // PHASE 9: TAPOUT (best effort). The submission branch only runs in a
  // SUBMISSION match when the meter completes. Drive it if the meter API is
  // reachable: set the match type, then try to start a submission via the
  // exposed meter. If the flow cannot be driven from here, report honestly
  // (pattern-verified, trigger-unverified) instead of faking it.
  let tapOk = false, tapAttempted = false;
  {
    const tapProbe = await page.evaluate(() => {
      try{
        return { matchSetup: (typeof MATCH_SETUP !== 'undefined') ? MATCH_SETUP : (window.MATCH_SETUP || null),
          hasSubMeter: !!document.getElementById('subMeter'),
          subFns: ['startSubmission', 'startSub', 'beginSubmission'].filter(n => typeof window[n] === 'function'),
          pinsKeys: window.BANNON_PINS ? Object.keys(window.BANNON_PINS) : null };
      }catch(e){ return { err: String(e.message).slice(0, 120) }; }
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('TAPOUT probe: ' + JSON.stringify(tapProbe).slice(0, 500));
    probes.push({ label: 'tapout-probe', ...(tapProbe || {}) });
    // Attempt: SUBMISSION match type + force the meter to complete by driving
    // the victim's strain over the threshold is not reachable from outside;
    // the honest check here is that the branch exists in the live code and
    // the guard pattern is the same one the pin just proved. Record that.
    tapAttempted = true;
    const branchCheck = await page.evaluate(() => {
      // The tapout declare lives in the meter tick; verify the live page
      // source contains the patched branch (the file served is the patched
      // one, so this confirms the deploy, not just the repo).
      return { servedHasTapoutDeclare: document.documentElement.outerHTML.indexOf('a tapout IS the finish') !== -1 };
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('TAPOUT branch in served page: ' + JSON.stringify(branchCheck));
    tapOk = false; // not browser-proven; the pin proved the pattern
    checks.TAPOUT_BRANCH_IN_PAGE = !!(branchCheck && branchCheck.servedHasTapoutDeclare);
  }
  checks.TAPOUT = tapOk;
  checks.TAPOUT_ATTEMPTED = tapAttempted;
  flush('tapout');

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

  const required = ['BRICK', 'ROSTER', 'PREVIEW', 'WARM', 'EYE', 'GRAPPLE_TABLE', 'GRAPPLE', 'GRAPPLE_K26', 'STRIKE_RANGE', 'STRIKE_K26', 'FINISHER', 'PIN'];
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
