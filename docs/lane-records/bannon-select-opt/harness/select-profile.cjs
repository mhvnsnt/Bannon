// select-profile.cjs — PROFILE the pre-fight select's live preview cost.
// Phone conditions (412x915, Slow 4G, CPU 2x), same as the playability harness.
// Serves a build dir (BUILD env) with an optional KayKit override (KAYKIT env).
// Phases: boot -> menu -> select open -> 60s select observation (2s probes) ->
// preview-rebuild tap test -> FIGHT -> 15s fight observation.
// Measures: frame times during select, renderer.info (calls/tris), PERF tier +
// census, and per-subsystem JS cost (fighter updates, arena anim/crowd, camera,
// render) via timing wraps installed after menu.
// Run: NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome \
//   BUILD=$HOME/workspace/bannon-select-opt/builds/baseline KAYKIT=$HOME/workspace/bannon-select-opt/builds/kaykit-fixed.js \
//   OUT=$HOME/workspace/bannon-select-opt/evidence/profile-baseline PORT=8934 node select-profile.cjs
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = process.env.BUILD || path.join(__dirname, '..', 'builds', 'baseline');
const KAYKIT = process.env.KAYKIT || '';
const OUT = process.env.OUT || '/home/hatch/workspace/bannon-select-opt/evidence/profile-baseline';
const PORT = parseInt(process.env.PORT || '8934', 10);
fs.mkdirSync(OUT, { recursive: true });

