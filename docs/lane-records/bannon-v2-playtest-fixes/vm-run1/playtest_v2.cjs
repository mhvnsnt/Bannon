// playtest_v2.cjs — REAL playtest of the LIVE v2 build (Mars's ~08:30 phone session).
// Plays http://132.145.194.139/bannon-v2/BANNON_v150.html under phone conditions
// (412x915, Slow 4G, CPU 2x): menu -> select -> fight, then DRIVES the game —
// stick movement in 4 directions, light/heavy/grab/finisher — and probes whether
// anything actually happens. Records video + screenshots + a JSON report.
// Run: NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome node playtest_v2.cjs
const http = require('http');
const fs = require('fs');
const path = require('path');

const URL = process.env.BANNON_URL || 'http://132.145.194.139/bannon-v2/BANNON_v150.html';
const BARE = process.env.BANNON_BARE || 'http://132.145.194.139/bannon-v2/';
const OUT = path.join(__dirname, 'evidence');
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
                   vx: (f.vx != null) ? +f.vx.toFixed(3) : null, vz: (f.vz != null) ? +f.vz.toFixed(3) : null };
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
    try{ out.crowdMembers = (window.__crowdMembers || []).length; }catch(e){ out.crowdMembers = null; }
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; out.updateCalls = window.__RP.updateCalls; }catch(e){}
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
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

  // PHASE 0: the bare URL — what Mars actually opened. Which file serves? Router present?
  say('phase0: bare URL ' + BARE);
  await page.goto(BARE, { waitUntil: 'commit', timeout: 120000 });
  await sleep(8000);
  await shot('bare-00.png');
  try {
    const b0 = await page.evaluate(() => ({
      title: document.title,
      hasPresent: typeof window.BANNON_PRESENT !== 'undefined',
      announceSrc: (typeof announce === 'function') ? String(announce).slice(0, 200) : typeof announce,
      announcerDisplay: (() => { const a = document.getElementById('announcer'); return a ? getComputedStyle(a).display : 'no-el'; })(),
      announcerText: (() => { const a = document.getElementById('announce-text'); return a ? a.textContent : null; })(),
      comboDisplay: (() => { const c = document.getElementById('combo-display'); return c ? getComputedStyle(c).display : 'no-el'; })(),
      version: window.BANNON_VERSION || null
    }));
    say('BARE: ' + JSON.stringify(b0));
    probes.push({ label: 'bare-url', ...b0 });
  } catch (e) { say('BARE PROBE FAILED: ' + String(e.message).slice(0, 120)); }
  flush('bare');

  say('goto LIVE v2 ' + URL);
  await page.goto(URL, { waitUntil: 'commit', timeout: 120000 });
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
  flush('fight-start');

  // PHASE 4: REAL PLAY — touch UI inventory first.
  const ui = await page.evaluate(TOUCH_UI).catch(e => ({ err: String(e.message).slice(0,120) }));
  fs.writeFileSync(path.join(OUT, 'touch_ui.json'), JSON.stringify(ui, null, 1));
  say('touch UI inventory: ' + (Array.isArray(ui) ? ui.length + ' controls' : JSON.stringify(ui).slice(0,120)));
  const findCtl = (re) => (Array.isArray(ui) ? ui.find(c => re.test((c.id + ' ' + c.cls + ' ' + c.txt).toLowerCase())) : null);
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

  // 4b. ATTACK TEST: tap each attack button, watch for animation/feedback/giant text.
  const attacks = [ { n: 'light', b: btnLight }, { n: 'heavy', b: btnHeavy }, { n: 'grab', b: btnGrab }, { n: 'finisher', b: btnFin }, { n: 'dodge', b: btnDodge } ];
  for (const a of attacks) {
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
    const ann = (after.announce || []).filter(x => x.visible).map(x => x.text + ' @' + x.fontSize);
    say('ATK ' + a.n + ': P1 state ' + b0.state + '->' + a0.state + ' clip ' + (b0.clip || '-') + '->' + (a0.clip || '-') +
        ' | P2 hp ' + b1.hp + '->' + a1.hp + ' state ' + b1.state + '->' + a1.state +
        ' | announce: ' + (ann.length ? ann.join(' | ') : 'none visible'));
    await shot('atk-' + a.n + '-after.png');
  }
  flush('attack-test');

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
    const nice = path.join(OUT, 'playtest_v2.webm');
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
