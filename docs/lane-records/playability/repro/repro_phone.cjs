// repro_phone.cjs — reproduce Mars's 5 phone bugs against the LIVE build (BANNON_v150.html
// as served from http://132.145.194.139/bannon/, byte-identical copy in repro/live/).
// Phone viewport (412x915, mobile, touch) + throttled network (Slow 4G) + CPU throttle 2x,
// because the earlier 55/56 desktop-viewport playtests on a fast local network missed all of this.
//
// Bugs under test:
//   1. procedural models still FIRST on select screen (load-order fix #153 doesn't hold on a phone)
//   2. crowd takes forever to render (KayKit: 9 crowd GLBs + 22 prop GLBs, all main-thread parses)
//   3. screen flashing / going black and coming back
//   4. wrestler models INVISIBLE at match start, never appear
//   5. game FREEZES completely when fighting starts
//
// Run: NODE_PATH=$HOME/workspace/.pw-tmp/node_modules BANNON_CHROMIUM=$HOME/.cache/ms-playwright/chromium-1255/chrome-linux64/chrome node repro_phone.cjs
// Output: ~/workspace/bannon-playability/evidence/repro/ (screenshots, video, repro_report.json)
const http = require('http');
const fs = require('fs');
const path = require('path');

const ROOT = path.join(__dirname, 'live');
const OUT = '/home/hatch/workspace/bannon-playability/evidence/repro';
const PORT = 8931;
fs.mkdirSync(OUT, { recursive: true });

const MIME = { '.html':'text/html','.js':'text/javascript','.mjs':'text/javascript','.json':'application/json',
  '.glb':'model/gltf-binary','.gltf':'model/gltf+json','.fbx':'application/octet-stream','.bin':'application/octet-stream',
  '.png':'image/png','.jpg':'image/jpeg','.jpeg':'image/jpeg','.webp':'image/webp','.ktx2':'image/ktx2',
  '.mp3':'audio/mpeg','.wav':'audio/wav','.ogg':'audio/ogg','.css':'text/css','.svg':'image/svg+xml','.txt':'text/plain' };
function serve(port){
  const srv = http.createServer((req, res) => {
    let p = decodeURIComponent(req.url.split('?')[0]);
    if (p === '/') p = '/BANNON_v150.html';
    const f = path.join(ROOT, p);
    if (!f.startsWith(ROOT) || !fs.existsSync(f) || fs.statSync(f).isDirectory()){ res.writeHead(404); return res.end('not found'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f).toLowerCase()] || 'application/octet-stream',
                         'Access-Control-Allow-Origin': '*', 'Cache-Control': 'no-cache' });
    fs.createReadStream(f).pipe(res);
  });
  return new Promise(r => srv.listen(port, () => r(srv)));
}
const sleep = ms => new Promise(r => setTimeout(r, ms));

// ── in-page instrumentation (installed before game code) ──────────────────────────────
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
  // WebGL context loss/restore — the prime suspect for black screens on a phone. The engine has
  // NO handler for these (grep: zero matches), so a lost context can only be observed, never fixed.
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
  // reporting guard OUTSIDE every Fighter.update wrapper (combat_freeze.cjs method): a swallowed
  // throw inside the fighter loop stops the sim while the clock runs — invisible to frame probes.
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

