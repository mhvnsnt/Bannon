// playtest_v2_run7.cjs — verifies follow-up #4 (roll-up + pin-KO fix) and settles the
// attack + watchdog questions run 6 could not (P1 kept getting rolled up and pinned
// by the BANNON_PINS interval, which runs outside updateAI). New in this run:
// (a) ROLLUP REGRESSION — P1 stands idle next to the CPU for 20s; with 'idle'/'walk'
// out of VULNERABLE there must be no roll-up, no pin, hp stays 10000.
// (b) ATTACKS — P1 standing this time, so LIGHT/HEAVY should start (ok:true),
// registerHit should fire, P2's hp should drop.
// (c) WATCHDOG — grab to a hold, watch _gwT climb to 6 (wall clock), hold breaks.
// (d) STUCK-DOWN re-check after the new deploy.
// Run on the Oracle VM: NODE_PATH=/dev/shm/bannon-pw/node_modules node playtest_v2_run7.cjs
const http = require('http');
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://132.145.194.139/bannon-v2/BANNON_v150.html';
const BARE = process.env.BANNON_BARE || 'http://132.145.194.139/bannon-v2/';
const OUT = process.env.OUT_DIR || path.join(__dirname, 'evidence');
fs.mkdirSync(OUT, { recursive: true });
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
  const attachCtx = () => {
    try{
      const cv = document.getElementById('gameCanvas');
      if (cv && !cv.__rpCtx){
        cv.__rpCtx = 1;
        cv.addEventListener('webglcontextlost', e => { try{ S.ctxLost.push({ t: +((performance.now()-S.t0)/1000).toFixed(2) }); }catch(_){} });
        cv.addEventListener('webglcontextrestored', () => { try{ S.ctxRestored.push({ t: +((performance.now()-S.t0)/1000).toFixed(2) }); }catch(_){} });
      }
    }catch(e){}
  };
  const iv = setInterval(attachCtx, 500); setTimeout(()=>clearInterval(iv), 90000);
  const arm = () => {
    try{
      const F = new Function('return typeof Fighter!=="undefined"?Fighter:null')();
      if (F && F.prototype && typeof F.prototype.update === 'function' && !F.prototype.update.__rp){
        const o = F.prototype.update;
        const w = function(){ S.updateCalls++; try{ return o.apply(this, arguments); }
          catch(e){ S.throws.push({ where:'Fighter.update', msg: String((e && e.message) || e).slice(0,200) }); throw e; } };
        w.__rp = 1; for (const k in o){ try{ w[k] = o[k]; }catch(_){} }
        F.prototype.update = w;
      }
    }catch(e){}
  };
  arm(); const iv2 = setInterval(arm, 500); setTimeout(()=>clearInterval(iv2), 90000);
}

