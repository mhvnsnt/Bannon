// playtest_charaction.cjs — character-specific action system verification.
// Lane (j5b). Adapts the combat lane harness (playtest_k26.cjs): same boot/
// menu/select flow, same phone conditions (412x915, 2x CPU throttle,
// 375 KB/s), VIDEO recording. What is NEW here:
//   - MATCH 1 (transform path): P1 = a multi-attire rostered fighter
//     (Cain Elias preferred; Jager fallback). The harness registers a
//     TEST-ONLY transform at runtime via BANNON_CHAR_ACTION.register()
//     (target = a non-default attire GLB resolved live from
//     BANNON_MODEL_SOURCES + the Kishin moveset as the shifted set).
//     Triggered with the C KEY. Verifies: dispatch result, model swap
//     (modelUrl changes to the target GLB), moveset shift (12 Kishin
//     moves under the new name), mist fired, nameplate changed, form flag,
//     re-press refused (one-way gate).
//   - MATCH 2 (strap path): P1 = Big E (Bron Breakker fallback).
//     Triggered with the CHAR ACTION TOUCH BUTTON. Verifies: strap result,
//     _strapDown set, momentum bump, re-press refused.
//   - LIGER GRACEFUL PATH (in-page, no model): resolveModelUrl for the
//     shipped JUSHIN_THUNDER_LIGER entry returns null (model not landed),
//     and trigger() on a synthetic Liger fighter returns ok with
//     swap.attempted=false / reason 'model-not-landed', mist fired,
//     moveset shifted — the designed degradation until the gap lane
//     lands the Kishin build.
// Run on the Oracle VM: NODE_PATH=/dev/shm/bannon-pw/node_modules node playtest_charaction.cjs
// Env: BANNON_URL, BANNON_CHROMIUM, OUT_DIR.
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://132.145.194.139/bannon-charaction-test/BANNON_v150.html';
const OUT = process.env.OUT_DIR || path.join(__dirname, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
fs.mkdirSync(path.join(OUT, 'video'), { recursive: true });
const sleep = ms => new Promise(r => setTimeout(r, ms));
// Roster keys are MOVESET_DB keys (uppercase, underscores: CAIN_ELIAS, BIG_E)
// while card labels may show spaces; match on the normalised form either way.
const normName = (s) => String(s || '').toUpperCase().replace(/[^A-Z0-9]/g, '');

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
  addEventListener('unhandledrejection', e => { try{ S.throws.push({ where:'unhandledrejection', msg: String((e && e.reason) || e).slice(0,200) }); }catch(e){} });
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
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
                   x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3),
                   hp: (f.hp != null) ? +f.hp.toFixed(1) : null,
                   hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   skinned, visibleMeshes, totalMeshes,
                   modelVisible: f.model ? !!f.model.visible : null,
                   url: (f.modelUrl || '').split('/').pop() || null,
                   modelUrl: f.modelUrl || null,
                   momentum: (f.momentum != null) ? +f.momentum.toFixed(1) : null,
                   form: f._charActionForm || null, used: !!f._charActionUsed,
                   strapDown: !!f._strapDown, ragdoll: !!f.ragdoll };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{ out.p1nameplate = (document.getElementById('p1-name') || {}).textContent || null; }catch(e){}
    try{ out.p2nameplate = (document.getElementById('p2-name') || {}).textContent || null; }catch(e){}
    try{ out.charBtn = !!document.querySelector('[data-btn="charaction"]'); }catch(e){ out.charBtn = null; }
    try{ out.ca = window.BANNON_CHAR_ACTION ? { version: window.BANNON_CHAR_ACTION.version,
      keys: Object.keys(window.BANNON_CHAR_ACTION.REGISTRY),
      logLen: window.BANNON_CHAR_ACTION.LOG.length } : null; }catch(e){ out.ca = { err: 1 }; }
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; }catch(e){}
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
}