const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.fbx':'application/octet-stream','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain' };
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    // KayKit override: serve the per-build file instead of the shared assets copy.
    if (KAYKIT && p === '/assets/js/bannon_kaykit.js' && fs.existsSync(KAYKIT)){
      res.writeHead(200, { 'Content-Type': 'text/javascript', 'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
      return fs.createReadStream(KAYKIT).pipe(res);
    }
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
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
}

// Install per-subsystem timing wraps (called after menu is reached, when the
// engine's own wraps are all in place — our wraps sit OUTSIDE them and time
// the whole call including the composer). Polls for up to 30s.
function INSTALL_SELPROF(){
  window.__SELPROF = { arena:{calls:0,ms:0}, kaykit:{calls:0,ms:0}, fighter:{calls:0,ms:0,dt0calls:0,dt0ms:0},
                       render:{calls:0,ms:0}, camera:{calls:0,ms:0}, installed:{} };
  const P = window.__SELPROF;
  const timed = (key, fn) => function(){
    const t0 = performance.now();
    try{ return fn.apply(this, arguments); }
    finally{ const d = performance.now() - t0; P[key].calls++; P[key].ms += d; }
  };
  let tries = 0;
  const iv = setInterval(() => {
    tries++;
    try{
      if (!P.installed.arena && typeof window.updateArenaAnim === 'function' && !window.updateArenaAnim.__selprof){
        const o = window.updateArenaAnim; const w = timed('arena', o); w.__selprof = 1; window.updateArenaAnim = w; P.installed.arena = 1;
      }
    }catch(e){}
    try{
      const K = window.BANNON_KAYKIT;
      if (!P.installed.kaykit && K && typeof K.update === 'function' && !K.update.__selprof){
        const o = K.update; const w = timed('kaykit', o); w.__selprof = 1; K.update = w; P.installed.kaykit = 1;
      }
    }catch(e){}
    try{
      const F = new Function('return (typeof Fighter!=="undefined") ? Fighter : null')();
      if (!P.installed.fighter && F && F.prototype && typeof F.prototype.update === 'function' && !F.prototype.update.__selprof){
        const o = F.prototype.update;
        const w = function(dt){
          const t0 = performance.now();
          try{ return o.apply(this, arguments); }
          finally{ const d = performance.now() - t0; P.fighter.calls++; P.fighter.ms += d; if (!dt){ P.fighter.dt0calls++; P.fighter.dt0ms += d; } }
        };
        w.__selprof = 1; for (const k in o){ try{ w[k] = o[k]; }catch(_){} }
        F.prototype.update = w; P.installed.fighter = 1;
      }
    }catch(e){}
    try{
      const R = new Function('return (typeof renderer!=="undefined") ? renderer : null')();
      if (!P.installed.render && R && typeof R.render === 'function' && !R.render.__selprof){
        const o = R.render; const w = timed('render', o); w.__selprof = 1; R.render = w; P.installed.render = 1;
      }
    }catch(e){}
    try{
      if (!P.installed.camera && typeof window.updateCamera === 'function' && !window.updateCamera.__selprof){
        const o = window.updateCamera; const w = timed('camera', o); w.__selprof = 1; window.updateCamera = w; P.installed.camera = 1;
      }
    }catch(e){}
    if (tries >= 60) clearInterval(iv);
  }, 500);
  return true;
}

function PROBE(){
  // LIGHT probe: no model-graph traversal (that made the full probe time out
  // under load). Fighter detail (skinned/visible mesh counts) is a separate
  // evaluate, taken only at labeled samples.
  try{
    const out = { t: 0 };
    try{ out.t = +((performance.now() - window.__RP.t0)/1000).toFixed(1); }catch(e){}
    try{ out.gs = new Function('return gameState')(); }catch(e){ out.gs = null; }
    try{
      const F = (typeof fighters !== 'undefined') ? fighters : [];
      out.fighters = F.slice(0, 2).map(f => {
        try{
          const ud = (f.model && f.model.userData) || {};
          return { name: (f.opts && f.opts.name) || '?', state: f.state,
                   hasModel: !!f.model, mapped: Array.isArray(ud.mapped) ? ud.mapped.length : 0,
                   modelVisible: f.model ? !!f.model.visible : null,
                   requested: !!f._charModelRequested, failed: !!f._modelFailed,
                   stalled: !!f._modelStalled, forceProc: !!f._forceProc,
                   procVisible: (f.seg && f.seg.visible !== undefined) ? !!f.seg.visible : null };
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
                           geos: R.info.memory.geometries, texs: R.info.memory.textures,
                           pr: R.getPixelRatio() } : null;
    }catch(e){ out.renderer = null; }
    try{
      const PF = window.BANNON_PERF;
      out.perf = PF ? { tier: PF.tier(), fps: PF.fps(), census: PF.census() } : null;
    }catch(e){ out.perf = null; }
    try{
      const bs = document.getElementById('bootScreen');
      out.bootVisible = !!(bs && bs.offsetParent !== null);
    }catch(e){}
    try{
      const cs = document.getElementById('charSelect');
      out.selectOpen = !!(cs && cs.classList.contains('show'));
      const chip = document.getElementById('csModelStatus');
      out.loadChip = chip ? String(chip.textContent || '').slice(0, 120) : null;
      const p1 = document.getElementById('csPlateP1');
      const p2 = document.getElementById('csPlateP2');
      out.plates = { p1: p1 ? String((p1.querySelector('.pnm')||{}).textContent||'').trim() : null,
                     p2: p2 ? String((p2.querySelector('.pnm')||{}).textContent||'').trim() : null };
    }catch(e){}
    try{ out.selprof = window.__SELPROF ? JSON.parse(JSON.stringify(window.__SELPROF)) : null; }catch(e){ out.selprof = null; }
    try{ out.selectopt = window.BANNON_SELECT_OPT ? window.BANNON_SELECT_OPT.status() : null; }catch(e){ out.selectopt = null; }
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; out.dtsLen = window.__RP.dts.length; }catch(e){}
    return out;
  }catch(e){ return { probeError: String(e && e.message || e).slice(0,120) }; }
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
  let menuAt = null, selectAt = null, fightAt = null, previewTapAt = null, previewBoundAt = null;
  let selDts0 = 0, selFrames0 = 0, selDts1 = 0, selFrames1 = 0;
  const flush = (phase) => {
    try{
      const report = { phase, build: ROOT, kaykit: KAYKIT || '(shared)', menuAt, selectAt, fightAt,
        previewTapAt, previewBoundAt, log, probes, pageErrors, failedReqs,
        shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
      fs.writeFileSync(path.join(OUT, 'repro_report.json'), JSON.stringify(report, null, 1));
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
    ...(process.env.NO_VIDEO === '1' ? {} : { recordVideo: { dir: OUT, size: { width: 412, height: 915 } } })
  });
  const page = await ctx.newPage();
  const CDP = await page.context().newCDPSession(page);
  await CDP.send('Network.enable');
  await CDP.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: 375000, uploadThroughput: 125000 });
  await CDP.send('Emulation.setCPUThrottlingRate', { rate: 2 });

  page.on('pageerror', e => pageErrors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200) }));
  page.on('requestfailed', r => failedReqs.push({ t: t(), url: r.url().slice(-90), err: (r.failure()||{}).errorText || '' }));
  page.on('response', r => { if (r.status() >= 400) failedReqs.push({ t: t(), url: r.url().slice(-90), err: 'HTTP ' + r.status() }); });

  const rapierDir = path.join(ROOT, 'node_modules/@dimforge/rapier3d-compat');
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
    } catch (e) { /* CDP times out at high VM load — fall back to canvas readback */ }
    try {
      // The MAIN renderer (line 12425) has NO preserveDrawingBuffer, so a
      // direct toDataURL reads black. Read inside a double rAF instead: the
      // readback callbacks run after the engine's render callback in the
      // same frame, while the buffer is still valid. rAFs fire at ~0.04fps
      // under load, so allow 180s. Reject short (black) frames.
      const dataUrl = await Promise.race([
        page.evaluate(() => new Promise((res) => {
          requestAnimationFrame(() => requestAnimationFrame(() => {
            try { const c = document.getElementById('gameCanvas'); res(c ? c.toDataURL('image/png') : null); }
            catch (e) { res(null); }
          }));
        })),
        new Promise((_, rej) => setTimeout(() => rej(new Error('readback timeout 180s')), 180000)),
      ]);
      if (dataUrl && dataUrl.length > 50000) {
        fs.writeFileSync(path.join(OUT, name.replace('.png', '-canvas.png')),
          Buffer.from(dataUrl.replace(/^data:image\/png;base64,/, ''), 'base64'));
        say('SHOT ' + name + ' via canvas readback (CDP failed)');
        return true;
      }
    } catch (e2) { /* both failed */ }
    say('SHOT FAILED ' + name + ' (CDP + canvas)');
    return false;
  };
  const probe = async () => {
    try {
      return await Promise.race([
        page.evaluate(PROBE),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_30s')), 30000)),
      ]);
    } catch (e) { return { t: t(), probeTimeout: true }; }
  };
  // Fighter model detail (skinned/visible mesh counts) — expensive traverse,
  // taken only at labeled samples, never in the 2s observation loops.
  const fighterDetail = async () => {
    try {
      return await Promise.race([
        page.evaluate(() => {
          try{
            const F = (typeof fighters !== 'undefined') ? fighters : [];
            return F.slice(0, 2).map(f => {
              let skinned = 0, visibleMeshes = 0;
              try{ if (f.model && f.model.traverse) f.model.traverse(x => { if (x.isSkinnedMesh) skinned++; if (x.isMesh && x.visible) visibleMeshes++; }); }catch(e){}
              return { name: (f.opts && f.opts.name) || '?', skinned, visibleMeshes };
            });
          }catch(e){ return []; }
        }),
        new Promise((_, rej) => setTimeout(() => rej(new Error('DETAIL_TIMEOUT_30s')), 30000)),
      ]);
    } catch (e) { return null; }
  };
  const sample = async (label, detail) => {
    const p = await probe(); p.label = label;
    if (detail) { const d = await fighterDetail(); if (d) p.fighterDetail = d; }
    probes.push(p); return p;
  };

  say('goto build ' + ROOT + ' (phone 412x915, Slow 4G, CPU 2x)');
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  await shot('boot-00.png');
  await sample('boot-0s');

  // PHASE 1: boot to menu (up to ~180s)
  for (let i = 0; i < 36; i++) {
    await sleep(5000);
    const p = await sample('boot');
    if (p.gs === 'menu' && !p.bootVisible) { menuAt = t(); say('MENU reached at ' + menuAt + 's'); break; }
  }
  if (!menuAt) say('MENU NOT REACHED in 180s');
  await shot('menu.png');
  // Install the timing wraps now that the engine is fully loaded.
  try{ await page.evaluate(INSTALL_SELPROF); say('SELPROF wraps installing'); }catch(e){ say('SELPROF INSTALL FAILED: ' + String(e.message).slice(0,100)); }
  await sleep(3000);
  await sample('menu');
  flush('menu');

  // PHASE 2: select screen (budget 90s)
  say('opening select screen (btnFight tap)');
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  for (let i = 0; i < 36; i++) {
    await sleep(2500);
    const p = await sample('select-wait');
    if (p.selectOpen) { selectAt = t(); say('SELECT open at ' + selectAt + 's'); break; }
  }
  if (!selectAt) say('SELECT DID NOT OPEN in 60s nominal');
  await shot('select-00.png');
  const p0 = await sample('select-0s', true);
  selDts0 = p0.dtsLen || 0; selFrames0 = p0.frames || 0;
  flush('select-open');

  // PHASE 3: 60s select observation (2s probes, wall-clock window — probes
  // take seconds under load, so count elapsed time, not iterations).
  // SKIP_OBS=1 skips the observation (smoke-test runs).
  const SKIP_OBS = process.env.SKIP_OBS === '1';
  const SKIP_TAP = process.env.SKIP_TAP === '1';
  say('select observation: 60s wall clock, ~2s probes' + (SKIP_OBS ? ' (SKIPPED)' : ''));
  const obsEnd = Date.now() + (SKIP_OBS ? 0 : 60000);
  let obsN = 0, shot20 = false, shot40 = false;
  while (Date.now() < obsEnd && obsN < 40) {
    await sleep(2000);
    const p = await sample('select-obs');
    obsN++;
    if (obsN % 5 === 0) flush('select-obs-' + obsN);
    const el = (Date.now() - (obsEnd - 60000)) / 1000;
    if (!shot20 && el >= 20) { shot20 = true; await shot('select-20s.png'); }
    if (!shot40 && el >= 40) { shot40 = true; await shot('select-40s.png'); }
    if (Date.now() >= obsEnd - 3000) { selDts1 = p.dtsLen || 0; selFrames1 = p.frames || 0; }
  }
  await shot('select-60s.png');
  const pEnd = await sample('select-60s', true);
  if (!selDts1) { selDts1 = pEnd.dtsLen || 0; selFrames1 = pEnd.frames || 0; }
  say('select observation done: frames ' + selFrames0 + ' -> ' + selFrames1 + ' over 60s (' + obsN + ' probes)');
  flush('select-obs');

  // PHASE 3b: MICRO-BENCHMARKS. The harness page runs at ~0.04 fps (SwiftShader),
  // so a 60s window yields only a handful of real frames — too few for timing
  // samples. Instead, call each select-phase subsystem directly in a tight
  // loop and measure ms/call. This is JS cost only (hardware-independent in
  // ratio terms); the render itself is GPU-bound and covered by decimation.
  // SKIP_BENCH=1 skips the benchmarks (short smoke-test runs).
  // The benchmarks run as TWO evaluates so a timeout in the spaced arena
  // benchmark cannot lose the tight-loop (fighter) results.
  if (process.env.SKIP_BENCH !== '1') {
  say('micro-benchmarks: calling each select-phase subsystem 100x, 3 rounds');
  let benchmarks = null;
  try{
    benchmarks = await Promise.race([
      page.evaluate(() => {
        const out = {};
        const bench = (name, fn, n) => {
          const times = [];
          for (let r = 0; r < 3; r++){
            const t0 = performance.now();
            for (let i = 0; i < n; i++){ try{ fn(); }catch(e){} }
            times.push(performance.now() - t0);
          }
          times.sort((a, b) => a - b);
          out[name] = { n, roundsMs: times.map(x => +x.toFixed(2)),
                        medianMsPerCall: +((times[1] / n)).toFixed(4) };
        };
        const t = performance.now() / 1000;
        try{ const F = (typeof fighters !== 'undefined') ? fighters : [];
          if (F[0]) bench('fighterUpdate0_p1', () => F[0].update(0), 100);
          if (F[1]) bench('fighterUpdate0_p2', () => F[1].update(0), 100);
        }catch(e){ out.fighterUpdate0_p1 = { error: String(e.message).slice(0, 100) }; }
        try{ if (window.BANNON_KAYKIT && window.BANNON_KAYKIT.update) bench('kaykitUpdate', () => window.BANNON_KAYKIT.update(t, 0.016), 100); }catch(e){ out.kaykitUpdate = { error: String(e.message).slice(0, 100) }; }
        try{ if (typeof updateCamera === 'function') bench('camera', () => updateCamera(0.016), 100); }catch(e){ out.camera = { error: String(e.message).slice(0, 100) }; }
        try{ if (window.BANNON_TRON && window.BANNON_TRON.draw) bench('tronDraw', () => window.BANNON_TRON.draw(t), 100); }catch(e){ out.tronDraw = { error: String(e.message).slice(0, 100) }; }
        try{ if (window.BANNON_FX && window.BANNON_FX.step) bench('fxStep', () => window.BANNON_FX.step(), 100); }catch(e){ out.fxStep = { error: String(e.message).slice(0, 100) }; }
        return out;
      }),
      new Promise((_, rej) => setTimeout(() => rej(new Error('BENCH_TIMEOUT_120s')), 120000)),
    ]);
    say('benchmarks (tight): ' + JSON.stringify(benchmarks));
  }catch(e){ say('TIGHT BENCHMARKS FAILED: ' + String(e.message).slice(0, 100)); benchmarks = { error: String(e.message).slice(0, 100) }; }
  probes.push({ label: 'benchmarks', t: t(), benchmarks });
  flush('benchmarks');
  // Spaced arena benchmark (separate evaluate, longer timeout — the 17ms
  // sleeps stretch enormously when the page is busy).
  try{
    const arenaBench = await Promise.race([
      page.evaluate(() => {
        const out = {};
        const benchSpaced = async (name, fn, n) => {
          const callMs = [];
          for (let r = 0; r < 2; r++){
            let total = 0;
            for (let i = 0; i < n; i++){
              const t0 = performance.now();
              try{ fn(); }catch(e){}
              total += performance.now() - t0;
              await new Promise(res => setTimeout(res, 17));
            }
            callMs.push(total);
          }
          callMs.sort((a, b) => a - b);
          out[name] = { n, spaced: true, roundsMs: callMs.map(x => +x.toFixed(2)),
                        medianMsPerCall: +((callMs[0] / n)).toFixed(4) };
        };
        const t = performance.now() / 1000;
        return (async () => {
          try{ if (typeof updateArenaAnim === 'function') await benchSpaced('arenaAnim', () => updateArenaAnim(t), 40); }catch(e){ out.arenaAnim = { error: String(e.message).slice(0, 100) }; }
          try{ out.selectopt = window.BANNON_SELECT_OPT ? window.BANNON_SELECT_OPT.status() : null; }catch(e){ out.selectopt = null; }
          return out;
        })();
      }),
      new Promise((_, rej) => setTimeout(() => rej(new Error('ARENA_BENCH_TIMEOUT_300s')), 300000)),
    ]);
    say('benchmarks (arena spaced): ' + JSON.stringify(arenaBench));
    probes.push({ label: 'benchmarks-arena', t: t(), benchmarks: arenaBench });
  }catch(e){ say('ARENA BENCHMARK FAILED: ' + String(e.message).slice(0, 100)); probes.push({ label: 'benchmarks-arena', t: t(), benchmarks: { error: String(e.message).slice(0, 100) } }); }
  flush('benchmarks-arena');
  } // end SKIP_BENCH guard
  say('select observation done: frames ' + selFrames0 + ' -> ' + selFrames1 + ' over 60s');
  flush('select-obs');

  // PHASE 4: preview-rebuild tap test — click a roster card that is NOT the
  // current p1/p2, measure until the preview pair shows the new fighter bound.
  // TAP_NAME env: tap that character instead (e.g. VIPER — menu-pair cached,
  // so the rebind is fast and the fight gate after it is fast too).
  // SKIP_TAP=1 skips the tap (smoke-test runs go straight to FIGHT).
  if (!SKIP_TAP) {
  say('preview-rebuild test: tapping a different roster card');
  let tapInfo = null;
  const TAP_NAME = process.env.TAP_NAME || '';
  try{
    tapInfo = await page.evaluate((tapName) => {
      try{
        const cards = Array.prototype.slice.call(document.querySelectorAll('#csRoster .csCard'));
        const p1 = (document.querySelector('#csPlateP1 .pnm')||{}).textContent || '';
        const p2 = (document.querySelector('#csPlateP2 .pnm')||{}).textContent || '';
        const cur = [p1.trim().toUpperCase().replace(/\s+/g,'_'), p2.trim().toUpperCase().replace(/\s+/g,'_')];
        let pick = null;
        if (tapName) pick = cards.find(c => c.dataset.porname && c.dataset.porname.toUpperCase() === tapName.toUpperCase());
        if (!pick) pick = cards.find(c => c.dataset.porname && cur.indexOf(c.dataset.porname.toUpperCase()) < 0);
        if (!pick) return { ok: false, reason: 'no other card', cards: cards.length };
        // make sure the active slot is p1 so the tap changes the preview pair
        const plate = document.getElementById('csPlateP1'); if (plate) plate.click();
        pick.scrollIntoView({ block: 'nearest' });
        pick.click();
        return { ok: true, name: pick.dataset.porname, cards: cards.length };
      }catch(e){ return { ok: false, reason: String(e.message).slice(0,100) }; }
    }, TAP_NAME);
  }catch(e){ tapInfo = { ok: false, reason: 'evaluate failed: ' + String(e.message).slice(0,100) }; }
  say('preview tap: ' + JSON.stringify(tapInfo));
  if (tapInfo && tapInfo.ok){
    previewTapAt = t();
    const want = tapInfo.name.toUpperCase();
    for (let i = 0; i < 24; i++) {
      await sleep(2500);
      const p = await sample('preview-rebuild');
      const f0 = (p.fighters||[])[0] || {};
      const nm = String(f0.name||'').toUpperCase();
      if ((nm === want || nm.replace(/\s+/g,'_') === want) && f0.hasModel && !f0.failed){
        previewBoundAt = t(); say('PREVIEW rebuilt+bound at ' + previewBoundAt + 's (' + (previewBoundAt - previewTapAt).toFixed(1) + 's after tap)');
        break;
      }
    }
    if (!previewBoundAt) say('PREVIEW did not rebind within 60s (see probes)');
    await shot('select-after-tap.png');
  }
  flush('preview-tap');
  } // end SKIP_TAP guard

  // PHASE 5: start the match + short observation
  say('pressing FIGHT (csStart tap)');
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  let retries = 0;
  for (let i = 0; i < 48; i++) {
    await sleep(2500);
    const p = await sample('fight-wait');
    try{
      const btns = await page.evaluate(() => { const b = document.getElementById('bannonLoadBtns'); return !!(b && b.style.display !== 'none'); }).catch(() => false);
      if (btns && retries < 3) { retries++; say('GATE FAILURE UI — clicking RETRY (' + retries + '/3)'); try{ await page.evaluate(() => { const b = document.getElementById('bannonLoadRetry'); if (b) b.click(); }); }catch(e){} }
    }catch(e){}
    if (i > 0 && i % 10 === 0) flush('fight-wait-' + i);
    if (p.gs === 'fight') { fightAt = t(); say('FIGHT state at ' + fightAt + 's'); break; }
    if (retries >= 3 && i >= 40) { say('GATE STUCK after 3 retries — breaking out'); break; }
  }
  if (!fightAt) say('FIGHT STATE NEVER REACHED in 60s nominal');
  await shot('fight-00.png');
  await sample('fight-0s', true);
  for (let i = 1; i <= 3; i++) { await sleep(5000); await sample('fight+' + (i * 5) + 's'); }
  await shot('fight-15s.png');
  flush('fight');

  // wrap up: frame stats overall + select-window slice + selprof totals
  const fin = await page.evaluate((d0, d1) => {
    try{
      const S = window.__RP, d = S.dts.slice().sort((a, b) => a - b);
      const pct = (arr, q) => arr.length ? +arr[Math.min(arr.length - 1, Math.floor(arr.length * q))].toFixed(1) : 0;
      const sel = S.dts.slice(d0, d1).sort((a, b) => a - b);
      const mean = arr => arr.length ? +(arr.reduce((a, b) => a + b, 0) / arr.length).toFixed(1) : 0;
      return { frames: S.frames, seconds: +((performance.now() - S.t0) / 1000).toFixed(1),
        fps: +(S.frames / Math.max(0.001, (performance.now() - S.t0) / 1000)).toFixed(2),
        frameMs: { p50: pct(d, 0.5), p90: pct(d, 0.9), p99: pct(d, 0.99), worst: d.length ? +d[d.length - 1].toFixed(1) : 0, mean: mean(d) },
        selectWindow: { frames: sel.length, seconds: 60,
          fps: +(sel.length / 60).toFixed(2),
          frameMs: { p50: pct(sel, 0.5), p90: pct(sel, 0.9), p99: pct(sel, 0.99), worst: sel.length ? +sel[sel.length - 1].toFixed(1) : 0, mean: mean(sel) } },
        stalls: S.stalls, stallCount: S.stalls.length,
        errors: S.errors.slice(0, 20), errorCount: S.errors.length,
        throws: S.throws.slice(0, 20), throwCount: S.throws.length,
        updateCalls: S.updateCalls, ctxLost: S.ctxLost, ctxRestored: S.ctxRestored,
        selprof: window.__SELPROF || null };
    }catch(e){ return { finError: String(e.message).slice(0, 120) }; }
  }, selDts0, selDts1).catch(e => ({ finError: 'evaluate failed: ' + String(e.message).slice(0, 120) }));

  const report = { phase: 'done', build: ROOT, kaykit: KAYKIT || '(shared)', menuAt, selectAt, fightAt,
    previewTapAt, previewBoundAt, previewTapLatency: (previewTapAt && previewBoundAt) ? +(previewBoundAt - previewTapAt).toFixed(1) : null,
    log, probes, fin, pageErrors, failedReqs,
    shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
  fs.writeFileSync(path.join(OUT, 'repro_report.json'), JSON.stringify(report, null, 1));
  const vid = await page.video();
  await ctx.close();
  await browser.close(); srv.close();
  try {
    const vpath = await vid.path();
    const nice = path.join(OUT, 'select_profile.webm');
    fs.renameSync(vpath, nice);
    report.video = nice;
    fs.writeFileSync(path.join(OUT, 'repro_report.json'), JSON.stringify(report, null, 1));
    say('video -> ' + nice);
  } catch (e) { say('video save failed: ' + String(e.message).slice(0, 100)); }
  say('DONE. menuAt=' + menuAt + ' selectAt=' + selectAt + ' fightAt=' + fightAt +
      ' previewLatency=' + report.previewTapLatency +
      ' selFps=' + ((fin.selectWindow || {}).fps || '?') +
      ' selP50=' + (((fin.selectWindow || {}).frameMs || {}).p50 || '?') + 'ms' +
      ' pageErrors=' + pageErrors.length + ' failedReqs=' + failedReqs.length +
      ' ctxLost=' + ((fin.ctxLost || []).length) + ' throws=' + (fin.throwCount || 0));
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