// probe: one compact snapshot of everything that matters. Must never throw.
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
      out.selectOpen = !!(cs && cs.classList.contains('show'));
      const chip = document.getElementById('csModelStatus');
      out.loadChip = chip ? String(chip.textContent || '').slice(0, 120) : null;
    }catch(e){}
    try{
      out.loadGate = window.BANNON_LOAD_GATE ? window.BANNON_LOAD_GATE.stats() : null;
    }catch(e){ out.loadGate = null; }
    try{ out.hb = window.__RP.hb; out.frames = window.__RP.frames; out.updateCalls = window.__RP.updateCalls; }catch(e){}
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
  // Slow 4G: the phone reality the desktop playtests never simulated.
  await CDP.send('Network.emulateNetworkConditions', { offline: false, latency: 100,
    downloadThroughput: 375000, uploadThroughput: 125000 });
  await CDP.send('Emulation.setCPUThrottlingRate', { rate: 2 });

  const pageErrors = [], failedReqs = [];
  page.on('pageerror', e => pageErrors.push({ t: t(), msg: String(e.message).split('\n')[0].slice(0, 200) }));
  page.on('requestfailed', r => failedReqs.push({ t: t(), url: r.url().slice(-90), err: (r.failure()||{}).errorText || '' }));
  page.on('response', r => { if (r.status() >= 400) failedReqs.push({ t: t(), url: r.url().slice(-90), err: 'HTTP ' + r.status() }); });

  // Rapier from the local package (sandboxed Chromium has no internet; the live phone has it).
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
    for (let a = 0; a < 3; a++) {
      try {
        const { data } = await Promise.race([
          CDP.send('Page.captureScreenshot', { format: 'png' }),
          new Promise((_, rej) => setTimeout(() => rej(new Error('cdp timeout')), 90000)),
        ]);
        fs.writeFileSync(path.join(OUT, name), Buffer.from(data, 'base64'));
        return true;
      } catch (e) { await sleep(2000); }
    }
    say('SHOT FAILED 3x ' + name); return false;
  };
  // probe with a hard timeout: if evaluate doesn't answer in 10s, the main thread is blocked —
  // record that as a freeze sample instead of hanging the script.
  const probe = async () => {
    try {
      const r = await Promise.race([
        page.evaluate(PROBE),
        new Promise((_, rej) => setTimeout(() => rej(new Error('PROBE_TIMEOUT_10s')), 10000)),
      ]);
      return r;
    } catch (e) { return { t: t(), probeTimeout: true }; }
  };
  const probes = [];
  const sample = async (label) => { const p = await probe(); p.label = label; probes.push(p); return p; };

  say('goto live build (phone 412x915, Slow 4G, CPU 2x)');
  await page.goto(`http://127.0.0.1:${PORT}/BANNON_v150.html`, { waitUntil: 'commit', timeout: 120000 });
  await shot('boot-00.png');
  await sample('boot-0s');

  // ── PHASE 1: boot to menu ──────────────────────────────────────────────────────────
  let menuAt = null;
  for (let i = 0; i < 36; i++) {   // up to ~180s
    await sleep(5000);
    const p = await sample('boot');
    if (i % 2 === 0) await shot('boot-' + String(Math.round(t())).padStart(3, '0') + 's.png');
    if (p.gs === 'menu' && !p.bootVisible) { menuAt = t(); say('MENU reached at ' + menuAt + 's'); break; }
  }
  if (!menuAt) say('MENU NOT REACHED in 180s — last probe: ' + JSON.stringify(probes[probes.length - 1]).slice(0, 400));
  await shot('menu.png');
  await sample('menu');
  await sleep(5000);
  await sample('menu+5s');
  await shot('menu-models.png');

  // ── PHASE 2: select screen (bug 1: procedural first?) ─────────────────────────────
  say('opening select screen (btnFight tap)');
  await page.evaluate(() => { const b = document.getElementById('btnFight'); if (b) b.click(); });
  let selectAt = null;
  for (let i = 0; i < 24; i++) {
    await sleep(2500);
    const p = await sample('select-wait');
    if (p.selectOpen) { selectAt = t(); say('SELECT open at ' + selectAt + 's'); break; }
  }
  if (!selectAt) say('SELECT DID NOT OPEN in 60s');
  await shot('select-00.png');
  await sample('select-0s');
  for (let i = 1; i <= 6; i++) { await sleep(5000); await sample('select+' + (i * 5) + 's'); }
  await shot('select-30s.png');

  // ── PHASE 3: start the match (bugs 2, 3, 4) ───────────────────────────────────────
  say('pressing FIGHT (csStart tap)');
  await page.evaluate(() => { const s = document.getElementById('csStart'); if (s) s.click(); });
  let fightAt = null;
  for (let i = 0; i < 24; i++) {
    await sleep(2500);
    const p = await sample('fight-wait');
    if (p.gs === 'fight') { fightAt = t(); say('FIGHT state at ' + fightAt + 's'); break; }
  }
  if (!fightAt) say('FIGHT STATE NEVER REACHED in 60s');
  await shot('fight-00.png');
  await sample('fight-0s');
  // 90s of match observation, screenshot every 6s, probe every 2s
  for (let i = 1; i <= 45; i++) {
    await sleep(2000);
    await sample('fight');
    if (i % 3 === 0) await shot('fight-' + String(Math.round(t() - (fightAt || t()))).padStart(3, '0') + 's.png');
  }

  // ── PHASE 4: fight inputs (bug 5: freeze?) ────────────────────────────────────────
  say('fight inputs: strikes/grapple for 30s');
  const keys = ['j', 'k', 'u', 'g', 'l'];
  const inputEnd = Date.now() + 30000;
  let k = 0;
  while (Date.now() < inputEnd) {
    const key = keys[(k++) % keys.length];
    try {
      await page.evaluate(x => dispatchEvent(new KeyboardEvent('keydown', { key: x, bubbles: true })), key);
      await sleep(90);
      await page.evaluate(x => dispatchEvent(new KeyboardEvent('keyup', { key: x, bubbles: true })), key);
    } catch (e) { say('INPUT DISPATCH FAILED: ' + String(e.message).slice(0, 100)); }
    await sleep(900);
    await sample('input');
    if (k % 5 === 0) await shot('input-' + k + '.png');
  }
  await shot('after-input.png');
  await sample('after-input');

  // ── wrap up ───────────────────────────────────────────────────────────────────────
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

  const report = { menuAt, selectAt, fightAt, log, probes, fin, pageErrors, failedReqs,
    shots: fs.readdirSync(OUT).filter(f => f.endsWith('.png')) };
  fs.writeFileSync(path.join(OUT, 'repro_report.json'), JSON.stringify(report, null, 1));
  const vid = await page.video();
  await ctx.close();
  await browser.close(); srv.close();
  try {
    const vpath = await vid.path();
    const nice = path.join(OUT, 'repro_phone.webm');
    fs.renameSync(vpath, nice);
    report.video = nice;
    fs.writeFileSync(path.join(OUT, 'repro_report.json'), JSON.stringify(report, null, 1));
    say('video -> ' + nice);
  } catch (e) { say('video save failed: ' + String(e.message).slice(0, 100)); }
  say('DONE. menuAt=' + menuAt + ' selectAt=' + selectAt + ' fightAt=' + fightAt +
      ' fps=' + (fin.fps || '?') + ' stalls=' + (fin.stallCount || '?') +
      ' pageErrors=' + pageErrors.length + ' failedReqs=' + failedReqs.length +
      ' ctxLost=' + ((fin.ctxLost || []).length) + ' throws=' + (fin.throwCount || 0));
})().catch(e => { console.error('FATAL: ' + (e && e.stack || e)); process.exit(1); });