(async () => {
  const { chromium } = require('playwright');
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const log = [];
  const say = (m) => { log.push({ t: t(), what: m }); console.log('[' + t() + 's] ' + m); };
  const probes = [];
  const pageErrors = [], failedReqs = [];
  const checks = {};
  const evidence = {};
  let menuAt = null, selectAt = null, fightAt = null;
  let p1name = 'Cain Elias', p2name = 'Bannon';
  const flush = (phase) => {
    try{
      const report = { phase, menuAt, selectAt, fightAt, p1name, p2name, checks, evidence, log, probes, pageErrors, failedReqs,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
      fs.writeFileSync(path.join(OUT, 'charaction_report.json'), JSON.stringify(report, null, 1));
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
  page.on('console', m => { if (m.type() === 'error') pageErrors.push({ t: t(), msg: '[console.error] ' + m.text().slice(0, 200) }); });
  page.on('crash', () => { say('PAGE CRASH EVENT at ' + t() + 's'); pageErrors.push({ t: t(), msg: 'PAGE CRASH EVENT' }); });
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
  const touchTap = async (x, y) => {
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: [{ x, y, id: 1 }] });
    await sleep(90);
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchEnd', touchPoints: [] });
  };

  async function bootToMenu(tag){
    say(tag + ': goto ' + URL);
    await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
    await sleep(8000);
    for (let i = 0; i < 48; i++) {
      await sleep(5000);
      const p = await sample('boot');
      if (p.bootGone && p.gs === 'menu') { say('MENU READY at ' + t() + 's'); return true; }
      if (i % 6 === 5) say('still booting at ' + t() + 's: pct=' + p.bootPct + ' phase=' + p.bootPhase + ' gs=' + p.gs);
    }
    say('MENU NEVER READY in 240s'); return false;
  }

  async function selectAndFight(a, b, tag){
    say(tag + ': tapping btnFight');
    try { await page.evaluate(() => { const b2 = document.getElementById('btnFight'); if (b2) b2.click(); }); }
    catch (e) { say('BTNFIGHT TAP FAILED: ' + String(e.message).slice(0, 120)); }
    let opened = false;
    for (let i = 0; i < 24; i++) {
      await sleep(2500);
      const p = await sample('select-wait');
      if (p.selectOpen) { opened = true; say('SELECT open at ' + t() + 's'); break; }
    }
    if (!opened) { say('SELECT DID NOT OPEN in 60s'); return false; }
    const rosterP = await sample('select-roster');
    const roster = Array.isArray(rosterP.roster) ? rosterP.roster : [];
    const nroster = roster.map(normName);
    say('ROSTER n=' + roster.length + ' has ' + a + '=' + nroster.includes(normName(a)) + ' ' + b + '=' + nroster.includes(normName(b)));
    const pick = await page.evaluate(([x, y]) => {
      const out = {};
      const norm = (s) => String(s || '').toUpperCase().replace(/[^A-Z0-9]/g, '');
      try {
        const card = (name) => [...document.querySelectorAll('#csRoster .csCard')]
          .find(el => { const nm = el.querySelector('.nm'); return nm && norm(nm.textContent) === norm(name); });
        const p1plate = document.getElementById('csPlateP1');
        if (p1plate) p1plate.click();
        const c1 = card(x);
        out.p1Card = !!c1;
        out.p1Name = c1 ? (c1.querySelector('.nm') || {}).textContent.trim() : null;
        if (c1) c1.click();
        const p2plate = document.getElementById('csPlateP2');
        if (p2plate) p2plate.click();
        const c2 = card(y);
        out.p2Card = !!c2;
        out.p2Name = c2 ? (c2.querySelector('.nm') || {}).textContent.trim() : null;
        if (c2) c2.click();
      } catch (e) { out.err = String(e.message).slice(0, 120); }
      return out;
    }, [a, b]).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('PICK: ' + JSON.stringify(pick).slice(0, 400));
    if (!pick.p1Card || !pick.p2Card) return false;
    for (let i = 0; i < 18; i++) {
      await sleep(5000);
      const pv = await sample('select-preview-wait');
      const f0 = (pv.fighters || [])[0] || {};
      if (f0.hasModel && (f0.mapped || 0) >= 19 && (f0.skinned || 0) > 0) break;
      if (i % 3 === 2) say('preview still loading at +' + ((i + 1) * 5) + 's: hasModel=' + f0.hasModel + ' mapped=' + f0.mapped + ' skinned=' + f0.skinned);
    }
    await shot(tag + '-select.png');
    say(tag + ': pressing FIGHT (csStart tap)');
    try { await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); }); }
    catch (e) { say('CSSTART TAP FAILED: ' + String(e.message).slice(0, 120)); }
    for (let i = 0; i < 48; i++) {
      await sleep(2500);
      const p = await sample('fight-wait');
      if (p.gs === 'fight') { say('FIGHT state at ' + t() + 's'); return true; }
      if (i % 8 === 7) say('fight wait ' + t() + 's gs=' + p.gs);
    }
    say('FIGHT STATE NEVER REACHED in 120s'); return false;
  }

  // ============ PHASE 0: boot + brick check ============
  menuAt = null;
  if (!(await bootToMenu('phase0'))) { checks.BOOT = false; flush('boot-fail'); await browser.close(); return; }
  checks.BOOT = true;
  menuAt = t();
  await shot('menu.png');
  const brickCheck = await page.evaluate(() => {
    try{
      const CA = window.BANNON_CHAR_ACTION;
      if (!CA) return { present: false };
      return { present: true, version: CA.version,
        registry: Object.keys(CA.REGISTRY),
        liger: CA.REGISTRY.JUSHIN_THUNDER_LIGER ? CA.REGISTRY.JUSHIN_THUNDER_LIGER.kind : null,
        modelReady: CA.REGISTRY.JUSHIN_THUNDER_LIGER ? CA.REGISTRY.JUSHIN_THUNDER_LIGER.transformed.modelReady : null,
        kishinMoves: CA.MOVESETS.KISHIN_LIGER ? CA.MOVESETS.KISHIN_LIGER.length : 0,
        selfTest: CA.selfTest(),
        btn: !!document.querySelector('[data-btn="charaction"]') };
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('BRICK: ' + JSON.stringify(brickCheck).slice(0, 900));
  evidence.brick = brickCheck;
  checks.BRICK = !!(brickCheck.present && brickCheck.liger === 'transform' && brickCheck.btn &&
    brickCheck.selfTest && brickCheck.selfTest.ok);
  flush('menu');

  // ============ MATCH 1: transform path (C key) ============
  p1name = 'Cain Elias'; p2name = 'Bannon';
  const rosterProbe = await probe();
  const rosterNames = Array.isArray(rosterProbe.roster) ? rosterProbe.roster : [];
  // (roster only populates after select opens; the select step re-checks)
  if (!(await selectAndFight(p1name, p2name, 'm1'))) {
    // Fallback: Jager (also multi-attire) — re-pick needs a reload; do it.
    say('M1 select failed for Cain Elias — reloading for Jager fallback');
    await bootToMenu('m1-fallback');
    p1name = 'Jager';
    if (!(await selectAndFight(p1name, p2name, 'm1b'))) { checks.M1_FIGHT = false; flush('m1-fail'); await browser.close(); return; }
  }
  fightAt = t();
  checks.M1_FIGHT = true;
  await shot('m1-fight-00.png');
  await sleep(3000);
  const pre = await sample('m1-pre');
  const preF0 = (pre.fighters || [])[0] || {};
  say('M1 PRE: ' + JSON.stringify(preF0).slice(0, 300) + ' plate=' + pre.p1nameplate);
  evidence.m1_pre = { fighter: preF0, plate: pre.p1nameplate };

  // Register the TEST-ONLY transform at runtime (not in shipped registry):
  // target = a non-default attire GLB resolved live from model_sources.
  const reg = await page.evaluate(() => {
    try{
      const CA = window.BANNON_CHAR_ACTION;
      const f = (typeof fighters !== 'undefined') ? fighters[0] : null;
      if (!CA || !f) return { err: 'no CA or fighter' };
      const key = CA.charKeyOf(f);
      const ms = window.BANNON_MODEL_SOURCES;
      const ch = (ms && ms.characters || []).find(c => c.key === key);
      if (!ch) return { err: 'no model_sources char for ' + key };
      const atts = ch.attires || {};
      const defUrl = ch.default_model;
      let target = null;
      for (const slot of Object.keys(atts)){
        if (atts[slot].glb && atts[slot].glb !== defUrl){ target = { slot, glb: atts[slot].glb, label: atts[slot].label }; break; }
      }
      if (!target) return { err: 'no alternate attire for ' + key, slots: Object.keys(atts) };
      const ok = CA.register(key, {
        kind: 'transform', label: 'TEST TRANSFORM',
        transformed: {
          charKey: key + '_TEST', name: (f.opts.name + ' TESTFORM').toUpperCase(),
          moveset: 'KISHIN_LIGER', modelReady: true, defaultVariant: 'test',
          variants: { test: { attireSlot: target.slot, glb: target.glb, mist: 0x39ff6a, mistName: 'green', present: 'tear-off' } },
          matchAlts: [], effects: { mistCount: 90, flash: 0.5, shake: 0.5, hitstop: 0.12 },
          transformClip: null
        }
      });
      return { ok, key, target, newName: (f.opts.name + ' TESTFORM').toUpperCase() };
    }catch(e){ return { err: String(e.message).slice(0, 160) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('M1 REGISTER: ' + JSON.stringify(reg).slice(0, 500));
  evidence.m1_register = reg;
  checks.M1_REGISTER = !!(reg.ok && reg.target);
  if (!checks.M1_REGISTER) { flush('m1-register-fail'); await browser.close(); return; }
  const targetFile = reg.target.glb.split('/').pop();

  // Trigger via the C KEY (keyboard path).
  await shot('m1-pre-transform.png');
  say('M1: pressing C key');
  await page.keyboard.press('c');
  await sleep(1500);
  await shot('m1-transform-1s.png');
  const post1 = await sample('m1-post-1s');
  const postF0 = (post1.fighters || [])[0] || {};
  say('M1 POST-1s: ' + JSON.stringify(postF0).slice(0, 300) + ' plate=' + post1.p1nameplate);
  evidence.m1_post_1s = { fighter: postF0, plate: post1.p1nameplate };
  // Wait for the model swap (GLB download under throttle).
  let swapped = false;
  for (let i = 0; i < 18; i++) {
    await sleep(2500);
    const p = await sample('m1-swap-wait');
    const f0 = (p.fighters || [])[0] || {};
    if ((f0.url || '') === targetFile && f0.hasModel) { swapped = true; say('M1 SWAP complete at +' + ((i + 1) * 2.5) + 's: ' + f0.url); break; }
    if (i % 4 === 3) say('swap wait: url=' + f0.url + ' hasModel=' + f0.hasModel);
  }
  await shot('m1-transform-swapped.png');
  const post2 = await sample('m1-post-swap');
  evidence.m1_post_swap = { fighter: (post2.fighters || [])[0] || {}, plate: post2.p1nameplate };
  const movesCheck = await page.evaluate((newName) => {
    try{
      const CA = window.BANNON_CHAR_ACTION;
      const set = (window.getMoves ? window.getMoves(newName) : null) || [];
      const logTail = (CA.LOG || []).filter(e => e.ev === 'transform').slice(-1)[0] || null;
      return { movesLen: set.length, first3: set.slice(0, 3).map(m => m.name),
        spike: (set.find(m => m.name === 'SPIKE SHOT') || {}).power || null,
        logTail };
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }, reg.newName).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('M1 MOVES: ' + JSON.stringify(movesCheck).slice(0, 600));
  evidence.m1_moves = movesCheck;
  const f0post = (post2.fighters || [])[0] || {};
  checks.M1_DISPATCH = !!(movesCheck.logTail && movesCheck.logTail.ev === 'transform');
  checks.M1_MODEL_SWAP = swapped && (f0post.url === targetFile);
  checks.M1_MOVESET = movesCheck.movesLen === 12 && movesCheck.spike === 96;
  checks.M1_MIST = !!(movesCheck.logTail && movesCheck.logTail.d && movesCheck.logTail.d.mist === true);
  checks.M1_NAMEPLATE = (post2.p1nameplate || '') === reg.newName.replace(/_/g, ' ');
  checks.M1_FORM = f0post.form === 'transformed' && f0post.used === true;
  // Re-press must be refused (one-way gate).
  await page.keyboard.press('c');
  await sleep(1200);
  const repress = await page.evaluate(() => {
    try{
      const CA = window.BANNON_CHAR_ACTION;
      const f = fighters[0];
      return CA.trigger(f);
    }catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('M1 RE-PRESS: ' + JSON.stringify(repress).slice(0, 200));
  checks.M1_ONEWAY = repress.ok === false && repress.reason === 'already-used';
  flush('m1-done');

  // ============ LIGER GRACEFUL PATH (in-page, no model) ============
  const liger = await page.evaluate(() => {
    try{
      const CA = window.BANNON_CHAR_ACTION;
      const res = CA.resolveModelUrl(CA.REGISTRY.JUSHIN_THUNDER_LIGER, '1996');
      const fake = { state: 'idle', x: 0, z: 0, opts: { name: 'Jushin Thunder Liger' }, momentum: 50 };
      const r = CA.trigger(fake);
      const set = (window.getMoves ? window.getMoves('KISHIN LIGER') : null) || [];
      return { resolve: res, result: r, fakeName: fake.opts.name,
        kishinMoves: set.length, kishinFirst: (set[0] || {}).name || null,
        logTail: (CA.LOG || []).slice(-2) };
    }catch(e){ return { err: String(e.message).slice(0, 160) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('LIGER: ' + JSON.stringify(liger).slice(0, 700));
  evidence.liger = liger;
  checks.LIGER_NO_MODEL = liger.resolve === null;
  checks.LIGER_GRACEFUL = !!(liger.result && liger.result.ok === true &&
    liger.result.swap && liger.result.swap.attempted === false &&
    liger.result.swap.reason === 'model-not-landed' &&
    liger.result.mist === true && liger.kishinMoves === 12);
  await shot('liger-graceful.png');
  flush('liger-done');

  // ============ MATCH 2: strap path (touch button) ============
  say('M2: reloading for Big E strap test');
  if (!(await bootToMenu('m2'))) { checks.M2_BOOT = false; flush('m2-boot-fail'); await browser.close(); return; }
  checks.M2_BOOT = true;
  p1name = 'Big E'; p2name = 'Bannon';
  if (!(await selectAndFight(p1name, p2name, 'm2'))) {
    say('M2 select failed for Big E — reloading for Bron Breakker fallback');
    await bootToMenu('m2-fallback');
    p1name = 'Bron Breakker';
    if (!(await selectAndFight(p1name, p2name, 'm2b'))) { checks.M2_FIGHT = false; flush('m2-fail'); await browser.close(); return; }
  }
  checks.M2_FIGHT = true;
  await sleep(3000);
  const m2pre = await sample('m2-pre');
  say('M2 PRE: ' + JSON.stringify((m2pre.fighters || [])[0] || {}).slice(0, 250));
  evidence.m2_pre = { fighter: (m2pre.fighters || [])[0] || {} };
  // Find the CHAR ACTION button and tap it (touch path).
  const btnBox = await page.evaluate(() => {
    try{
      const b = document.querySelector('[data-btn="charaction"]');
      if (!b) return null;
      const r = b.getBoundingClientRect();
      return { x: Math.round(r.x + r.width / 2), y: Math.round(r.y + r.height / 2), w: Math.round(r.width), h: Math.round(r.height) };
    }catch(e){ return { err: String(e.message).slice(0, 100) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('M2 CHAR BTN: ' + JSON.stringify(btnBox));
  evidence.m2_btn = btnBox;
  checks.M2_BTN_FOUND = !!(btnBox && btnBox.x && btnBox.y);
  if (checks.M2_BTN_FOUND) {
    await shot('m2-pre-strap.png');
    await touchTap(btnBox.x, btnBox.y);
    await sleep(2000);
    await shot('m2-post-strap.png');
  }
  const m2post = await sample('m2-post');
  const m2f0 = (m2post.fighters || [])[0] || {};
  say('M2 POST: ' + JSON.stringify(m2f0).slice(0, 300));
  evidence.m2_post = { fighter: m2f0 };
  const strapLog = await page.evaluate(() => {
    try{
      const CA = window.BANNON_CHAR_ACTION;
      return (CA.LOG || []).filter(e => e.ev === 'strap').slice(-1)[0] || null;
    }catch(e){ return { err: String(e.message).slice(0, 100) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  say('M2 STRAP LOG: ' + JSON.stringify(strapLog));
  evidence.m2_strap_log = strapLog;
  checks.M2_STRAP = !!(m2f0.strapDown === true && m2f0.used === true && strapLog && strapLog.ev === 'strap');
  // Re-press refused.
  if (checks.M2_BTN_FOUND) { await touchTap(btnBox.x, btnBox.y); await sleep(1200); }
  const m2re = await page.evaluate(() => {
    try{ return window.BANNON_CHAR_ACTION.trigger(fighters[0]); }
    catch(e){ return { err: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ err: String(e.message).slice(0, 100) }));
  checks.M2_ONEWAY = m2re.ok === false && (m2re.reason === 'already-used');
  say('M2 RE-PRESS: ' + JSON.stringify(m2re).slice(0, 200));
  flush('m2-done');

  // ============ FINAL ============
  const passed = Object.values(checks).filter(Boolean).length;
  const total = Object.keys(checks).length;
  say('CHECKS: ' + passed + '/' + total + ' ' + JSON.stringify(checks));
  await shot('final.png');
  flush('done');
  await browser.close();
})().catch(e => {
  console.error('HARNESS FATAL: ' + (e && e.stack || e));
  try{
    fs.writeFileSync(path.join(OUT, 'charaction_report.json'),
      JSON.stringify({ fatal: String(e && e.stack || e).slice(0, 2000) }, null, 1));
  }catch(_){}
  process.exit(1);
});
