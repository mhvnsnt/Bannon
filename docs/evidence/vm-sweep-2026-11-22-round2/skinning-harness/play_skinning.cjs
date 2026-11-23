// play_skinning.cjs — SKINNING play session: boot -> menu -> select -> fight,
// long fight observation (screenshot every ~5s + video + continuous inputs)
// to catalog visible model defects (skin stretch, weight pull, triangle
// glitches, clipping, broken joints). Adapted from the deploy lane's
// deploy_verify_live.cjs (same phone conditions: 412x915, Slow 4G, CPU 2x).
// Env: SKIN_ROOT (default /var/www/bannon), SKIN_OUT, SKIN_PORT (8936),
// SKIN_LABEL (default live-m1), SKIN_FIGHT_SECS (default 75),
// SKIN_PICK1 / SKIN_PICK2 (roster names to click, '' = defaults).
// Run on Oracle VM:
//   NODE_PATH=/home/ubuntu/bannon-deploy-harness/node_modules \
//   BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   SKIN_ROOT=/var/www/bannon SKIN_OUT=/home/ubuntu/bannon-skinning-harness/live-m1 \
//   SKIN_PORT=8936 SKIN_LABEL=live-m1 node play_skinning.cjs
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = process.env.SKIN_ROOT || '/var/www/bannon';
const FALLBACK = ROOT;
const OUT = process.env.SKIN_OUT || '/home/ubuntu/bannon-skinning-harness/live-m1';
const PORT = parseInt(process.env.SKIN_PORT || '8936', 10);
const LABEL = process.env.SKIN_LABEL || 'live-m1';
const FIGHT_SECS = parseInt(process.env.SKIN_FIGHT_SECS || '75', 10);
const PICK1 = process.env.SKIN_PICK1 || '';
const PICK2 = process.env.SKIN_PICK2 || '';
fs.mkdirSync(OUT, { recursive: true });

const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.fbx':'application/octet-stream','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain' };
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    let f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) {
      f = path.join(FALLBACK, p);
      if (!f.startsWith(FALLBACK) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
    }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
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
  const iv = setInterval(attachCtx, 500); setTimeout(()=>clearInterval(iv), 60000);
  const arm = () => {
    try{
      const F = new Function('return typeof Fighter!=="undefined"?Fighter:null')();
      if (F && F.prototype && typeof F.prototype.update === 'function' && !F.prototype.update.__rp){
        const o = F.prototype.update;
        const w = function(){ S.updateCalls++; try{ return o.apply(this, arguments); }
          catch(e){ S.throws.push({ where:'Fighter.update', msg: String((e && e.message) || e).slice(0,200),
            stack: String((e && e.stack) || '').split('\n').slice(1,4).join(' | ').slice(0,300) }); throw e; } };
        w.__rp = 1; for (const k in o){ try{ w[k] = o[k]; }catch(_){} }
        F.prototype.update = w;
      }
    }catch(e){}
  };
  arm(); const iv2 = setInterval(arm, 500); setTimeout(()=>clearInterval(iv2), 60000);
}