// Deep probe: game state, fighters (incl. procedural-vs-GLB visibility), renderer/lights,
// announce element (giant text), arena text meshes, touch UI inventory.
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
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      out.fighters = F.slice(0, 2).map(f => {
        try{
          const ud = (f.model && f.model.userData) || {};
          let skinned = 0, visibleMeshes = 0, totalMeshes = 0;
          try{ if (f.model && f.model.traverse) f.model.traverse(x => { if (x.isSkinnedMesh) skinned++; if (x.isMesh){ totalMeshes++; if (x.visible) visibleMeshes++; } }); }catch(e){}
          let segMeshes = 0, segVisible = 0;
          try{ if (f.seg && f.seg.traverse) f.seg.traverse(x => { if (x.isMesh){ segMeshes++; if (x.visible) segVisible++; } }); }catch(e){}
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
                   x: +(f.x||0).toFixed(3), z: +(f.z||0).toFixed(3),
                   hp: (f.hp != null) ? +f.hp.toFixed(1) : null,
                   hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   skinned, visibleMeshes, totalMeshes,
                   modelVisible: f.model ? !!f.model.visible : null,
                   url: (f.modelUrl || '').split('/').pop() || null,
                   forceProc: !!f._forceProc, requested: !!f._charModelRequested,
                   failed: !!f._modelFailed, stalled: !!f._modelStalled,
                   procSegVisible: (f.seg && f.seg.visible !== undefined) ? !!f.seg.visible : null,
                   procSegMeshes: segMeshes, procSegVisibleMeshes: segVisible,
                   bmeshVisible: (f._bmesh && f._bmesh.visible !== undefined) ? !!f._bmesh.visible : null,
                   clip: (f._clip && (f._clip.name || f._clip.id)) || (f.clip && (f.clip.name || f.clip.id)) || null,
                   moving: (f._moving != null) ? !!f._moving : null,
                   vx: (f.vx != null) ? +f.vx.toFixed(3) : null, vz: (f.vz != null) ? +f.vz.toFixed(3) : null,
                   stateTime: (f.stateTime != null) ? +f.stateTime.toFixed(2) : null,
                   grappling: !!f.grappling, grappleStage: (f.grappleStage != null) ? f.grappleStage : null,
                   entering: !!f._entering,
                   stamina: (f.stamina != null) ? +f.stamina.toFixed(1) : null,
                   ragdoll: !!f.ragdoll, downStage: f.downStage, getupStage: f.getupStage,
                   groundT: (f._groundT != null) ? +f._groundT.toFixed(1) : null,
                   gwT: (f._gwT != null) ? +f._gwT.toFixed(1) : null,
                   downT: (f._downT != null) ? +f._downT.toFixed(1) : null,
                   maxHp: f.maxHp, hpPerm: f.hpPerm };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{
      const R = new Function('return (typeof renderer!=="undefined") ? renderer : null')();
      if (R){
        out.renderer = { calls: R.info.render.calls, tris: R.info.render.triangles,
                         geos: R.info.memory.geometries, texs: R.info.memory.textures,
                         toneMapping: R.toneMapping, exposure: R.toneMappingExposure,
                         outputColorSpace: R.outputColorSpace || null };
        try{
          const S = new Function('return (typeof scene!=="undefined") ? scene : null')();
          if (S){
            const lights = [];
            S.traverse(o => { if (o.isLight) lights.push({ type: o.type, intensity: +o.intensity.toFixed(2), color: o.color ? o.color.getHexString() : null }); });
            out.lights = lights;
            const texts = [];
            S.traverse(o => {
              const n = (o.name || '').toUpperCase();
              if ((o.isMesh || o.isSprite) && (n.includes('BUC') || n.includes('RAW') || n.includes('2K') || n.includes('BANNON') || n.includes('TEXT') || n.includes('APRON') || n.includes('TITANTRON')))
                texts.push({ name: o.name, type: o.type, visible: !!o.visible, mat: (o.material && o.material.type) || null });
            });
            out.arenaTextMeshes = texts.slice(0, 30);
          }
        }catch(e){ out.sceneErr = String(e.message).slice(0,120); }
      } else out.renderer = null;
    }catch(e){ out.renderer = 'err'; }
    try{
      // Announce / big-text element hunt
      const cands = [];
      document.querySelectorAll('[id*="nnounce" i], [class*="nnounce" i], [id*="resent" i], [id*="allout" i], [id*="oveName" i], [id*="igText" i]').forEach(el => {
        const cs = getComputedStyle(el);
        cands.push({ id: el.id, cls: String(el.className).slice(0,60), text: String(el.textContent||'').slice(0,80),
                     fontSize: cs.fontSize, visible: cs.display !== 'none' && cs.visibility !== 'hidden' && +cs.opacity > 0,
                     rect: (()=>{ const r = el.getBoundingClientRect(); return { x: Math.round(r.x), y: Math.round(r.y), w: Math.round(r.width), h: Math.round(r.height) }; })() });
      });
      out.announce = cands;
    }catch(e){ out.announce = 'err'; }
    try{
      const C = new Function('return (typeof camera!=="undefined") ? camera : null')();
      if (C) out.camera = { x: +C.position.x.toFixed(2), y: +C.position.y.toFixed(2), z: +C.position.z.toFixed(2), fov: C.fov };
    }catch(e){}
    try{ out.bloom = (window.__bloom) ? { strength: +window.__bloom.strength.toFixed(2), radius: +window.__bloom.radius.toFixed(2), threshold: +window.__bloom.threshold.toFixed(2) } : null; out.bloomEnabled = !!window.__bloomEnabled; }catch(e){}
    try{ out.lightTotal = (out.lights || []).reduce((a, l) => a + (l.intensity || 0), 0); out.lightTotal = +out.lightTotal.toFixed(2); }catch(e){}
    try{ out.crowdMembers = (window.__crowdMembers || []).length; }catch(e){ out.crowdMembers = null; }
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; out.updateCalls = window.__RP.updateCalls; }catch(e){}
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
}

// Clip system probe: are the move clips actually loaded and usable?
function CLIP_PROBE(){
  try{
    const out = {};
    try{ out.studioClips = (typeof STUDIO !== 'undefined' && STUDIO.clips) ? Object.keys(STUDIO.clips).length : null; }catch(e){ out.studioClips = 'err'; }
    try{ out.coreReadyType = typeof window.__coreClipsReady; }catch(e){}
    try{ out.clipExistsFn = typeof window.__clipExists; }catch(e){}
    try{ out.akiJabExists = window.__clipExists ? window.__clipExists('AKI_JAB') : null; }catch(e){}
    try{ out.chokeslamExists = window.__clipExists ? window.__clipExists('WRESTLING_CHOKESLAM_2') : null; }catch(e){}
    try{ out.gzFlag = window.__CLIP_GZ; }catch(e){}
    try{ out.fflate = !!(window.fflate && window.fflate.gunzipSync); }catch(e){}
    try{ out.loadClipFor = typeof window.loadClipFor; }catch(e){}
    return out;
  }catch(e){ return { clipProbeError: String(e.message).slice(0,120) }; }
}