function PROBE(){
  try{
    const out = { t: 0 };
    try{ out.t = +((performance.now() - window.__RP.t0)/1000).toFixed(1); }catch(e){}
    try{ out.gs = new Function('return gameState')(); }catch(e){ out.gs = null; }
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      out.fighters = F.slice(0, 2).map(f => {
        try{
          const ud = (f.model && f.model.userData) || {};
          let skinned = 0, visibleMeshes = 0;
          try{ if (f.model && f.model.traverse) f.model.traverse(x => { if (x.isSkinnedMesh) skinned++; if (x.isMesh && x.visible) visibleMeshes++; }); }catch(e){}
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
                   x: +(f.x||0).toFixed(2), z: +(f.z||0).toFixed(2),
                   hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   skinned, visibleMeshes, modelVisible: f.model ? !!f.model.visible : null,
                   requested: !!f._charModelRequested, failed: !!f._modelFailed,
                   stalled: !!f._modelStalled, forceProc: !!f._forceProc,
                   url: (f.modelUrl || '').split('/').pop() || null,
                   procVisible: (f.seg && f.seg.visible !== undefined) ? !!f.seg.visible : null,
                   bmeshVisible: (f._bmesh && f._bmesh.visible !== undefined) ? !!f._bmesh.visible : null };
        }catch(e){ return { name: '?', err: 1 }; }
      });
    }catch(e){ out.fighters = []; }
    try{
      const K = window.BANNON_KAYKIT;
      out.kaykit = K ? { ready: !!K.ready, failed: !!K.failed, members: (K.members||[]).length,
                         slots: (K.slots||[]).length, mixers: (K._mixers||[]).length } : null;
    }catch(e){ out.kaykit = 'err'; }
    try{ out.crowdIMs = (window.__crowdIMs || []).length; }catch(e){ out.crowdIMs = null; }
    try{ out.crowdMembers = (window.__crowdMembers || []).length; }catch(e){ out.crowdMembers = null; }
    try{
      const R = new Function('return (typeof renderer!=="undefined") ? renderer : null')();
      out.renderer = R ? { calls: R.info.render.calls, tris: R.info.render.triangles,
                           geos: R.info.memory.geometries, texs: R.info.memory.textures } : null;
    }catch(e){ out.renderer = null; }
    try{
      const bs = document.getElementById('bootScreen');
      out.bootVisible = !!(bs && bs.offsetParent !== null);
      out.bootText = bs ? String(bs.innerText || '').slice(0, 80).replace(/\n/g, ' ') : null;
    }catch(e){}
    try{
      const rt = document.getElementById('roundTimer');
      out.clock = rt ? String(rt.textContent || '').trim().slice(0, 12) : null;
    }catch(e){}
    try{
      const cs = document.getElementById('charSelect');
      if (cs) {
        const st = getComputedStyle(cs);
        const r = cs.getBoundingClientRect();
        out.selectOpen = cs.classList.contains('show') || (st.display !== 'none' && st.visibility !== 'hidden' && r.height > 100);
      } else out.selectOpen = false;
      const chip = document.getElementById('csModelStatus');
      out.loadChip = chip ? String(chip.textContent || '').slice(0, 120) : null;
    }catch(e){}
    try{ out.loadGate = window.BANNON_LOAD_GATE ? window.BANNON_LOAD_GATE.stats() : null; }catch(e){ out.loadGate = null; }
    try{ out.playability = window.BANNON_PLAYABILITY ? { stats: window.BANNON_PLAYABILITY.stats(), status: window.BANNON_PLAYABILITY.status() } : null; }catch(e){ out.playability = null; }
    try{
      const ls = document.getElementById('bannonLoadScreen');
      const ph = document.getElementById('bannonLoadPhase');
      const rows = document.getElementById('bannonLoadRows');
      const btns = document.getElementById('bannonLoadBtns');
      out.loadScreen = ls ? { visible: ls.style.display !== 'none',
        phase: ph ? String(ph.textContent || '').slice(0, 40) : null,
        rows: rows ? String(rows.innerText || '').replace(/\n/g, ' | ').slice(0, 160) : null,
        btnsVisible: !!(btns && btns.style.display !== 'none') } : null;
    }catch(e){ out.loadScreen = null; }
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; out.updateCalls = window.__RP.updateCalls; }catch(e){}
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
}

// Robust menu/select visibility checks. NOTE: the deploy harness's menu check
// used bootScreen.offsetParent, which is ALWAYS null for position:fixed
// elements — so it declared "menu" while the boot screen was still up at 15%,
// and the btnFight tap was swallowed. These checks use computed style + rects.
function MENU_READY(){
  try{
    const gs = new Function('return gameState')();
    const bs = document.getElementById('bootScreen');
    let bootGone = true;
    if (bs) {
      const cs = getComputedStyle(bs);
      bootGone = (cs.display === 'none' || cs.visibility === 'hidden' || parseFloat(cs.opacity) === 0);
    }
    const b = document.getElementById('btnFight');
    let btnOk = false;
    if (b) {
      const r = b.getBoundingClientRect();
      const cs = getComputedStyle(b);
      btnOk = r.width > 10 && r.height > 10 && cs.display !== 'none' && cs.visibility !== 'hidden';
    }
    return { gs, bootGone, btnOk, ready: gs === 'menu' && bootGone && btnOk };
  }catch(e){ return { ready: false, err: String(e.message).slice(0,80) }; }
}
function SELECT_VISIBLE(){
  try{
    const cs = document.getElementById('charSelect');
    if (!cs) return { open: false, why: 'no-el' };
    const st = getComputedStyle(cs);
    const r = cs.getBoundingClientRect();
    const open = cs.classList.contains('show') || (st.display !== 'none' && st.visibility !== 'hidden' && r.height > 100);
    return { open, cls: String(cs.className).slice(0,60), display: st.display, h: Math.round(r.height) };
  }catch(e){ return { open: false, err: String(e.message).slice(0,80) }; }
}
function PICK_ROSTER(name){
  try{
    const grid = document.getElementById('csRoster');
    if (!grid) return 'no-grid';
    const cards = Array.from(grid.querySelectorAll('*')).filter(el => {
      const t = (el.innerText || '').trim();
      return t && t.toLowerCase().includes(name.toLowerCase()) && el.children.length <= 3;
    });
    if (!cards.length) return 'not-found:' + name;
    // prefer the smallest matching element (closest to a leaf card)
    cards.sort((a, b) => (a.innerText.length - b.innerText.length));
    cards[0].click();
    return 'clicked:' + name + ' (' + (cards[0].innerText || '').trim().slice(0, 40) + ')';
  }catch(e){ return 'err:' + String(e.message).slice(0, 80); }
}