// Inventory of touch controls: ids/classes/text/rects for sticks + buttons.
function TOUCH_UI(){
  try{
    const out = [];
    const seen = new Set();
    document.querySelectorAll('*').forEach(el => {
      const id = (el.id || '').toLowerCase(), cls = String(el.className || '').toLowerCase();
      const txt = String(el.textContent || '').trim().slice(0, 24);
      if (/stick|joy|dodge|light|heavy|finisher|strike|grab|btn|button|pad|ctl|control|run\b|mod\b|rb\b|lb\b/.test(id + ' ' + cls + ' ' + txt.toLowerCase())){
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
  let menuAt = null, selectAt = null, fightAt = null;
  const flush = (phase) => {
    try{
      const report = { phase, menuAt, selectAt, fightAt, log, probes, pageErrors, failedReqs,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
      fs.writeFileSync(path.join(OUT, 'playtest_report.json'), JSON.stringify(report, null, 1));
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
    recordVideo: { dir: OUT, size: { width: 412, height: 915 } }
  });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  await CDP.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: 375000, uploadThroughput: 125000 });
  await CDP.send('Emulation.setCPUThrottlingRate', { rate: 2 });
  page.on('pageerror', e => pageErrors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200) }));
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

  // CDP touch drag: touchStart at (x0,y0), move in steps to (x0+dx, y0+dy), hold, release.
  const touchDrag = async (x0, y0, dx, dy, holdMs) => {
    const steps = 8;
    const pts = [{ x: x0, y: y0, id: 1 }];
    await CDP.send('Input.dispatchTouchEvent', { type: 'touchStart', touchPoints: pts });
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

  // PHASE 0 (RUN 2): the bare URL — it must REDIRECT to BANNON_v150.html now (fix #0).
  // We stay on the redirected page for the whole run: this is the real user path.
  say('phase0: bare URL ' + BARE + ' (expect redirect to v150)');
  try {
    await page.goto(BARE, { waitUntil: 'commit', timeout: 120000 });
  } catch (e) {
    say('bare goto failed (' + String(e.message).slice(0, 80) + ') — retrying in 10s');
    await sleep(10000);
    try { await page.goto(BARE, { waitUntil: 'commit', timeout: 120000 }); }
    catch (e2) {
      say('bare goto failed twice — going direct to v150 (redirect already curl-verified)');
      await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
    }
  }
  await sleep(8000);
  await shot('bare-00.png');
  try {
    const b0 = await page.evaluate(() => ({
      url: location.href,
      title: document.title,
      hasPresent: typeof window.BANNON_PRESENT !== 'undefined',
      announcerDisplay: (() => { const a = document.getElementById('announcer'); return a ? getComputedStyle(a).display : 'no-el'; })(),
      version: window.BANNON_VERSION || null
    }));
    b0.redirected = /BANNON_v150\.html/.test(b0.url);
    say('BARE: ' + JSON.stringify(b0));
    probes.push({ label: 'bare-url', ...b0 });
    if (!b0.redirected) say('WARNING: bare URL did NOT redirect to BANNON_v150.html');
  } catch (e) { say('BARE PROBE FAILED: ' + String(e.message).slice(0, 120)); }
  flush('bare');
  await shot('boot-00.png');

  // PHASE 1: boot to menu (up to 240s) — wait for #bootScreen GONE + gs=menu.
  for (let i = 0; i < 48; i++) {
    await sleep(5000);
    const p = await sample('boot');
    if (p.bootGone && p.gs === 'menu') { menuAt = t(); say('MENU READY at ' + menuAt + 's'); break; }
    if (i % 6 === 5) say('still booting at ' + t() + 's: pct=' + p.bootPct + ' phase=' + p.bootPhase + ' gs=' + p.gs);
  }
  if (!menuAt) say('MENU NEVER READY in 240s');
  await shot('menu.png');
  await sample('menu-ready');
  flush('menu');

  // PHASE 2: select screen.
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
  await sample('select-0s');
  await sleep(8000);
  await shot('select-08s.png');
  await sample('select+8s');
  flush('select');

  // PHASE 3: start the match.
  say('pressing FIGHT (csStart tap)');
  try { await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); }); }
  catch (e) { say('CSSTART TAP FAILED: ' + String(e.message).slice(0, 120)); }
  let retries = 0;
  for (let i = 0; i < 48; i++) {
    await sleep(2500);
    const p = await sample('fight-wait');
    if (p.gs === 'fight') { fightAt = t(); say('FIGHT state at ' + fightAt + 's'); break; }
    if (i % 8 === 7) say('fight wait ' + t() + 's gs=' + p.gs);
  }
  if (!fightAt) say('FIGHT STATE NEVER REACHED in 120s');
  await shot('fight-00.png');
  const p0 = await sample('fight-0s');
  say('fight-0s fighters: ' + JSON.stringify((p0.fighters || []).map(f => ({ n: f.name, st: f.state, x: f.x, z: f.z, proc: f.procSegVisible, procMeshes: f.procSegVisibleMeshes, glbVis: f.modelVisible, glbMeshes: f.visibleMeshes }))));
  say('fight-0s camera: ' + JSON.stringify(p0.camera) + ' bloom: ' + JSON.stringify(p0.bloom) + ' exposure: ' + ((p0.renderer || {}).exposure) + ' lightTotal: ' + p0.lightTotal);
  flush('fight-start');

  // RUN 2: AI GATE — during the entrance, with NO input, P1 hp must not drop (the CPU
  // must not attack a fighter still walking in). Sample over 8s of no input.
  const hp0 = ((await sample('ai-gate-0s')).fighters || [])[0] || {};
  await sleep(8000);
  const hp1 = await sample('ai-gate-8s');
  const hp1f = (hp1.fighters || [])[0] || {};
  say('AI GATE: P1 hp ' + hp0.hp + ' -> ' + hp1f.hp + ' over 8s of no input during entrance (entering=' + hp1f.entering + ')');
  // RUN 2: CLIP SYSTEM — are clips loaded and usable?
  const cp0 = await page.evaluate(CLIP_PROBE).catch(e => ({ err: String(e.message).slice(0,100) }));
  say('CLIPS at fight-0s: ' + JSON.stringify(cp0));
  probes.push({ label: 'clips-fight-0s', ...cp0 });
  try {
    const lc = await page.evaluate(async () => {
      if (typeof window.loadClipFor !== 'function') return { loadClipFor: 'missing' };
      const c = await window.loadClipFor('AKI_JAB');
      return c ? { loaded: true, keys: c.keys ? c.keys.length : null, dur: c.dur || null } : { loaded: false };
    });
    say('loadClipFor(AKI_JAB): ' + JSON.stringify(lc));
    probes.push({ label: 'loadClipFor-AKI_JAB', ...lc });
  } catch (e) { say('loadClipFor test FAILED: ' + String(e.message).slice(0, 120)); }
  flush('ai-gate-clips');

  // PHASE 4: REAL PLAY — touch UI inventory first.
  const ui = await page.evaluate(TOUCH_UI).catch(e => ({ err: String(e.message).slice(0,120) }));
  fs.writeFileSync(path.join(OUT, 'touch_ui.json'), JSON.stringify(ui, null, 1));
  say('touch UI inventory: ' + (Array.isArray(ui) ? ui.length + ' controls' : JSON.stringify(ui).slice(0,120)));
  const findCtl = (re) => {
    if (!Array.isArray(ui)) return null;
    const m = c => re.test((c.id + ' ' + c.cls + ' ' + c.txt).toLowerCase());
    return ui.find(c => c.tag === 'BUTTON' && m(c)) || ui.find(m);   // RUN 3: buttons first — the action-grid container also matches /light/
  };
  const stick = findCtl(/stick|joy/) || (Array.isArray(ui) ? ui.find(c => c.txt === '' && c.w > 90 && c.h > 90 && c.y > 500 && c.x < 150) : null);
  const btnLight = findCtl(/light/);
  const btnHeavy = findCtl(/heavy/);
  const btnGrab = findCtl(/grab/);
  const btnFin = findCtl(/finisher/);
  const btnDodge = findCtl(/dodge/);
  say('stick=' + JSON.stringify(stick) + ' light=' + JSON.stringify(btnLight) + ' heavy=' + JSON.stringify(btnHeavy) + ' grab=' + JSON.stringify(btnGrab) + ' fin=' + JSON.stringify(btnFin));

  // 4a. STICK TEST: drag in 4 directions, probe fighter x/z before/after each.
  if (stick) {
    const cx = stick.x + stick.w / 2, cy = stick.y + stick.h / 2;
    // RUN 2: the FIRST touch skips the entrance (pointerdown) — tap once, let the fighters
    // land in the ring, THEN drive. (Run 1's first drag was consumed by the skip.)
    await touchTap(cx, cy);
    await sleep(3000);
    const skipP = await sample('after-entrance-skip');
    say('after skip: P1 ' + JSON.stringify(((skipP.fighters || [])[0] || {})) + ' P2 ' + JSON.stringify(((skipP.fighters || [])[1] || {})));
    await shot('after-skip.png');
    // RUN 3: instrument the combat path + disable the CPU AI (its gate was verified in run 2).
    const atk = await page.evaluate(() => {
      window.__ATK = { sa: [], rh: [], dmg: [] };
      const A = window.__ATK;
      const nm = f => (f && f.opts && f.opts.name) || (f && f.name) || '?';
      let saW = false, rhW = false, dmgW = false;
      try {
        const F = (typeof Fighter !== 'undefined') ? Fighter : null;   // RUN 4: bare name — window.Fighter doesn't exist (class)
        if (F && F.prototype.startAttack && !F.prototype.startAttack.__atkW) {
          const o = F.prototype.startAttack;
          const w = function (mv) { const r = o.call(this, mv); A.sa.push({ t: +((performance.now()) / 1000).toFixed(1), who: nm(this), move: mv && mv.name, st: this.state, ok: !!r }); return r; };
          w.__atkW = 1; F.prototype.startAttack = w; saW = true;
        }
      } catch (e) {}
      try {
        if (typeof window.registerHit === 'function' && !window.registerHit.__atkW) {
          const o = window.registerHit;
          const w = function (attacker, move) {
            const info = { move: move && move.name, limb: move && move.limb, traj: move && move.traj };
            try { const opp = attacker.opponent(); if (opp) { const dx = opp.x - attacker.x, dz = opp.z - attacker.z; const dist = Math.hypot(dx, dz); const f = attacker.forward(); const dot = dist > 0.001 ? (dx / dist) * f.x + (dz / dist) * f.z : 1; info.dist = +dist.toFixed(2); info.dot = +dot.toFixed(2); info.opp = opp.state; info.inv = +(opp.invuln || 0).toFixed(2); } } catch (e) {}
            A.rh.push({ t: +((performance.now()) / 1000).toFixed(1), who: nm(attacker), ...info });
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
      let aiOff = false, gwFlag = null;
      try { const fs = (typeof fighters !== 'undefined') ? fighters : null; if (fs && fs[1]) { fs[1].updateAI = function () {}; aiOff = true; } } catch (e) {}   // RUN 4: bare name — window.fighters doesn't exist (let/const)
      try { const F2 = (typeof Fighter !== 'undefined') ? Fighter : null; gwFlag = !!(F2 && F2.prototype.update && F2.prototype.update.__grapWatchdog); } catch (e) {}
      return { wrapped: { startAttack: saW, registerHit: rhW, applyDamage: dmgW }, aiOff, watchdogBrickFlag: gwFlag };
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('INSTRUMENT: ' + JSON.stringify(atk));
    probes.push({ label: 'instrument', ...atk });
    const dirs = [ { n: 'up', dx: 0, dy: -60 }, { n: 'down', dx: 0, dy: 60 }, { n: 'left', dx: -60, dy: 0 }, { n: 'right', dx: 60, dy: 0 } ];
    for (const d of dirs) {
      const before = await sample('stick-' + d.n + '-before');
      const b0 = (before.fighters || [])[0] || {};
      await touchDrag(cx, cy, d.dx, d.dy, 1500);
      await sleep(500);
      const after = await sample('stick-' + d.n + '-after');
      const a0 = (after.fighters || [])[0] || {};
      say('STICK ' + d.n + ': P1 (' + b0.x + ',' + b0.z + ') -> (' + a0.x + ',' + a0.z + ') state ' + b0.state + '->' + a0.state);
      await shot('stick-' + d.n + '.png');
    }
  } else say('STICK NOT FOUND in touch UI inventory — cannot drive movement');
  flush('stick-test');

  // RUN 2: CLOSE RANGE first — run 1's attacks may have whiffed (fighters apart at 1fps).
  // Walk P1 toward P2 until the gap is under 1.0, then strike.
  const distOf = async () => {
    const q = await page.evaluate(() => {
      const fs = (typeof fighters !== 'undefined') ? fighters : [];
      const f0 = fs[0] || {}, f1 = fs[1] || {};
      return { f0: { x: f0.x, z: f0.z, state: f0.state, hp: f0.hp }, f1: { x: f1.x, z: f1.z, state: f1.state, hp: f1.hp } };
    }).catch(() => ({ f0: {}, f1: {} }));
    const { f0, f1 } = q;
    return { d: Math.hypot((f0.x || 0) - (f1.x || 0), (f0.z || 0) - (f1.z || 0)), f0, f1 };
  };
  const closeRange = async () => {
    if (!stick) return null;
    const cx = stick.x + stick.w / 2, cy = stick.y + stick.h / 2;
    for (let i = 0; i < 16; i++) {
      const { d, f0, f1 } = await distOf();
      say('RANGE try ' + i + ': gap ' + d.toFixed(2) + ' P1 (' + f0.x + ',' + f0.z + ',' + f0.state + ' hp=' + f0.hp + ') P2 (' + f1.x + ',' + f1.z + ',' + f1.state + ')');
      if (d < 1.2) return d;   // strikes reach 1.45 — no need to get closer (run 4/5 overshot INTO P2)
      if (f0.state === 'down') { say('RANGE: P1 is DOWN — stopping the approach'); return d; }
      const dx = (f1.x - f0.x), dz = (f1.z - f0.z);
      const mag = Math.hypot(dx, dz) || 1;
      await touchDrag(cx, cy, Math.round(30 * dx / mag), Math.round(30 * dz / mag), 300);   // RUN 6: small drags — the 1.2s drags took ~40s wall-clock under load and P1 walked 3+ units
      await sleep(300);
    }
    const { d } = await distOf();
    return d;
  };
  const dmgLog = async (label) => {
    const dl = await page.evaluate(() => window.__ATK ? window.__ATK.dmg.slice(-12) : null).catch(() => null);
    if (dl) { say('DMGLOG ' + label + ': ' + JSON.stringify(dl)); probes.push({ label: 'dmglog-' + label, dmg: dl }); }
  };
  const rapidSample = async (label, ms) => {
    const samples = [];
    const end = Date.now() + ms;
    while (Date.now() < end) {
      const p = await probe();
      const f0 = (p.fighters || [])[0] || {}, f1 = (p.fighters || [])[1] || {};
      samples.push({ t: p.t, p1: f0.state, clip: f0.clip || '-', p1hp: f0.hp, p2: f1.state, p2hp: f1.hp });
      await sleep(150);
    }
    probes.push({ label, rapid: samples });
    return samples;
  };
  const strikeTest = async (name, btn) => {
    if (!btn) { say('ATTACK ' + name + ': button not found'); return; }
    const cx = btn.x + btn.w / 2, cy = btn.y + btn.h / 2;
    const gap = await closeRange();
    say('ATK ' + name + ': gap before tap = ' + (gap != null ? gap.toFixed(2) : 'n/a'));
    const before = await sample('atk-' + name + '-before');
    const b1 = (before.fighters || [])[1] || {};
    const atkBase = await page.evaluate(() => window.__ATK ? { sa: window.__ATK.sa.length, rh: window.__ATK.rh.length, dmg: window.__ATK.dmg.length } : null).catch(() => null);
    await touchTap(cx, cy);
    await shot('atk-' + name + '-mid.png');
    const samples = await rapidSample('atk-' + name + '-rapid', 12000);   // RUN 6: an attack takes ~9 real seconds at 1fps (dt clamp) — 3s only saw the windup
    const atkNew = atkBase ? await page.evaluate((b) => ({ sa: window.__ATK.sa.slice(b.sa), rh: window.__ATK.rh.slice(b.rh), dmg: window.__ATK.dmg.slice(b.dmg) }), atkBase).catch(() => null) : null;
    if (atkNew) { say('ATK ' + name + ' INSTRUMENT: startAttack=' + JSON.stringify(atkNew.sa) + ' registerHit=' + JSON.stringify(atkNew.rh) + ' damage=' + JSON.stringify(atkNew.dmg)); probes.push({ label: 'atk-' + name + '-instrument', ...atkNew }); }
    const after = await sample('atk-' + name + '-after');
    const a0 = (after.fighters || [])[0] || {}, a1 = (after.fighters || [])[1] || {};
    const states = [...new Set(samples.map(s => s.p1))].join(',');
    const clips = [...new Set(samples.map(s => s.clip))].join(',');
    const hpDrop = (b1.hp != null && a1.hp != null) ? (b1.hp - a1.hp).toFixed(1) : 'n/a';
    say('ATK ' + name + ': P1 states [' + states + '] clips [' + clips + '] P2 hp ' + b1.hp + '->' + a1.hp + ' (drop ' + hpDrop + ') P2 state ' + a1.state);
    await shot('atk-' + name + '-after.png');
  };
  // RUN 7: ROLLUP REGRESSION — follow-up #4 removed 'idle'/'walk' from VULNERABLE, so the
  // CPU must NOT roll P1 up for merely standing near it. Close to <1.30 (rollup reach),
  // stand idle 20s (the BANNON_PINS interval ticks every 33ms with a 9s window — a rollup
  // would have fired several times over in run 6), and watch P1's state + hp.
  try {
    const rg = await closeRange();
    say('ROLLUP-CHECK: gap before idle watch = ' + (rg != null ? rg.toFixed(2) : 'n/a'));
    let rolled = false, minHp = null;
    for (let i = 0; i < 10; i++) {
      await sleep(2000);
      const rp = await sample('rollup-wait-' + ((i + 1) * 2) + 's');
      const rf = (rp.fighters || [])[0] || {}, ro = (rp.fighters || [])[1] || {};
      if (minHp == null || rf.hp < minHp) minHp = rf.hp;
      say('ROLLUP-CHECK +' + ((i + 1) * 2) + 's: P1 ' + rf.state + ' hp=' + rf.hp + ' | P2 ' + ro.state + ' hp=' + ro.hp);
      if (rf.state === 'pinnedDown' || rf.state === 'down' || (rf.hp != null && rf.hp < 9990)) rolled = true;
    }
    say('ROLLUP-CHECK VERDICT: ' + (rolled ? 'FAILED — P1 was rolled up/pinned or took damage (minHp=' + minHp + ')' : 'PASSED — P1 stood idle next to the CPU for 20s, no rollup, hp stayed 10000'));
    await shot('rollup-check.png');
  } catch (e) { say('ROLLUP-CHECK FAILED: ' + String(e.message).slice(0, 120)); }
  flush('rollup-check');

  await strikeTest('light', btnLight);
  await dmgLog('after-light');
  await strikeTest('heavy', btnHeavy);
  await dmgLog('after-heavy');
  // grab + finisher + dodge: single taps (the watchdog phase below covers the grab in depth)
  for (const a of [{ n: 'grab', b: btnGrab }, { n: 'finisher', b: btnFin }, { n: 'dodge', b: btnDodge }]) {
    if (!a.b) { say('ATTACK ' + a.n + ': button not found'); continue; }
    const cx = a.b.x + a.b.w / 2, cy = a.b.y + a.b.h / 2;
    const before = await sample('atk-' + a.n + '-before');
    const b0 = (before.fighters || [])[0] || {}, b1 = (before.fighters || [])[1] || {};
    await touchTap(cx, cy);
    await sleep(700);
    await shot('atk-' + a.n + '-mid.png');
    await sleep(1200);
    const after = await sample('atk-' + a.n + '-after');
    const a0 = (after.fighters || [])[0] || {}, a1 = (after.fighters || [])[1] || {};
    say('ATK ' + a.n + ': P1 ' + b0.state + '->' + a0.state + ' (stage ' + a0.grappleStage + ') | P2 hp ' + b1.hp + '->' + a1.hp + ' state ' + a1.state);
    await shot('atk-' + a.n + '-after.png');
  }
  flush('attack-test');

  // RUN 2: GRAPPLE WATCHDOG — grab, advance to stage 2 with a strike tap, then NO input.
  // The hold must resolve on its own within ~6s of game time (auto-deliver stage 2/3).
  try {
    if (btnGrab && btnLight) {
      const g0 = await sample('watchdog-0s');
      const g0f = (g0.fighters || [])[0] || {};
      if (!g0f.grappling) {
        const wdGap = await closeRange();   // RUN 3: grab needs dist < 1.6 — close first
        say('WATCHDOG: gap before grab = ' + (wdGap != null ? wdGap.toFixed(2) : 'n/a'));
        const gx = btnGrab.x + btnGrab.w / 2, gy = btnGrab.y + btnGrab.h / 2;
        await touchTap(gx, gy);
        await sleep(1500);
      }
      const g1 = await sample('watchdog-grabbed');
      const g1f = (g1.fighters || [])[0] || {};
      say('WATCHDOG: after grab P1 state=' + g1f.state + ' grappling=' + g1f.grappling + ' stage=' + g1f.grappleStage);
      if (g1f.grappling && g1f.grappleStage === 1) {
        const lx = btnLight.x + btnLight.w / 2, ly = btnLight.y + btnLight.h / 2;
        await touchTap(lx, ly);   // pick a position -> stage 2
        await sleep(1500);
        const g2 = await sample('watchdog-stage2');
        say('WATCHDOG: after position pick P1 state=' + ((g2.fighters || [])[0] || {}).state + ' stage=' + ((g2.fighters || [])[0] || {}).grappleStage);
      }
      // now NO input for up to 60s: the watchdog fires at 6 REAL seconds (wall clock),
      // then the deliver itself takes ~40 real seconds at 1fps (game time is 20x slow)
      let resolved = false, heldAtStart = false;
      const wd0 = await page.evaluate(() => { const fs = (typeof fighters !== 'undefined') ? fighters : []; const f = fs[0] || {}; return { grappling: !!f.grappling, stage: f.grappleStage, holdT: f._gwT, gwStage: f._gwStage }; }).catch(() => ({}));
      heldAtStart = !!wd0.grappling;
      say('WATCHDOG: hold established=' + heldAtStart + ' stage=' + wd0.stage + ' _gwT=' + wd0.holdT + ' _gwStage=' + wd0.gwStage);
      for (let i = 0; i < 30; i++) {
        await sleep(2000);
        const gp = await sample('watchdog-wait-' + ((i + 1) * 2) + 's');
        const gf = (gp.fighters || [])[0] || {}, go = (gp.fighters || [])[1] || {};
        const ht = await page.evaluate(() => { const fs = (typeof fighters !== 'undefined') ? fighters : []; const f = fs[0] || {}; return f._gwT; }).catch(() => null);
        say('WATCHDOG +' + ((i + 1) * 2) + 's: P1 ' + gf.state + ' grappling=' + gf.grappling + ' stage=' + gf.grappleStage + ' holdT=' + (ht != null ? ht.toFixed(1) : 'n/a') + ' | P2 ' + go.state + ' hp=' + go.hp);
        if (heldAtStart && !gf.grappling && gf.state !== 'grab' && go.state !== 'grabbed') { resolved = true; break; }
      }
      say('WATCHDOG VERDICT: ' + (!heldAtStart ? 'NO HOLD ESTABLISHED — test invalid' : resolved ? 'RESOLVED (hold ended without input)' : 'STILL HELD after 60s — watchdog did NOT fire'));
      await shot('watchdog-end.png');
    } else say('WATCHDOG: grab/light button missing, skipped');
  } catch (e) { say('WATCHDOG TEST FAILED: ' + String(e.message).slice(0, 120)); }
  flush('watchdog-test');

  // RUN 5: STUCK-DOWN TEST — reproduce run 4's stuck state (state='down', ragdoll=false,
  // hp left) and check the 8s safety pops P1 up. (Deliberate state injection: this is
  // the exact state run 4 found P1 in for 170s+.)
  try {
    const sd0 = await page.evaluate(() => {
      const fs = (typeof fighters !== 'undefined') ? fighters : [];
      const f = fs[0];
      if (!f) return { err: 'no P1' };
      f.state = 'down'; f.stateTime = 0; f.ragdoll = false; f._groundT = 0; f.downStage = 0;
      if ((f.hp || 0) <= 0) f.hp = Math.round((f.maxHp || 10000) * 0.55);
      return { state: f.state, ragdoll: !!f.ragdoll, hp: f.hp };
    }).catch(e => ({ err: String(e.message).slice(0, 100) }));
    say('STUCK-DOWN: injected ' + JSON.stringify(sd0));
    let upAt = null;
    for (let i = 0; i < 10; i++) {
      await sleep(2000);
      const sp = await sample('stuckdown-wait-' + ((i + 1) * 2) + 's');
      const sf = (sp.fighters || [])[0] || {};
      say('STUCK-DOWN +' + ((i + 1) * 2) + 's: P1 ' + sf.state + ' ragdoll=' + sf.ragdoll + ' downT=' + sf.downT + ' getupStage=' + sf.getupStage + ' hp=' + sf.hp);
      if (sf.state !== 'down') { upAt = (i + 1) * 2; break; }
    }
    say('STUCK-DOWN VERDICT: ' + (upAt ? 'P1 GOT UP after ~' + upAt + 's (safety fired)' : 'STILL DOWN after 20s — safety did NOT fire'));
    await shot('stuckdown-end.png');
  } catch (e) { say('STUCK-DOWN TEST FAILED: ' + String(e.message).slice(0, 120)); }
  flush('stuckdown-test');

  // 4b2. FIGHT FORENSICS: orphan fighter roots in the scene? What element is on top at
  // screen centre? Any visible element with a giant font? (Settles the giant-text + proc questions.)
  try {
    const fx = await page.evaluate(() => {
      const out = {};
      try {
        const S = new Function('return (typeof scene!=="undefined") ? scene : null')();
        if (S) {
          let roots = 0, bmesh = 0, bmeshVis = 0, segRoots = 0;
          const names = [];
          S.traverse(o => {
            if (o.userData && o.userData.fighterRoot) roots++;
            if (o.name && /fighter|wrestler|_bmesh|procbody/i.test(o.name)) names.push(o.name);
          });
          try { const F = (typeof fighters !== 'undefined') ? fighters : [];
            out.liveFighters = F.length;
            out.fighterRootsInScene = F.filter(f => f.root && f.root.parent === S).length;
            F.forEach(f => { if (f._bmesh) { bmesh++; if (f._bmesh.visible) bmeshVis++; } });
          } catch (e) {}
          out.sceneChildren = S.children.length;
          out.namedFighterObjs = names.slice(0, 20);
          out.bmeshCount = bmesh; out.bmeshVisibleCount = bmeshVis;
        }
      } catch (e) { out.sceneErr = String(e.message).slice(0, 100); }
      try {
        const el = document.elementFromPoint(206, 450);
        out.centerTop = el ? { tag: el.tagName, id: el.id, cls: String(el.className).slice(0, 60),
          text: String(el.textContent || '').slice(0, 60), fontSize: getComputedStyle(el).fontSize } : null;
      } catch (e) { out.centerTop = 'err'; }
      try {
        const big = [];
        document.querySelectorAll('body *').forEach(el => {
          if (el.children.length) return;
          const cs = getComputedStyle(el);
          const fs = parseFloat(cs.fontSize);
          if (fs >= 30 && cs.display !== 'none' && cs.visibility !== 'hidden' && +cs.opacity > 0) {
            const t = String(el.textContent || '').trim();
            if (t) big.push({ tag: el.tagName, id: el.id, cls: String(el.className).slice(0, 40), fs: cs.fontSize, text: t.slice(0, 60) });
          }
        });
        out.giantText = big.slice(0, 12);
      } catch (e) { out.giantText = 'err'; }
      return out;
    });
    say('FORENSICS: ' + JSON.stringify(fx));
    probes.push({ label: 'fight-forensics', ...fx });
  } catch (e) { say('FORENSICS FAILED: ' + String(e.message).slice(0, 120)); }
  await shot('fight-forensics.png');

  // 4c. Let the fight run 20s, sample periodically (CPU behavior, giant text).
  for (let i = 1; i <= 4; i++) {
    await sleep(5000);
    const p = await sample('fight-run-' + (i * 5) + 's');
    const ann = (p.announce || []).filter(x => x.visible).map(x => x.text + ' @' + x.fontSize);
    say('run +' + (i * 5) + 's: P1 ' + JSON.stringify((p.fighters || [])[0] || {}).slice(0, 160) + ' announce: ' + (ann.join(' | ') || 'none'));
  }
  await shot('fight-end.png');
  flush('fight-run');

  // wrap up
  const fin = await page.evaluate(() => {
    try{
      const S = window.__RP, d = S.dts.slice().sort((a, b) => a - b);
      const pct = q => d.length ? +d[Math.min(d.length - 1, Math.floor(d.length * q))].toFixed(1) : 0;
      return { frames: S.frames, seconds: +((performance.now() - S.t0) / 1000).toFixed(1),
        fps: +(S.frames / Math.max(0.001, (performance.now() - S.t0) / 1000)).toFixed(2),
        frameMs: { p50: pct(0.5), p90: pct(0.9), p99: pct(0.99), worst: d.length ? +d[d.length - 1].toFixed(1) : 0 },
        stalls: S.stalls, stallCount: S.stalls.length,
        errors: S.errors.slice(0, 20), errorCount: S.errors.length,
        warns: S.warns.slice(0, 10), warnCount: S.warns.length,
        throws: S.throws.slice(0, 20), throwCount: S.throws.length,
        updateCalls: S.updateCalls, ctxLost: S.ctxLost, ctxRestored: S.ctxRestored };
    }catch(e){ return { finError: String(e.message).slice(0, 120) }; }
  }).catch(e => ({ finError: 'evaluate failed: ' + String(e.message).slice(0, 120) }));

  const report = { phase: 'done', menuAt, selectAt, fightAt, log, probes, fin, pageErrors, failedReqs,
    shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
  fs.writeFileSync(path.join(OUT, 'playtest_report.json'), JSON.stringify(report, null, 1));
  const vid = await page.video();
  await ctx.close();
  await browser.close();
  try {
    const vpath = await vid.path();
    const nice = path.join(OUT, 'playtest_v2_run7.webm');
    fs.renameSync(vpath, nice);
    report.video = nice;
    fs.writeFileSync(path.join(OUT, 'playtest_report.json'), JSON.stringify(report, null, 1));
    say('video -> ' + nice);
  } catch (e) { say('video save failed: ' + String(e.message).slice(0, 100)); }
  say('DONE. menuAt=' + menuAt + ' selectAt=' + selectAt + ' fightAt=' + fightAt +
      ' fps=' + (fin.fps || '?') + ' stalls=' + (fin.stallCount || '?') +
      ' pageErrors=' + pageErrors.length + ' failedReqs=' + failedReqs.length +
      ' ctxLost=' + ((fin.ctxLost || []).length) + ' throws=' + (fin.throwCount || 0));
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