(async () => {
  const { chromium } = require('playwright');
  const srv = await serve(PORT);
  const T0 = Date.now();
  const t = () => +((Date.now() - T0)/1000).toFixed(1);
  const log = [];
  const say = (m) => { log.push({ t: t(), what: m }); console.log('[' + t() + 's] ' + m); };
  const probes = [];
  const pageErrors = [], failedReqs = [];
  let menuAt = null, selectAt = null, fightAt = null;
  const flush = (phase) => {
    try{
      const report = { label: LABEL, root: ROOT, phase, menuAt, selectAt, fightAt,
        pick1: PICK1, pick2: PICK2, fightSecs: FIGHT_SECS, log, probes, pageErrors, failedReqs,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
      fs.writeFileSync(path.join(OUT, 'skin_report.json'), JSON.stringify(report, null, 1));
      say('report flushed (' + phase + ', ' + probes.length + ' probes)');
    }catch(e){ say('FLUSH FAILED: ' + String(e.message).slice(0, 100)); }
  };

  const browser = await chromium.launch({
    executablePath: process.env.BANNON_CHROMIUM,
    args: ['--use-gl=angle', '--use-angle=swiftshader', '--no-sandbox', '--no-proxy-server',
           '--proxy-bypass-list=<-loopback>', '--autoplay-policy=no-user-gesture-required',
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

  const rapierDir = '/home/ubuntu/bannon-easymoves/node_modules/@dimforge/rapier3d-compat';
  const esFile = path.join(rapierDir, 'rapier.es.js');
  const wasmFile = path.join(rapierDir, 'rapier_wasm3d_bg.wasm');
  if (fs.existsSync(esFile) && fs.existsSync(wasmFile)) {
    await page.route('https://esm.sh/@dimforge/rapier3d-compat@0.14.0', async (route) => {
      await route.fulfill({ contentType: 'text/javascript', body: fs.readFileSync(esFile) });
    });
    await page.route('**/rapier_wasm3d_bg.wasm', async (route) => {
      await route.fulfill({ contentType: 'application/wasm', body: fs.readFileSync(wasmFile) });
    });
  }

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

  say('SKINNING PLAY ' + LABEL + ' root=' + ROOT + ' fightSecs=' + FIGHT_SECS + ' pick1=' + (PICK1 || '-') + ' pick2=' + (PICK2 || '-'));
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  await sleep(2000);
  await shot('boot-00.png');
  await sample('boot-0s');

  // PHASE 1: boot to menu (up to ~180s) — wait for the REAL menu: gameState
  // menu AND boot screen actually gone AND btnFight visible.
  for (let i = 0; i < 36; i++) {
    await sleep(5000);
    const mr = await page.evaluate(MENU_READY).catch(() => ({ ready: false }));
    const p = await sample('boot');
    p.menuReady = mr;
    if (mr.ready) { menuAt = t(); say('MENU reached at ' + menuAt + 's (boot gone, btnFight visible)'); break; }
  }
  if (!menuAt) say('MENU NOT REACHED in 180s');
  await shot('menu.png');
  await sample('menu');
  flush('menu');

  // PHASE 2: select screen — models are close up here; take several shots.
  // Fallback chain if the tap doesn't open it: openSelect() direct call, then
  // a real Playwright tap on #btnFight.
  say('opening select screen (btnFight tap)');
  try { await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); }); }
  catch (e) { say('BTNFIGHT TAP FAILED (continuing): ' + String(e.message).slice(0, 120)); }
  const waitSelect = async (budgetMs, tag) => {
    const end = Date.now() + budgetMs;
    while (Date.now() < end) {
      await sleep(2500);
      const sv = await page.evaluate(SELECT_VISIBLE).catch(() => ({ open: false }));
      const p = await sample('select-wait-' + tag);
      p.selectVisible = sv;
      if (sv.open) { selectAt = t(); say('SELECT open at ' + selectAt + 's (' + tag + ', ' + JSON.stringify(sv) + ')'); return true; }
    }
    return false;
  };
  let opened = await waitSelect(15000, 'tap');
  if (!opened) {
    say('SELECT not open after tap — trying openSelect() directly');
    try { const r = await page.evaluate(() => (typeof openSelect === 'function') ? (openSelect(), 'called') : 'no-fn'); say('openSelect: ' + r); }
    catch (e) { say('openSelect FAILED: ' + String(e.message).slice(0, 120)); }
    opened = await waitSelect(15000, 'fn');
  }
  if (!opened) {
    say('SELECT still not open — trying real tap on #btnFight');
    try { await page.click('#btnFight', { timeout: 10000 }); say('page.click btnFight ok'); }
    catch (e) { say('page.click btnFight FAILED: ' + String(e.message).slice(0, 120)); }
    opened = await waitSelect(10000, 'click');
  }
  if (!selectAt) say('SELECT DID NOT OPEN (all fallbacks tried)');
  await shot('select-00.png');
  await sample('select-0s');
  await sleep(5000);
  await shot('select-05s.png');
  await sample('select+5s');
  await sleep(5000);
  await shot('select-10s.png');
  await sample('select+10s');
  // Different-pairing attempt (one shot): click roster cards by name.
  if (PICK1 || PICK2) {
    try {
      if (PICK1) { const r1 = await page.evaluate(PICK_ROSTER, PICK1); say('PICK1 ' + r1); await sleep(3000); await shot('select-pick1.png'); }
      if (PICK2) { const r2 = await page.evaluate(PICK_ROSTER, PICK2); say('PICK2 ' + r2); await sleep(3000); await shot('select-pick2.png'); }
    } catch (e) { say('PICK FAILED: ' + String(e.message).slice(0, 120)); }
    await sample('select-after-pick');
  }
  await sleep(5000);
  await shot('select-15s.png');
  await sample('select+15s');
  flush('select');

  // PHASE 3: start the match (gate may wait behind loading screen; RETRY x3 max)
  say('pressing FIGHT (csStart tap)');
  try { await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); }); }
  catch (e) { say('CSSTART TAP FAILED (continuing): ' + String(e.message).slice(0, 120)); }
  let loadShot = false, retries = 0;
  for (let i = 0; i < 40; i++) {
    await sleep(2500);
    const p = await sample('fight-wait');
    if (!loadShot && p.loadScreen && p.loadScreen.visible) {
      loadShot = true;
      say('LOADING SCREEN visible at ' + t() + 's: ' + (p.loadScreen.phase || '') + ' | ' + (p.loadScreen.rows || ''));
      await shot('load-screen.png');
    }
    if (p.loadScreen && p.loadScreen.btnsVisible && retries < 3) {
      retries++;
      say('GATE FAILURE UI at ' + t() + 's — clicking RETRY (' + retries + '/3)');
      try { await page.evaluate(() => { const b = document.getElementById('bannonLoadRetry'); if (b) b.click(); }); } catch (e) { say('RETRY CLICK FAILED'); }
    }
    if (i > 0 && i % 10 === 0) flush('fight-wait-' + i);
    if (p.gs === 'fight') { fightAt = t(); say('FIGHT state at ' + fightAt + 's'); break; }
    if (retries >= 3 && i >= 80) { say('GATE STUCK after 3 retries — breaking out (honest timeout)'); break; }
  }
  if (!fightAt) say('FIGHT STATE NEVER REACHED in 100s nominal');
  await shot('fight-00.png');
  await sample('fight-0s');
  flush('fight-start');

  // PHASE 4: fight observation — screenshot every ~5s, inputs cycling the whole
  // time so the models hit varied poses (strikes, grapples, moves).
  if (fightAt) {
    say('fight observation ' + FIGHT_SECS + 's: shot every 5s + continuous inputs');
    const keys = ['j', 'k', 'u', 'g', 'l'];
    let k = 0;
    const obsEnd = Date.now() + FIGHT_SECS * 1000;
    let nextShot = Date.now() + 5000, shotN = 5;
    while (Date.now() < obsEnd) {
      const key = keys[(k++) % keys.length];
      try {
        await page.evaluate(x => dispatchEvent(new KeyboardEvent('keydown', { key: x, bubbles: true })), key);
        await sleep(90);
        await page.evaluate(x => dispatchEvent(new KeyboardEvent('keyup', { key: x, bubbles: true })), key);
      } catch (e) { say('INPUT DISPATCH FAILED: ' + String(e.message).slice(0, 100)); }
      await sleep(900);
      if (Date.now() >= nextShot) {
        const nm = 'fight-' + String(shotN).padStart(2, '0') + 's.png';
        await shot(nm);
        if (shotN % 10 === 0) await sample('fight+' + shotN + 's');
        nextShot += 5000; shotN += 5;
      }
    }
    await sample('fight-end');
    flush('fight-obs');
  }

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

  const report = { label: LABEL, root: ROOT, phase: 'done', menuAt, selectAt, fightAt,
    pick1: PICK1, pick2: PICK2, fightSecs: FIGHT_SECS, log, probes, fin, pageErrors, failedReqs,
    shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
  fs.writeFileSync(path.join(OUT, 'skin_report.json'), JSON.stringify(report, null, 1));
  const vid = await page.video();
  await ctx.close();
  await browser.close(); srv.close();
  try {
    const vpath = await vid.path();
    const nice = path.join(OUT, LABEL + '.webm');
    fs.renameSync(vpath, nice);
    report.video = nice;
    fs.writeFileSync(path.join(OUT, 'skin_report.json'), JSON.stringify(report, null, 1));
    say('video -> ' + nice);
  } catch (e) { say('video save failed: ' + String(e.message).slice(0, 100)); }
  say('DONE. menuAt=' + menuAt + ' selectAt=' + selectAt + ' fightAt=' + fightAt +
      ' fps=' + (fin.fps || '?') + ' stalls=' + (fin.stallCount || '?') +
      ' pageErrors=' + pageErrors.length + ' failedReqs=' + failedReqs.length +
      ' ctxLost=' + ((fin.ctxLost || []).length) + ' throws=' + (fin.throwCount || 0));
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
